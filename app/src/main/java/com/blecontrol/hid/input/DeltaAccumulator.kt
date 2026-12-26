package com.blecontrol.hid.input

import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Preserves fractional cursor/scroll remainder between frames so slow movement
 * never gets lost to integer truncation.
 */
class SubpixelAccumulator {
    private var remX = 0f
    private var remY = 0f

    fun accumulate(dx: Float, dy: Float): Pair<Int, Int> {
        remX += dx
        remY += dy
        val intX = remX.toInt()
        val intY = remY.toInt()
        remX -= intX
        remY -= intY
        return intX to intY
    }

    fun reset() {
        remX = 0f
        remY = 0f
    }
}

object PointerCurve {
    /**
     * Applies smooth pointer acceleration: gentle movement remains precise while
     * fast swipes scale super-linearly.
     */
    fun scaleTrackpadDelta(
        dx: Float,
        dy: Float,
        sensitivity: Float,
        pointerAcceleration: Boolean
    ): Pair<Float, Float> {
        if (!pointerAcceleration) {
            return (dx * sensitivity) to (dy * sensitivity)
        }
        val speed = hypot(dx, dy)
        val accelGain = when {
            speed < 1.5f -> 0.72f
            speed < 8f -> 0.72f + ((speed - 1.5f) / 6.5f) * 0.65f
            else -> (1.37f + ((speed - 8f) / 14f).pow(1.1f)).coerceAtMost(2.8f)
        }
        val totalGain = sensitivity * accelGain
        return (dx * totalGain) to (dy * totalGain)
    }

    /**
     * Converts gyroscope angular velocity (rad/s) into smooth screen pixel deltas
     * with deadzone suppression, adaptive gain, and sample-period (dt) normalization
     * so 100Hz and 400Hz gyroscopes feel consistent.
     */
    fun scaleGyroDelta(
        yawRate: Float,
        pitchRate: Float,
        sensitivity: Float,
        dtSeconds: Float = 0.01f,
        deadzoneRadPerSec: Float = 0.025f
    ): Pair<Float, Float> {
        val rawX = -yawRate
        val rawY = -pitchRate
        val mag = hypot(rawX, rawY)
        if (mag <= deadzoneRadPerSec) return 0f to 0f

        val effectiveMag = mag - deadzoneRadPerSec
        val unitX = rawX / mag
        val unitY = rawY / mag

        // Subtle quadratic boost for rapid wrist flicks while keeping fine aiming steady
        val curvedSpeed = effectiveMag * (1f + (effectiveMag * 0.55f).coerceAtMost(1.8f))
        val dtNormalized = (dtSeconds / 0.01f).coerceIn(0.2f, 3.0f)
        val baseScale = 14.5f * sensitivity * dtNormalized
        return (unitX * curvedSpeed * baseScale) to (unitY * curvedSpeed * baseScale)
    }

    fun smoothScrollSteps(accumulatedPx: Float, stepPx: Float = 26f): Pair<Int, Float> {
        val steps = (accumulatedPx / stepPx).toInt()
        val remainder = accumulatedPx - steps * stepPx
        return steps to remainder
    }

    fun roundClamp(value: Float, min: Int = -127, max: Int = 127): Int =
        value.roundToInt().coerceIn(min, max)
}
