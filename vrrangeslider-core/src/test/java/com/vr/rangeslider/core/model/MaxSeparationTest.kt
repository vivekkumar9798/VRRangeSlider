package com.vr.rangeslider.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MaxSeparationTest {

    @Test
    fun `end thumb stops at max separation`() {
        val spec = SliderSpec(0f, 100f, maxSeparation = 30f)
        assertEquals(listOf(10f, 40f), spec.moveThumb(listOf(10f, 20f), 1, 90f))
    }

    @Test
    fun `start thumb stops at max separation`() {
        val spec = SliderSpec(0f, 100f, maxSeparation = 30f)
        assertEquals(listOf(50f, 80f), spec.moveThumb(listOf(60f, 80f), 0, 5f))
    }

    @Test
    fun `push collision still respects max separation`() {
        val spec = SliderSpec(0f, 100f, maxSeparation = 20f, collision = ThumbCollision.Push)
        assertEquals(listOf(20f, 40f), spec.moveThumb(listOf(30f, 40f), 0, 0f))
    }

    @Test
    fun `stepped max separation snaps inside the limit`() {
        val spec = SliderSpec(0f, 100f, stepSize = 10f, maxSeparation = 25f)
        assertEquals(listOf(10f, 30f), spec.moveThumb(listOf(10f, 20f), 1, 90f))
    }

    @Test
    fun `normalize shrinks ranges that are too wide`() {
        val spec = SliderSpec(0f, 100f, rangeCount = 2, maxSeparation = 10f)
        assertEquals(listOf(0f, 10f, 50f, 60f), spec.normalize(listOf(0f, 40f, 50f, 100f)))
    }

    @Test
    fun `dual mode ignores max separation`() {
        val spec = SliderSpec(0f, 100f, mode = SliderMode.Dual, maxSeparation = 10f)
        assertEquals(listOf(0f, 90f), spec.moveThumb(listOf(0f, 5f), 1, 90f))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `max separation below min separation is rejected`() {
        SliderSpec(0f, 100f, minSeparation = 20f, maxSeparation = 10f)
    }
}
