package com.vr.rangeslider.core.layout

import com.vr.rangeslider.core.model.SliderSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HistogramTest {

    private fun metrics(histogram: Float, tooltip: Float = 0f, overlap: Boolean = true) = SliderMetrics(
        thumbWidth = 20f, thumbHeight = 20f, thumbPressedScale = 1f, haloRadius = 0f, touchTargetSize = 40f,
        trackHeight = 4f, tooltipHeight = tooltip, tooltipMargin = 0f, tickLabelHeight = 0f, tickLabelMargin = 0f,
        histogramHeight = histogram, histogramMargin = 4f, tooltipOverHistogram = overlap,
    )

    @Test
    fun `bubble floats over the histogram by default`() {
        assertEquals(40f + 24f, metrics(30f, tooltip = 20f).contentHeight, 1e-4f)
        val g = SliderGeometry.compute(metrics(30f, tooltip = 20f), 200f, 64f, 0f, 0f, 0f, 0f, isRtl = false)
        assertEquals(g.centerY - 10f, g.tooltipBottom, 1e-4f)
    }

    @Test
    fun `bubble can sit above the histogram instead`() {
        assertEquals(40f + 24f + 20f, metrics(30f, tooltip = 20f, overlap = false).contentHeight, 1e-4f)
        val g = SliderGeometry.compute(metrics(30f, tooltip = 20f, overlap = false), 200f, 84f, 0f, 0f, 0f, 0f, isRtl = false)
        assertEquals(g.histogramTop, g.tooltipBottom, 1e-4f)
    }

    @Test
    fun `histogram adds room above the thumbs`() {
        assertEquals(40f, metrics(0f).contentHeight, 1e-4f)
        assertEquals(40f + 10f + 4f + 30f - 20f, metrics(30f).contentHeight, 1e-4f)
    }

    @Test
    fun `bars sit just above the thumb`() {
        val g = SliderGeometry.compute(metrics(30f), 200f, 64f, 0f, 0f, 0f, 0f, isRtl = false)
        assertEquals(g.centerY - 14f, g.histogramBottom, 1e-4f)
        assertEquals(30f, g.histogramHeight, 1e-4f)
        assertEquals(0f, g.histogramTop, 1e-4f)
    }

    @Test
    fun `bars inside the range are selected`() {
        val spec = SliderSpec(0f, 100f)
        val values = listOf(30f, 60f)
        assertFalse(Histogram.isSelected(spec, values, 0, 10))
        assertTrue(Histogram.isSelected(spec, values, 4, 10))
        assertFalse(Histogram.isSelected(spec, values, 6, 10))
    }

    @Test
    fun `levels are relative to the tallest bar`() {
        val data = listOf(1f, 4f, -2f)
        assertEquals(0.25f, Histogram.level(data, 0, 4f), 1e-6f)
        assertEquals(0f, Histogram.level(data, 2, 4f), 1e-6f)
    }
}
