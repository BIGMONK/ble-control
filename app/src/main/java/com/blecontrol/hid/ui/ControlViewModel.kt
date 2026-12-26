package com.blecontrol.hid.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.blecontrol.hid.BleControlApp
import com.blecontrol.hid.hid.HidConnectionState
import com.blecontrol.hid.hid.HidController
import com.blecontrol.hid.hid.HidKeyCodes
import com.blecontrol.hid.hid.HostOs
import com.blecontrol.hid.hid.SystemShortcut
import com.blecontrol.hid.input.AirMouseActivationMode
import com.blecontrol.hid.input.AirMouseEngine
import com.blecontrol.hid.input.AirMouseState
import com.blecontrol.hid.ui.theme.AppThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class ControlMode(val label: String) {
    TRACKPAD("触控板"),
    AIR_MOUSE("飞鼠"),
    KEYBOARD("键盘"),
    NUMPAD("小键盘"),
    PPT("PPT演示"),
    MEDIA("多媒体")
}

data class ControlSettings(
    val trackpadSensitivity: Float = 1.35f,
    val pointerAcceleration: Boolean = true,
    val naturalScrolling: Boolean = false,
    val hapticEnabled: Boolean = true,
    val volumeKeysForPpt: Boolean = true,
    val keepScreenOn: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.DARK_SLATE
)

data class PptTimerState(
    val elapsedSeconds: Long = 0L,
    val targetMinutes: Int = 0, // 0 = stopwatch mode, >0 = countdown mode
    val isRunning: Boolean = false,
    val warningTriggered: Boolean = false,
    val overtimeTriggered: Boolean = false
) {
    val isCountdown: Boolean get() = targetMinutes > 0
    val remainingSeconds: Long get() = (targetMinutes * 60L) - elapsedSeconds
}

class ControlViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("ble_control_prefs", Context.MODE_PRIVATE)

    val hidController: HidController = (application as BleControlApp).hidController
    val hidState: StateFlow<HidConnectionState> = hidController.state

    val airMouseEngine = AirMouseEngine(application) { dx, dy ->
        hidController.moveMouse(dx, dy)
    }.apply {
        setSensitivity(prefs.getFloat("air_mouse_sensitivity", 1.3f))
    }
    val airMouseState: StateFlow<AirMouseState> = airMouseEngine.state

    private val _currentMode = MutableStateFlow(ControlMode.TRACKPAD)
    val currentMode: StateFlow<ControlMode> = _currentMode.asStateFlow()

    private val _settings = MutableStateFlow(
        ControlSettings(
            trackpadSensitivity = prefs.getFloat("trackpad_sensitivity", 1.35f),
            pointerAcceleration = prefs.getBoolean("pointer_acceleration", true),
            naturalScrolling = prefs.getBoolean("natural_scrolling", false),
            hapticEnabled = prefs.getBoolean("haptic_enabled", true),
            volumeKeysForPpt = prefs.getBoolean("volume_keys_for_ppt", true),
            keepScreenOn = prefs.getBoolean("keep_screen_on", true),
            themeMode = runCatching {
                AppThemeMode.valueOf(
                    prefs.getString("theme_mode", AppThemeMode.DARK_SLATE.name)
                        ?: AppThemeMode.DARK_SLATE.name
                )
            }.getOrDefault(AppThemeMode.DARK_SLATE)
        )
    )
    val settings: StateFlow<ControlSettings> = _settings.asStateFlow()

    private val _pptTimer = MutableStateFlow(PptTimerState())
    val pptTimer: StateFlow<PptTimerState> = _pptTimer.asStateFlow()

    private val _isMediaPlaying = MutableStateFlow(false)
    val isMediaPlaying: StateFlow<Boolean> = _isMediaPlaying.asStateFlow()

    private val _isMediaMuted = MutableStateFlow(false)
    val isMediaMuted: StateFlow<Boolean> = _isMediaMuted.asStateFlow()

    private val _isImmersive = MutableStateFlow(false)
    val isImmersive: StateFlow<Boolean> = _isImmersive.asStateFlow()

    private var timerJob: Job? = null

    fun selectMode(mode: ControlMode) {
        _currentMode.value = mode
        if (mode != ControlMode.TRACKPAD && mode != ControlMode.PPT) {
            _isImmersive.value = false
        }
        if (mode == ControlMode.AIR_MOUSE || mode == ControlMode.PPT) {
            airMouseEngine.start()
        } else {
            airMouseEngine.stop()
        }
    }

    fun setImmersive(enabled: Boolean) {
        _isImmersive.value = enabled
    }

    fun onAppForegroundChanged(inForeground: Boolean) {
        if (inForeground) {
            val mode = _currentMode.value
            if (mode == ControlMode.AIR_MOUSE || mode == ControlMode.PPT) {
                airMouseEngine.start()
            }
        } else {
            airMouseEngine.stop()
        }
    }

    fun setTrackpadSensitivity(value: Float) {
        val clamped = value.coerceIn(0.4f, 3.0f)
        _settings.update { it.copy(trackpadSensitivity = clamped) }
        prefs.edit().putFloat("trackpad_sensitivity", clamped).apply()
    }

    fun setAirMouseSensitivity(value: Float) {
        val clamped = value.coerceIn(0.4f, 3.0f)
        airMouseEngine.setSensitivity(clamped)
        prefs.edit().putFloat("air_mouse_sensitivity", clamped).apply()
    }

    fun setPointerAcceleration(enabled: Boolean) {
        _settings.update { it.copy(pointerAcceleration = enabled) }
        prefs.edit().putBoolean("pointer_acceleration", enabled).apply()
    }

    fun setNaturalScrolling(enabled: Boolean) {
        _settings.update { it.copy(naturalScrolling = enabled) }
        prefs.edit().putBoolean("natural_scrolling", enabled).apply()
    }

    fun setHapticEnabled(enabled: Boolean) {
        _settings.update { it.copy(hapticEnabled = enabled) }
        prefs.edit().putBoolean("haptic_enabled", enabled).apply()
    }

    fun setVolumeKeysForPpt(enabled: Boolean) {
        _settings.update { it.copy(volumeKeysForPpt = enabled) }
        prefs.edit().putBoolean("volume_keys_for_ppt", enabled).apply()
    }

    fun setKeepScreenOn(enabled: Boolean) {
        _settings.update { it.copy(keepScreenOn = enabled) }
        prefs.edit().putBoolean("keep_screen_on", enabled).apply()
    }

    fun setThemeMode(mode: AppThemeMode) {
        _settings.update { it.copy(themeMode = mode) }
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun setAutoReconnect(enabled: Boolean) {
        hidController.setAutoReconnect(enabled)
    }

    fun triggerHaptic(view: View?, strong: Boolean = false) {
        if (!_settings.value.hapticEnabled || view == null) return
        val constant = if (strong) {
            HapticFeedbackConstants.CONTEXT_CLICK
        } else {
            HapticFeedbackConstants.KEYBOARD_TAP
        }
        view.performHapticFeedback(constant)
    }

    // PPT Timer Controls
    fun setPptTargetMinutes(minutes: Int) {
        timerJob?.cancel()
        _pptTimer.value = PptTimerState(
            elapsedSeconds = 0L,
            targetMinutes = minutes.coerceAtLeast(0),
            isRunning = false
        )
    }

    fun togglePptTimer() {
        val nextRunning = !_pptTimer.value.isRunning
        _pptTimer.update { it.copy(isRunning = nextRunning) }
        if (nextRunning) {
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (isActive) {
                    delay(1000L)
                    var pulseCount = 0
                    _pptTimer.update { cur ->
                        val nextElapsed = cur.elapsedSeconds + 1L
                        val targetSec = cur.targetMinutes * 60L
                        var warn = cur.warningTriggered
                        var over = cur.overtimeTriggered
                        if (cur.targetMinutes > 0) {
                            val rem = targetSec - nextElapsed
                            if (!warn && rem <= 60L && rem > 0L) {
                                warn = true
                                pulseCount = 1
                            }
                            if (!over && rem <= 0L) {
                                over = true
                                pulseCount = 2
                            }
                        }
                        cur.copy(
                            elapsedSeconds = nextElapsed,
                            warningTriggered = warn,
                            overtimeTriggered = over
                        )
                    }
                    if (pulseCount > 0) {
                        vibrateAlert(pulseCount)
                    }
                }
            }
        } else {
            timerJob?.cancel()
        }
    }

    fun resetPptTimer() {
        timerJob?.cancel()
        val target = _pptTimer.value.targetMinutes
        _pptTimer.value = PptTimerState(
            elapsedSeconds = 0L,
            targetMinutes = target,
            isRunning = false
        )
    }

    private fun vibrateAlert(pulses: Int) {
        val app = getApplication<Application>()
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            app.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            app.getSystemService(Vibrator::class.java)
        } ?: return
        if (!vibrator.hasVibrator()) return
        val timings = if (pulses == 2) longArrayOf(0, 180, 120, 220) else longArrayOf(0, 160)
        vibrator.vibrate(VibrationEffect.createWaveform(timings, -1))
    }

    /**
     * Handles physical volume button presses during PPT mode for eyes-free slide navigation.
     */
    fun handleVolumeKey(isVolumeUp: Boolean): Boolean {
        if (_currentMode.value == ControlMode.PPT && _settings.value.volumeKeysForPpt) {
            if (isVolumeUp) {
                hidController.sendKeyTap(HidKeyCodes.KEY_PAGE_UP)
            } else {
                hidController.sendKeyTap(HidKeyCodes.KEY_PAGE_DOWN)
            }
            return true
        }
        return false
    }

    // Convenience proxies
    fun setHostOs(os: HostOs) = hidController.setHostOs(os)
    fun sendShortcut(shortcut: SystemShortcut) = hidController.sendShortcut(shortcut)
    fun setAirMouseMode(mode: AirMouseActivationMode) = airMouseEngine.setActivationMode(mode)

    fun toggleMediaPlayPause(sendHid: Boolean = true) {
        if (sendHid) {
            hidController.sendConsumerTap(HidKeyCodes.CONSUMER_PLAY_PAUSE)
        }
        _isMediaPlaying.update { !it }
    }

    fun toggleMediaMute(sendHid: Boolean = true) {
        if (sendHid) {
            hidController.sendConsumerTap(HidKeyCodes.CONSUMER_MUTE)
        }
        _isMediaMuted.update { !it }
    }

    override fun onCleared() {
        timerJob?.cancel()
        airMouseEngine.stop()
        super.onCleared()
    }
}
