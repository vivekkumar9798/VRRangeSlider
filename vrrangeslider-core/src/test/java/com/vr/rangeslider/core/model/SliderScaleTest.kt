package com.vr.rangeslider.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SliderScaleTest {

    @Test
    fun `linear scale matches the old math`() {
        val spec = SliderSpec(0f, 200f)
        assertEquals(0.25f, spec.fractionOf(50f), 1e-6f)
        assertEquals(150f, spec.valueAt(0.75f), 1e-4f)
    }

    @Test
    fun `logarithmic scale with positive start multiplies along the track`() {
        val spec = SliderSpec(10f, 1000f, scale = SliderScale.Logarithmic)
        assertEquals(0.5f, spec.fractionOf(100f), 1e-4f)
        assertEquals(100f, spec.valueAt(0.5f), 1e-2f)
    }

    @Test
    fun `logarithmic scale from zero gives small values more room`() {
        val spec = SliderSpec(0f, 1_000_000f, scale = SliderScale.Logarithmic)
        assertTrue(spec.fractionOf(1000f) > 0.4f)
        assertEquals(1000f, spec.valueAt(spec.fractionOf(1000f)), 0.5f)
    }

    @Test
    fun `ends map exactly on every scale`() {
        for (scale in listOf(SliderScale.Linear, SliderScale.Logarithmic, SliderScale.Power(2f), SliderScale.Power(0.5f))) {
            val spec = SliderSpec(0f, 500f, scale = scale)
            assertEquals(0f, spec.fractionOf(0f), 1e-6f)
            assertEquals(1f, spec.fractionOf(500f), 1e-6f)
            assertEquals(0f, spec.valueAt(0f), 1e-6f)
            assertEquals(500f, spec.valueAt(1f), 1e-6f)
        }
    }

    @Test
    fun `power scale round trips`() {
        val spec = SliderSpec(0f, 100f, scale = SliderScale.Power(2f))
        assertEquals(0.5f, spec.fractionOf(25f), 1e-5f)
        for (v in listOf(1f, 7f, 33f, 80f)) assertEquals(v, spec.valueAt(spec.fractionOf(v)), 1e-3f)
    }

    @Test
    fun `continuous keyboard step moves along the track on a custom scale`() {
        val spec = SliderSpec(1f, 10_000f, scale = SliderScale.Logarithmic)
        val next = spec.stepFrom(1f, 1)
        assertEquals(0.01f, spec.fractionOf(next), 1e-4f)
    }

    @Test
    fun `lerp moves evenly along the track on a log scale`() {
        val spec = SliderSpec(1f, 10_000f, scale = SliderScale.Logarithmic)
        assertEquals(100f, spec.lerp(1f, 10_000f, 0.5f), 0.05f)
        assertEquals(50f, SliderSpec(0f, 100f).lerp(0f, 100f, 0.5f), 1e-6f)
    }

    @Test
    fun `auto move follows the scale when given a spec`() {
        val spec = SliderSpec(1f, 10_000f, scale = SliderScale.Logarithmic)
        val move = com.vr.rangeslider.core.motion.AutoMove(
            listOf(1f), listOf(10_000f), kotlin.time.Duration.parse("1s"), spec = spec,
        )
        assertEquals(100f, move.valuesAt(500)[0], 0.05f)
    }
}
