package com.vr.rangeslider.core.format

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValueParserTest {

    private val us = ValueParser.number(Locale.US)

    @Test
    fun `reads plain and decorated numbers`() {
        assertEquals(1200f, us.parse("1200"))
        assertEquals(1200f, us.parse("$1,200"))
        assertEquals(12.5f, us.parse("12.5 kg"))
        assertEquals(-4f, us.parse("-4"))
    }

    @Test
    fun `uses the locale decimal separator`() {
        assertEquals(12.5f, ValueParser.number(Locale.GERMANY).parse("12,5"))
        assertEquals(1200f, ValueParser.number(Locale.GERMANY).parse("1.200"))
    }

    @Test
    fun `returns null without a number`() {
        assertNull(us.parse(""))
        assertNull(us.parse("abc"))
        assertNull(us.parse("-"))
    }
}
