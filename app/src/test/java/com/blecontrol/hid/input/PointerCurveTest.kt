package com.blecontrol.hid.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PointerCurveTest {

    @Test
    fun subpixelAccumulatorPreservesFractionalMovementAcrossFrames() {
        val acc = SubpixelAccumulator()
        assertEquals(0 to 0, acc.accumulate(0.4f, -0.4f))
        assertEquals(0 to 0, acc.accumulate(0.4f, -0.4f))
        assertEquals(1 to -1, acc.accumulate(0.4f, -0.4f))
        // Remainder should now be (0.2, -0.2)
        assertEquals(1 to 0, acc.accumulate(0.9f, 0f))
    }

    @Test
    fun gyroDeadzoneSuppressesMicroJitter() {
        val (dx, dy) = PointerCurve.scaleGyroDelta(
            yawRate = 0.01f,
            pitchRate = -0.015f,
            sensitivity = 1.5f
        )
        assertEquals(0f, dx, 0.0001f)
        assertEquals(0f, dy, 0.0001f)

        val (moveX, moveY) = PointerCurve.scaleGyroDelta(
            yawRate = -0.5f,
            pitchRate = 0.25f,
            sensitivity = 1.0f
        )
        assertTrue(moveX > 0f)
        assertTrue(moveY < 0f)
    }

    @Test
    fun smoothScrollStepsTracksRemainder() {
        val (step1, rem1) = PointerCurve.smoothScrollSteps(15f, stepPx = 25f)
        assertEquals(0, step1)
        assertEquals(15f, rem1, 0.001f)

        val (step2, rem2) = PointerCurve.smoothScrollSteps(rem1 + 20f, stepPx = 25f)
        assertEquals(1, step2)
        assertEquals(10f, rem2, 0.001f)
    }

    @Test
    fun gyroDtNormalizationKeepsMovementConsistentAcrossSamplingRates() {
        val (dx100Hz, _) = PointerCurve.scaleGyroDelta(
            yawRate = -1.0f,
            pitchRate = 0f,
            sensitivity = 1.0f,
            dtSeconds = 0.01f
        )
        val (dx400Hz, _) = PointerCurve.scaleGyroDelta(
            yawRate = -1.0f,
            pitchRate = 0f,
            sensitivity = 1.0f,
            dtSeconds = 0.0025f
        )
        assertEquals(dx100Hz, dx400Hz * 4f, 0.001f)
    }
}
