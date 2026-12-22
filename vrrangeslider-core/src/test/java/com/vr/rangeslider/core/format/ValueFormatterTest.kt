package com.vr.rangeslider.core.format

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValueFormatterTest {
    @Test
    fun `default drops trailing zeros`() {
        assertEquals("5", ValueFormatter.Default.format(5f))
        assertEquals("5.25", ValueFormatter.Default.format(5.25f))
    }

    @Test
    fun `time of day formats minutes`() {
        assertEquals("9:30 AM", ValueFormatter.timeOfDay().format(570f))
        assertEquals("12:00 PM", ValueFormatter.timeOfDay().format(720f))
        assertEquals("12:00 AM", ValueFormatter.timeOfDay().format(1440f))
        assertEquals("21:05", ValueFormatter.timeOfDay(is24Hour = true).format(1265f))
    }

    @Test
    fun `prefix and suffix compose`() {
        assertEquals("$10k", ValueFormatter.Default.withPrefix("$").withSuffix("k").format(10f))
    }
}

class RangeLabelFormatterTest {

    @org.junit.Test
    fun `minutes reads as a duration`() {
        val f = RangeLabelFormatter.minutes()
        org.junit.Assert.assertEquals("45 min", f.format(600f, 645f))
        org.junit.Assert.assertEquals("2 h", f.format(600f, 720f))
        org.junit.Assert.assertEquals("2 h 30 min", f.format(600f, 750f))
    }

    @org.junit.Test
    fun `seconds reads as a clip length`() {
        org.junit.Assert.assertEquals("0:45", RangeLabelFormatter.seconds().format(5f, 50f))
        org.junit.Assert.assertEquals("12:05", RangeLabelFormatter.seconds().format(0f, 725f))
    }

    @org.junit.Test
    fun `width uses the value formatter`() {
        val money = ValueFormatter.decimal("#,##0").withPrefix("$")
        org.junit.Assert.assertEquals("$50,000", RangeLabelFormatter.width(money).format(70000f, 120000f))
    }
}

class RangeLabelBandTest {

    @org.junit.Test
    fun `range labels sit under the marker labels`() {
        val metrics = com.vr.rangeslider.core.layout.SliderMetrics(
            thumbWidth = 20f, thumbHeight = 20f, thumbPressedScale = 1f, haloRadius = 10f, touchTargetSize = 48f,
            trackHeight = 6f, tooltipHeight = 0f, tooltipMargin = 0f, tickLabelHeight = 0f, tickLabelMargin = 0f,
            markerLabelHeight = 14f, markerLabelMargin = 4f, rangeLabelHeight = 16f, rangeLabelMargin = 6f,
        )
        org.junit.Assert.assertEquals(48f + 18f + 22f, metrics.contentHeight, 0f)
        val g = com.vr.rangeslider.core.layout.SliderGeometry.compute(metrics, 300f, metrics.contentHeight, 0f, 0f, 0f, 0f, false)
        org.junit.Assert.assertEquals(48f + 4f, g.markerLabelTop, 0f)
        org.junit.Assert.assertEquals(48f + 18f + 6f, g.rangeLabelTop, 0f)
    }
}
