package com.vr.rangeslider.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SliderSpecTest {

    private val eps = 1e-4f

    @Test
    fun `snap rounds to nearest step and keeps valueTo reachable`() {
        val spec = SliderSpec(0f, 10f, stepSize = 3f)
        assertEquals(3f, spec.snap(4f), eps)
        assertEquals(9f, spec.snap(9.4f), eps)
        assertEquals(10f, spec.snap(9.6f), eps)
        assertEquals(0f, spec.snap(-5f), eps)
    }

    @Test
    fun `snap uses discrete values when given`() {
        val spec = SliderSpec(0f, 100f, stepSize = 1f, discreteValues = listOf(50f, 10f, 0f, 100f, 25f))
        assertEquals(25f, spec.snap(30f), eps)
        assertEquals(listOf(0f, 10f, 25f, 50f, 100f), spec.tickValues())
    }

    @Test
    fun `continuous slider only clamps`() {
        val spec = SliderSpec(0f, 1f)
        assertEquals(0.37f, spec.snap(0.37f), eps)
        assertTrue(spec.tickValues().isEmpty())
    }

    @Test
    fun `normalize orders, snaps and separates`() {
        val spec = SliderSpec(0f, 100f, stepSize = 10f, minSeparation = 20f)
        assertEquals(listOf(30f, 70f), spec.normalize(listOf(71f, 29f)))
        assertEquals(listOf(40f, 60f), spec.normalize(listOf(40f, 45f)))
        assertEquals(listOf(80f, 100f), spec.normalize(listOf(95f, 100f)))
    }

    @Test
    fun `normalize fills missing thumbs with defaults`() {
        val spec = SliderSpec(0f, 90f, rangeCount = 2)
        assertEquals(4, spec.thumbCount)
        assertEquals(listOf(0f, 30f, 60f, 90f), spec.normalize(emptyList()))
    }

    @Test
    fun `single mode has one thumb`() {
        val spec = SliderSpec(10f, 20f, mode = SliderMode.Single)
        assertEquals(listOf(15f), spec.normalize(listOf(15f, 18f)))
        assertEquals(listOf(12f), spec.moveThumb(listOf(15f), 0, 12f))
        assertEquals(listOf(10f..12f), spec.activeSegments(listOf(12f)))
    }

    @Test
    fun `centered mode fills from the anchor`() {
        val spec = SliderSpec(-50f, 50f, mode = SliderMode.Centered, anchorValue = 0f)
        assertEquals(listOf(0f), spec.defaultValues())
        assertEquals(listOf(-20f..0f), spec.activeSegments(listOf(-20f)))
        assertEquals(listOf(0f..30f), spec.activeSegments(listOf(30f)))
    }

    @Test
    fun `block collision stops at the neighbour minus separation`() {
        val spec = SliderSpec(0f, 100f, stepSize = 5f, minSeparation = 10f)
        assertEquals(listOf(40f, 50f), spec.moveThumb(listOf(20f, 50f), 0, 70f))
        assertEquals(listOf(20f, 30f), spec.moveThumb(listOf(20f, 50f), 1, 0f))
    }

    @Test
    fun `push collision moves neighbours until the bound`() {
        val spec = SliderSpec(0f, 100f, stepSize = 5f, minSeparation = 10f, collision = ThumbCollision.Push)
        assertEquals(listOf(70f, 80f), spec.moveThumb(listOf(20f, 50f), 0, 70f))
        assertEquals(listOf(90f, 100f), spec.moveThumb(listOf(20f, 50f), 0, 99f))
        assertEquals(listOf(0f, 10f), spec.moveThumb(listOf(20f, 50f), 1, 2f))
    }

    @Test
    fun `multi range push moves a whole chain`() {
        val spec = SliderSpec(0f, 100f, stepSize = 5f, rangeCount = 2, minSeparation = 5f, collision = ThumbCollision.Push)
        val moved = spec.moveThumb(listOf(10f, 20f, 30f, 40f), 1, 50f)
        assertEquals(listOf(10f, 50f, 55f, 60f), moved)
    }

    @Test
    fun `multi range block keeps ranges apart`() {
        val spec = SliderSpec(0f, 100f, rangeCount = 2)
        assertEquals(listOf(10f, 30f, 30f, 40f), spec.moveThumb(listOf(10f, 20f, 30f, 40f), 1, 35f))
    }

    @Test
    fun `active segments pair thumbs`() {
        val spec = SliderSpec(0f, 100f, rangeCount = 2)
        val values = listOf(10f, 20f, 50f, 70f)
        assertEquals(listOf(10f..20f, 50f..70f), spec.activeSegments(values))
        assertTrue(spec.isInSelection(60f, values))
        assertFalse(spec.isInSelection(30f, values))
        assertEquals(1, spec.rangeIndexOf(3))
    }

    @Test
    fun `stepFrom walks steps and discrete values`() {
        val spec = SliderSpec(0f, 100f, stepSize = 25f)
        assertEquals(75f, spec.stepFrom(50f, +1), eps)
        assertEquals(100f, spec.stepFrom(100f, +1), eps)
        val discrete = SliderSpec(0f, 100f, discreteValues = listOf(0f, 10f, 60f))
        assertEquals(60f, discrete.stepFrom(10f, +1), eps)
        assertEquals(51f, SliderSpec(0f, 100f).stepFrom(50f, +1), eps)
    }

    @Test
    fun `tick values include valueTo when range is not a multiple of the step`() {
        assertEquals(listOf(0f, 4f, 8f, 10f), SliderSpec(0f, 10f, stepSize = 4f).tickValues())
        assertTrue(SliderSpec(0f, 1000f, stepSize = 1f).tickValues().isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `invalid bounds are rejected`() {
        SliderSpec(5f, 5f)
    }
}
