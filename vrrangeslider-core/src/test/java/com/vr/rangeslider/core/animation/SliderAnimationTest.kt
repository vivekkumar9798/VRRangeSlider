package com.vr.rangeslider.core.animation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SliderAnimationTest {

    @Test
    fun `every preset starts at zero and settles at one`() {
        SliderAnimation.entries.filter { it != SliderAnimation.None }.forEach {
            assertEquals(it.name, 0f, it.transform(0f), 1e-3f)
            assertEquals(it.name, 1f, it.transform(1f), 1e-3f)
        }
    }

    @Test
    fun `none jumps straight to the end`() {
        assertEquals(1f, SliderAnimation.None.transform(0.2f), 0f)
        assertEquals(0, SliderAnimation.None.durationMillis)
    }

    @Test
    fun `smooth matches the standard easing curve`() {
        val mid = SliderAnimation.Smooth.transform(0.5f)
        assertTrue(mid in 0.75f..0.85f)
    }

    @Test
    fun `bouncy and elastic overshoot while bounce stays inside`() {
        val samples = (1..99).map { it / 100f }
        assertTrue(samples.any { SliderAnimation.Bouncy.transform(it) > 1f })
        assertTrue(samples.any { SliderAnimation.Elastic.transform(it) > 1f })
        assertTrue(samples.all { SliderAnimation.Bounce.transform(it) in 0f..1f })
    }

    @Test
    fun `input outside the unit range is clamped`() {
        assertEquals(1f, SliderAnimation.Smooth.transform(4f), 1e-4f)
        assertEquals(0f, SliderAnimation.Linear.transform(-1f), 0f)
    }
}
