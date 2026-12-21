package com.vr.rangeslider.core.layout

import com.vr.rangeslider.core.model.SliderOrientation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SliderGeometryTest {
    private val metrics = SliderMetrics(
        thumbWidth = 20f, thumbHeight = 20f, thumbPressedScale = 1f, haloRadius = 0f, touchTargetSize = 40f,
        trackHeight = 4f, tooltipHeight = 30f, tooltipMargin = 6f, tickLabelHeight = 10f, tickLabelMargin = 4f,
    )

    @Test
    fun `content height stacks tooltip, thumb band and labels`() {
        assertEquals(36f + 40f + 14f, metrics.contentHeight, 1e-4f)
    }

    @Test
    fun `track is inset by half the touch target and mirrors in rtl`() {
        val ltr = SliderGeometry.compute(metrics, 240f, 90f, 0f, 0f, 0f, 0f, isRtl = false)
        assertEquals(20f, ltr.trackStart, 1e-4f)
        assertEquals(220f, ltr.trackEnd, 1e-4f)
        assertEquals(56f, ltr.centerY, 1e-4f)
        assertEquals(70f, ltr.xAt(0.25f), 1e-4f)
        val rtl = ltr.copy(isRtl = true)
        assertEquals(170f, rtl.xAt(0.25f), 1e-4f)
        assertEquals(0.25f, rtl.fractionAt(170f), 1e-4f)
    }

    @Test
    fun `bubbles stay inside bounds`() {
        assertEquals(0f, SliderGeometry.placeBubble(5f, 40f, 0f, 200f), 1e-4f)
        assertEquals(160f, SliderGeometry.placeBubble(198f, 40f, 0f, 200f), 1e-4f)
        assertEquals(80f, SliderGeometry.placeBubble(100f, 40f, 0f, 200f), 1e-4f)
    }

    @Test
    fun `vertical runs bottom to top and ignores rtl`() {
        val g = SliderGeometry.compute(metrics, 90f, 240f, 0f, 0f, 0f, 0f, isRtl = true, orientation = SliderOrientation.Vertical)
        assertEquals(20f, g.trackStart, 1e-4f)
        assertEquals(220f, g.trackEnd, 1e-4f)
        assertEquals(false, g.isRtl)
        assertEquals(70f, g.xAt(0.25f), 1e-4f)
        assertEquals(70f, g.alongAxis(10f, 170f), 1e-4f)
        assertEquals(170f, g.screenY(70f, 30f), 1e-4f)
        assertEquals(30f, g.screenX(70f, 30f), 1e-4f)
    }

    @Test
    fun `close bubbles are pushed apart`() {
        val (a, b) = SliderGeometry.separate(100f, 104f, 20f, 0f, 200f)
        assertEquals(20f, b - a, 1e-4f)
        assertEquals(102f, (a + b) / 2f, 1e-4f)
        assertEquals(10f to 60f, SliderGeometry.separate(10f, 60f, 20f, 0f, 200f))
    }
}
