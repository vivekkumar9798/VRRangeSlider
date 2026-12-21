package com.vr.rangeslider.core.engine

import com.vr.rangeslider.core.model.SliderSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThumbPickerTest {

    private val spec = SliderSpec(0f, 100f)

    @Test
    fun `picks the nearest thumb`() {
        val pick = ThumbPicker.pick(spec, listOf(20f, 80f), 30f, hitRadius = 5f)
        assertEquals(0, pick.thumbIndex)
        assertEquals(false, pick.isOnThumb)
        assertEquals(1, ThumbPicker.pick(spec, listOf(20f, 80f), 78f, 5f).thumbIndex)
    }

    @Test
    fun `stacked thumbs wait for the drag direction`() {
        val pick = ThumbPicker.pick(spec, listOf(50f, 50f), 50f, 5f)
        assertNull(pick.thumbIndex)
        assertTrue(pick.isOnThumb)
        assertEquals(0, ThumbPicker.resolveByDirection(pick, -1f))
        assertEquals(1, ThumbPicker.resolveByDirection(pick, 1f))
    }

    @Test
    fun `stacked thumbs at a bound pick the movable one`() {
        assertEquals(1, ThumbPicker.pick(spec, listOf(0f, 0f), 0f, 5f).thumbIndex)
        assertEquals(0, ThumbPicker.pick(spec, listOf(100f, 100f), 100f, 5f).thumbIndex)
    }

    @Test
    fun `multi range picks across ranges`() {
        val multi = SliderSpec(0f, 100f, rangeCount = 2)
        assertEquals(2, ThumbPicker.pick(multi, listOf(10f, 20f, 60f, 90f), 58f, 5f).thumbIndex)
    }
}
