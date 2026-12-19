package com.blecontrol.hid.input

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AirMouseActivationMode(val label: String) {
    HOLD_TO_MOVE("按住激活"),
    CONTINUOUS("持续开启")
}

data class AirMouseState(
    val hasGyroscope: Boolean = true,
    val isListening: Boolean = false,
    val isMovingActive: Boolean = false,
    val activationMode: AirMouseActivationMode = AirMouseActivationMode.HOLD_TO_MOVE,
    val sensitivity: Float = 1.3f,
    val isCalibrating: Boolean = false,
    val calibrationProgress: Float = 0f
)

class AirMouseEngine(
    context: Context,
    private val onMoveDelta: (dx: Int, dy: Int) -> Unit
) : SensorEventListener {

    private val sensorManager: SensorManager =
        context.getSystemService(SensorManager::class.java)
    private val gyroscope: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val _state = MutableStateFlow(AirMouseState(hasGyroscope = gyroscope != null))
    val state: StateFlow<AirMouseState> = _state.asStateFlow()

    private val accumulator = SubpixelAccumulator()

    private var filteredYaw = 0f
    private var filteredPitch = 0f
    private var biasX = 0f
    private var biasY = 0f
    private var biasZ = 0f

    private var calibrationSamples = 0
    private var calibSumX = 0f
    private var calibSumY = 0f
    private var calibSumZ = 0f

    private var isHoldPressed = false
    private var isContinuousPaused = false

    fun start() {
        val sensor = gyroscope ?: return
        if (_state.value.isListening) return
        accumulator.reset()
        filteredYaw = 0f
        filteredPitch = 0f
        sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        updateListeningState(true)
    }

    fun stop() {
        if (!_state.value.isListening) return
        sensorManager.unregisterListener(this)
        isHoldPressed = false
        accumulator.reset()
        updateListeningState(false)
    }

    fun setActivationMode(mode: AirMouseActivationMode) {
        isHoldPressed = false
        isContinuousPaused = false
        accumulator.reset()
        _state.update {
            it.copy(
                activationMode = mode,
                isMovingActive = mode == AirMouseActivationMode.CONTINUOUS && it.isListening
            )
        }
    }

    fun setHoldPressed(pressed: Boolean) {
        isHoldPressed = pressed
        if (!pressed) {
            accumulator.reset()
            filteredYaw = 0f
            filteredPitch = 0f
        }
        refreshActiveFlag()
    }

    fun toggleContinuousPause() {
        isContinuousPaused = !isContinuousPaused
        if (isContinuousPaused) {
            accumulator.reset()
            filteredYaw = 0f
            filteredPitch = 0f
        }
        refreshActiveFlag()
    }

    fun setSensitivity(value: Float) {
        _state.update { it.copy(sensitivity = value.coerceIn(0.4f, 3.0f)) }
    }

    fun startCalibration() {
        if (gyroscope == null) return
        calibrationSamples = 0
        calibSumX = 0f
        calibSumY = 0f
        calibSumZ = 0f
        _state.update { it.copy(isCalibrating = true, calibrationProgress = 0f) }
    }

    private fun updateListeningState(listening: Boolean) {
        _state.update {
            val active = when {
                !listening -> false
                it.activationMode == AirMouseActivationMode.CONTINUOUS -> !isContinuousPaused
                else -> isHoldPressed
            }
            it.copy(isListening = listening, isMovingActive = active)
        }
    }

    private fun refreshActiveFlag() {
        _state.update {
            val active = when {
                !it.isListening -> false
                it.activationMode == AirMouseActivationMode.CONTINUOUS -> !isContinuousPaused
                else -> isHoldPressed
            }
            it.copy(isMovingActive = active)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_GYROSCOPE) return
        val rawX = event.values[0]
        val rawY = event.values[1]
        val rawZ = event.values[2]

        val current = _state.value
        if (current.isCalibrating) {
            calibSumX += rawX
            calibSumY += rawY
            calibSumZ += rawZ
            calibrationSamples++
            if (calibrationSamples >= CALIBRATION_SAMPLE_COUNT) {
                biasX = calibSumX / calibrationSamples
                biasY = calibSumY / calibrationSamples
                biasZ = calibSumZ / calibrationSamples
                _state.update { it.copy(isCalibrating = false, calibrationProgress = 1f) }
            } else {
                _state.update {
                    it.copy(calibrationProgress = calibrationSamples.toFloat() / CALIBRATION_SAMPLE_COUNT)
                }
            }
            return
        }

        if (!current.isMovingActive) return

        val pitch = rawX - biasX
        val yaw = rawZ - biasZ

        val alpha = 0.45f
        filteredPitch = filteredPitch * (1f - alpha) + pitch * alpha
        filteredYaw = filteredYaw * (1f - alpha) + yaw * alpha

        val (scaledX, scaledY) = PointerCurve.scaleGyroDelta(
            yawRate = filteredYaw,
            pitchRate = filteredPitch,
            sensitivity = current.sensitivity
        )
        val (dx, dy) = accumulator.accumulate(scaledX, scaledY)
        if (dx != 0 || dy != 0) {
            onMoveDelta(dx, dy)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val CALIBRATION_SAMPLE_COUNT = 45
    }
}
