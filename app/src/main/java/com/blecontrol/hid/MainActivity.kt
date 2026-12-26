package com.blecontrol.hid

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PresentToAll
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.blecontrol.hid.hid.BluetoothHidService
import com.blecontrol.hid.hid.ConnectionStatus
import com.blecontrol.hid.ui.ControlMode
import com.blecontrol.hid.ui.ControlViewModel
import com.blecontrol.hid.ui.components.BluetoothConnectionSheet
import com.blecontrol.hid.ui.components.SettingsSheet
import com.blecontrol.hid.ui.components.TopStatusBar
import com.blecontrol.hid.ui.screens.AirMouseScreen
import com.blecontrol.hid.ui.screens.KeyboardScreen
import com.blecontrol.hid.ui.screens.MediaScreen
import com.blecontrol.hid.ui.screens.NumpadScreen
import com.blecontrol.hid.ui.screens.PptScreen
import com.blecontrol.hid.ui.screens.TrackpadScreen
import com.blecontrol.hid.ui.theme.AppThemeMode
import com.blecontrol.hid.ui.theme.BleColors
import com.blecontrol.hid.ui.theme.BleControlTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ControlViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settings by viewModel.settings.collectAsState()
            val isLightTheme = settings.themeMode == AppThemeMode.LIGHT

            LaunchedEffect(settings.keepScreenOn) {
                if (settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            LaunchedEffect(isLightTheme) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = isLightTheme
                controller.isAppearanceLightNavigationBars = isLightTheme
            }

            BleControlTheme(themeMode = settings.themeMode) {
                BleControlRoot(
                    viewModel = viewModel,
                    requiredPermissions = requiredRuntimePermissions(),
                    onStartHidService = { BluetoothHidService.start(this) },
                    onEnableBluetooth = { requestEnableBluetooth() },
                    onMakeDiscoverable = { requestMakeDiscoverable() },
                    onOpenBluetoothSettings = {
                        startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppForegroundChanged(true)
        if (hasBluetoothConnectPermission()) {
            BluetoothHidService.start(this)
            viewModel.hidController.initialize()
        }
    }

    override fun onPause() {
        viewModel.onAppForegroundChanged(false)
        super.onPause()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> {
                if (viewModel.handleVolumeKey(isVolumeUp = true)) return true
            }
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                if (viewModel.handleVolumeKey(isVolumeUp = false)) return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun requiredRuntimePermissions(): Array<String> = buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            add(Manifest.permission.BLUETOOTH_CONNECT)
            add(Manifest.permission.BLUETOOTH_SCAN)
            add(Manifest.permission.BLUETOOTH_ADVERTISE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }.toTypedArray()

    private fun hasBluetoothConnectPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    private fun requestEnableBluetooth() {
        if (hasBluetoothConnectPermission()) {
            startActivity(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
        }
    }

    @SuppressLint("MissingPermission")
    private fun requestMakeDiscoverable() {
        if (hasBluetoothConnectPermission()) {
            val intent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
                putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 180)
            }
            startActivity(intent)
        }
    }
}

@Composable
private fun BleControlRoot(
    viewModel: ControlViewModel,
    requiredPermissions: Array<String>,
    onStartHidService: () -> Unit,
    onEnableBluetooth: () -> Unit,
    onMakeDiscoverable: () -> Unit,
    onOpenBluetoothSettings: () -> Unit
) {
    val view = LocalView.current
    val hidState by viewModel.hidState.collectAsState()
    val currentMode by viewModel.currentMode.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val airMouseState by viewModel.airMouseState.collectAsState()
    val pptTimer by viewModel.pptTimer.collectAsState()
    val isMediaPlaying by viewModel.isMediaPlaying.collectAsState()
    val isMediaMuted by viewModel.isMediaMuted.collectAsState()
    val isImmersive by viewModel.isImmersive.collectAsState()

    var showConnectionSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onStartHidService()
        viewModel.hidController.initialize()
    }

    LaunchedEffect(Unit) {
        if (requiredPermissions.isNotEmpty()) {
            permissionLauncher.launch(requiredPermissions)
        } else {
            onStartHidService()
            viewModel.hidController.initialize()
        }
    }

    Scaffold(
        containerColor = BleColors.Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            AnimatedVisibility(visible = !isImmersive) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BleColors.Background)
                        .statusBarsPadding()
                ) {
                    TopStatusBar(
                        hidState = hidState,
                        onOpenConnectionSheet = {
                            viewModel.hidController.refreshBondedDevices()
                            showConnectionSheet = true
                        },
                        onSelectHostOs = { viewModel.setHostOs(it) },
                        onOpenSettings = { showSettingsSheet = true }
                    )

                    AnimatedVisibility(visible = hidState.status != ConnectionStatus.CONNECTED) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                                .padding(bottom = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BleColors.Accent.copy(alpha = 0.11f))
                                .border(
                                    1.dp,
                                    BleColors.Accent.copy(alpha = 0.3f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    viewModel.hidController.refreshBondedDevices()
                                    showConnectionSheet = true
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bluetooth,
                                contentDescription = null,
                                tint = BleColors.Accent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (hidState.status) {
                                    ConnectionStatus.PERMISSION_REQUIRED ->
                                        "请先授予蓝牙权限以启用键鼠模拟（点此授权）"
                                    ConnectionStatus.BLUETOOTH_OFF ->
                                        "手机蓝牙未开启（点此开启并连接设备）"
                                    else -> "未连接设备 · 点击选择电脑/平板/手机配对并连接"
                                },
                                color = BleColors.Accent,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            AnimatedVisibility(visible = !isImmersive) {
                ModeBottomNavigation(
                    currentMode = currentMode,
                    onSelectMode = { mode ->
                        viewModel.selectMode(mode)
                        viewModel.triggerHaptic(view, strong = false)
                    }
                )
            }
        }
    ) { innerPadding ->
        val contentModifier = if (isImmersive) {
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        } else {
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        }

        Box(modifier = contentModifier) {
            when (currentMode) {
                ControlMode.TRACKPAD -> TrackpadScreen(
                    hidController = viewModel.hidController,
                    settings = settings,
                    isImmersive = isImmersive,
                    onToggleImmersive = { viewModel.setImmersive(!isImmersive) },
                    onTriggerHaptic = { strong -> viewModel.triggerHaptic(view, strong) }
                )
                ControlMode.AIR_MOUSE -> AirMouseScreen(
                    hidController = viewModel.hidController,
                    airMouseEngine = viewModel.airMouseEngine,
                    airMouseState = airMouseState,
                    settings = settings,
                    onSensitivityChange = { viewModel.setAirMouseSensitivity(it) },
                    onTriggerHaptic = { strong -> viewModel.triggerHaptic(view, strong) }
                )
                ControlMode.KEYBOARD -> KeyboardScreen(
                    hidController = viewModel.hidController,
                    hidState = hidState,
                    onTriggerHaptic = { strong -> viewModel.triggerHaptic(view, strong) }
                )
                ControlMode.NUMPAD -> NumpadScreen(
                    hidController = viewModel.hidController,
                    hidState = hidState,
                    onTriggerHaptic = { strong -> viewModel.triggerHaptic(view, strong) }
                )
                ControlMode.PPT -> PptScreen(
                    hidController = viewModel.hidController,
                    hidState = hidState,
                    airMouseEngine = viewModel.airMouseEngine,
                    airMouseState = airMouseState,
                    timerState = pptTimer,
                    settings = settings,
                    isImmersive = isImmersive,
                    onToggleImmersive = { viewModel.setImmersive(!isImmersive) },
                    onToggleTimer = { viewModel.togglePptTimer() },
                    onResetTimer = { viewModel.resetPptTimer() },
                    onSelectTargetMinutes = { mins -> viewModel.setPptTargetMinutes(mins) },
                    onTriggerHaptic = { strong -> viewModel.triggerHaptic(view, strong) }
                )
                ControlMode.MEDIA -> MediaScreen(
                    hidController = viewModel.hidController,
                    isPlaying = isMediaPlaying,
                    isMuted = isMediaMuted,
                    onTogglePlayPause = { sendHid -> viewModel.toggleMediaPlayPause(sendHid) },
                    onToggleMute = { sendHid -> viewModel.toggleMediaMute(sendHid) },
                    onTriggerHaptic = { strong -> viewModel.triggerHaptic(view, strong) }
                )
            }
        }
    }

    if (showConnectionSheet) {
        BluetoothConnectionSheet(
            hidState = hidState,
            onDismiss = { showConnectionSheet = false },
            onRequestPermissions = { permissionLauncher.launch(requiredPermissions) },
            onEnableBluetooth = onEnableBluetooth,
            onMakeDiscoverable = onMakeDiscoverable,
            onOpenSystemBluetoothSettings = onOpenBluetoothSettings,
            onRefreshDevices = {
                viewModel.hidController.initialize()
                viewModel.hidController.refreshBondedDevices()
            },
            onConnectDevice = { address -> viewModel.hidController.connect(address) },
            onDisconnect = { viewModel.hidController.disconnect() }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            settings = settings,
            airMouseSensitivity = airMouseState.sensitivity,
            autoReconnect = hidState.autoReconnect,
            onDismiss = { showSettingsSheet = false },
            onTrackpadSensitivityChange = { viewModel.setTrackpadSensitivity(it) },
            onAirMouseSensitivityChange = { viewModel.setAirMouseSensitivity(it) },
            onPointerAccelerationChange = { viewModel.setPointerAcceleration(it) },
            onNaturalScrollingChange = { viewModel.setNaturalScrolling(it) },
            onHapticChange = { viewModel.setHapticEnabled(it) },
            onVolumePptChange = { viewModel.setVolumeKeysForPpt(it) },
            onKeepScreenOnChange = { viewModel.setKeepScreenOn(it) },
            onAutoReconnectChange = { viewModel.setAutoReconnect(it) },
            onThemeModeChange = { viewModel.setThemeMode(it) }
        )
    }
}

@Composable
private fun ModeBottomNavigation(
    currentMode: ControlMode,
    onSelectMode: (ControlMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BleColors.Surface)
            .border(1.dp, BleColors.Border)
            .navigationBarsPadding()
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ControlMode.entries.forEach { mode ->
            val selected = mode == currentMode
            val icon = when (mode) {
                ControlMode.TRACKPAD -> Icons.Rounded.Mouse
                ControlMode.AIR_MOUSE -> Icons.Rounded.ScreenRotation
                ControlMode.KEYBOARD -> Icons.Rounded.Keyboard
                ControlMode.NUMPAD -> Icons.Rounded.Dialpad
                ControlMode.PPT -> Icons.Rounded.PresentToAll
                ControlMode.MEDIA -> Icons.Rounded.OndemandVideo
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected) BleColors.Accent.copy(alpha = 0.16f)
                        else BleColors.Surface
                    )
                    .clickable { onSelectMode(mode) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = mode.label,
                    tint = if (selected) BleColors.Accent else BleColors.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = mode.label,
                    color = if (selected) BleColors.Accent else BleColors.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
    }
}
