package com.vr.rangeslider.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockedZonesTest {

    private val zones = listOf(40f..50f, 70f..80f)

    @Test
    fun `zones are clipped, sorted and merged`() {
        val spec = SliderSpec(0f, 100f, blockedRanges = listOf(90f..120f, 10f..20f, 15f..30f, 50f..50f))
        assertEquals(listOf(10f..30f, 90f..100f), spec.blockedZones)
    }

    @Test
    fun `edges are free and the inside is blocked`() {
        val spec = SliderSpec(0f, 100f, blockedRanges = zones)
        assertFalse(spec.isBlocked(40f))
        assertFalse(spec.isBlocked(50f))
        assertTrue(spec.isBlocked(45f))
    }

    @Test
    fun `range end stops at the next zone`() {
        val spec = SliderSpec(0f, 100f, blockedRanges = zones)
        assertEquals(listOf(10f, 40f), spec.moveThumb(listOf(10f, 20f), 1, 95f))
    }

    @Test
    fun `range start stops at the zone before it`() {
        val spec = SliderSpec(0f, 100f, blockedRanges = zones)
        assertEquals(listOf(50f, 65f), spec.moveThumb(listOf(55f, 65f), 0, 5f))
    }

    @Test
    fun `range drag stays inside its free stretch`() {
        val spec = SliderSpec(0f, 100f, blockedRanges = zones, rangeDraggable = true)
        assertEquals(listOf(60f, 70f), spec.moveRange(listOf(52f, 62f), 0, 90f))
        assertEquals(listOf(50f, 60f), spec.moveRange(listOf(52f, 62f), 0, 0f))
    }

    @Test
    fun `single thumb jumps to the nearest free edge`() {
        val spec = SliderSpec(0f, 100f, mode = SliderMode.Single, blockedRanges = zones)
        assertEquals(listOf(40f), spec.moveThumb(listOf(10f), 0, 43f))
        assertEquals(listOf(50f), spec.moveThumb(listOf(10f), 0, 48f))
    }

    @Test
    fun `stepped single thumb lands on a free step`() {
        val spec = SliderSpec(0f, 100f, stepSize = 15f, mode = SliderMode.Single, blockedRanges = listOf(40f..50f))
        assertEquals(listOf(30f), spec.moveThumb(listOf(0f), 0, 44f))
        assertEquals(listOf(60f), spec.moveThumb(listOf(0f), 0, 49f))
    }

    @Test
    fun `normalize moves ranges out of zones`() {
        val spec = SliderSpec(0f, 100f, blockedRanges = zones)
        assertEquals(listOf(30f, 40f), spec.normalize(listOf(30f, 60f)))
        assertEquals(listOf(50f, 60f), spec.normalize(listOf(45f, 60f)))
    }

    @Test
    fun `normalize moves a single value out of a zone`() {
        val spec = SliderSpec(0f, 100f, mode = SliderMode.Single, blockedRanges = zones)
        assertEquals(listOf(80f), spec.normalize(listOf(78f)))
    }

    @Test
    fun `push cannot shove a range into a zone`() {
        val spec = SliderSpec(
            0f, 100f, rangeCount = 2, minSeparation = 5f, collision = ThumbCollision.Push, blockedRanges = listOf(40f..50f),
        )
        val values = listOf(10f, 20f, 30f, 35f)
        assertEquals(listOf(10f, 30f, 35f, 40f), spec.moveThumb(values, 1, 30f))
        assertEquals(values, spec.moveThumb(values, 1, 40f))
    }

    @Test
    fun `dual thumbs skip zones on their own`() {
        val spec = SliderSpec(0f, 100f, mode = SliderMode.Dual, blockedRanges = zones)
        assertEquals(listOf(50f, 90f), spec.moveThumb(listOf(10f, 90f), 0, 47f))
    }
}
