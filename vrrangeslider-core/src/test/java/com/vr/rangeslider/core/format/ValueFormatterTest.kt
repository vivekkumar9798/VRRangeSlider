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
