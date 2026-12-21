package com.vr.rangeslider.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class RangeColorProviderTest {

    @Test
    fun `cycle repeats colors per range`() {
        val provider = RangeColorProvider.cycle(1, 2)
        assertEquals(1, provider.colorFor(2, 0f, 1f))
        assertEquals(2, provider.colorFor(1, 0f, 1f))
    }

    @Test
    fun `byPosition samples the perceptual range midpoint`() {
        val black = 0xFF000000.toInt()
        val white = 0xFFFFFFFF.toInt()
        val provider = RangeColorProvider.byPosition(black, white)
        assertEquals(black, provider.colorFor(0, 0f, 0f))
        assertEquals(white, provider.colorFor(0, 1f, 1f))
        assertEquals(0xFF636363.toInt(), provider.colorFor(0, 0.25f, 0.75f))
    }
}
