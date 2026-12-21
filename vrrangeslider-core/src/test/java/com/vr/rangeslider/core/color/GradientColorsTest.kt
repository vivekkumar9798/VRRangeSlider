package com.vr.rangeslider.core.color

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GradientColorsTest {

    private fun red(c: Int) = (c shr 16) and 0xFF
    private fun green(c: Int) = (c shr 8) and 0xFF
    private fun blue(c: Int) = c and 0xFF
    private fun chroma(c: Int) = maxOf(red(c), green(c), blue(c)) - minOf(red(c), green(c), blue(c))

    @Test
    fun `endpoints are kept exactly`() {
        val from = 0xFF2747E8.toInt()
        val to = 0xFFFF6B5B.toInt()
        assertEquals(from, GradientColors.mix(from, to, 0f))
        assertEquals(to, GradientColors.mix(from, to, 1f))
    }

    @Test
    fun `blue to yellow midpoint stays colorful instead of grey`() {
        val mid = GradientColors.mix(0xFF0000FF.toInt(), 0xFFFFFF00.toInt(), 0.5f)
        assertTrue("chroma was ${chroma(mid)}", chroma(mid) > 40)
    }

    @Test
    fun `smooth expands stops and keeps both ends`() {
        val colors = intArrayOf(0xFF000000.toInt(), 0xFFFFFFFF.toInt(), 0xFF2747E8.toInt())
        val smooth = GradientColors.smooth(colors, 4)
        assertEquals(9, smooth.size)
        assertEquals(colors[0], smooth.first())
        assertEquals(colors[1], smooth[4])
        assertEquals(colors[2], smooth.last())
    }

    @Test
    fun `alpha is interpolated`() {
        val mid = GradientColors.mix(0x00FFFFFF, 0xFFFFFFFF.toInt(), 0.5f)
        assertEquals(128, mid ushr 24)
    }

    @Test
    fun `every preset has at least two stops`() {
        SliderGradient.entries.forEach { assertTrue(it.name, it.colors.size >= 2) }
    }
}
