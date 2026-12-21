package com.vr.rangeslider.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DualModeTest {

    private val spec = SliderSpec(valueFrom = 0f, valueTo = 100f, stepSize = 5f, mode = SliderMode.Dual, minSeparation = 10f)

    @Test
    fun `dual has two thumbs that keep their order as given`() {
        assertEquals(2, spec.thumbCount)
        assertEquals(listOf(80f, 20f), spec.normalize(listOf(81f, 19f)))
    }

    @Test
    fun `thumbs pass each other freely`() {
        assertEquals(listOf(70f, 40f), spec.moveThumb(listOf(10f, 40f), 0, 69f))
        assertEquals(listOf(40f, 40f), spec.moveThumb(listOf(10f, 40f), 0, 40f))
    }

    @Test
    fun `no filled range and one color slot per thumb`() {
        assertTrue(spec.activeSegments(listOf(10f, 40f)).isEmpty())
        assertEquals(1, spec.rangeIndexOf(1))
        assertEquals(40f..40f, spec.accentSpan(1, listOf(10f, 40f)))
    }
}
