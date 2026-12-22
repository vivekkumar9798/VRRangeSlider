package com.vr.rangeslider.core.engine

import com.vr.rangeslider.core.model.SliderMarker
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkersAndLimitsTest {

    private val markers = listOf(SliderMarker(30f, "Average"), SliderMarker(75f, "Recommended"))

    private fun single(spec: SliderSpec, start: Float) =
        DragSession(spec, listOf(start), ThumbPick(0, true, 0..0), start)

    private fun rangeEnd(spec: SliderSpec, values: List<Float>) =
        DragSession(spec, values, ThumbPick(1, true, 1..1), values[1])

    @Test
    fun `markers outside the track are dropped and the rest sorted`() {
        val spec = SliderSpec(0f, 100f, markers = listOf(SliderMarker(120f), SliderMarker(60f), SliderMarker(10f)))
        assertEquals(listOf(10f, 60f), spec.trackMarkers.map { it.value })
    }

    @Test
    fun `magnet pulls only within the snap distance`() {
        val spec = SliderSpec(0f, 100f, markers = markers, markerSnap = 0.03f)
        assertEquals(30f, spec.magnet(32f), 0f)
        assertEquals(30f, spec.magnet(27.5f), 0f)
        assertEquals(40f, spec.magnet(40f), 0f)
    }

    @Test
    fun `magnet is off by default`() {
        val spec = SliderSpec(0f, 100f, markers = markers)
        assertEquals(32f, spec.magnet(32f), 0f)
    }

    @Test
    fun `a marker inside a blocked zone does not pull`() {
        val spec = SliderSpec(0f, 100f, markers = markers, markerSnap = 0.05f, blockedRanges = listOf(25f..35f))
        assertEquals(37f, spec.magnet(37f), 0f)
    }

    @Test
    fun `dragging near a marker snaps onto it and reports it once`() {
        val spec = SliderSpec(0f, 100f, mode = SliderMode.Single, markers = markers, markerSnap = 0.03f)
        val session = single(spec, 10f)
        session.dragTo(20f)
        assertFalse(session.hitMarker)
        session.dragTo(28f)
        assertEquals(30f, session.values[0], 0f)
        assertTrue(session.hitMarker)
        session.dragTo(31f)
        assertEquals(30f, session.values[0], 0f)
        assertFalse(session.hitMarker)
        session.dragTo(40f)
        assertFalse(session.hitMarker)
    }

    @Test
    fun `range drag snaps its end onto a marker`() {
        val spec = SliderSpec(0f, 100f, markers = markers, markerSnap = 0.03f, rangeDraggable = true)
        val values = listOf(10f, 20f)
        val session = DragSession(spec, values, ThumbPick(null, false, 0..1, rangeIndex = 0), 15f)
        session.dragTo(68f)
        assertEquals(listOf(65f, 75f), session.values)
        assertTrue(session.hitMarker)
    }

    @Test
    fun `pushing into the other thumb reports a limit once`() {
        val spec = SliderSpec(0f, 100f)
        val session = DragSession(spec, listOf(20f, 50f), ThumbPick(0, true, 0..0), 20f)
        session.dragTo(40f)
        assertFalse(session.hitLimit)
        session.dragTo(60f)
        assertEquals(50f, session.values[0], 0f)
        assertTrue(session.hitLimit)
        session.dragTo(70f)
        assertFalse(session.hitLimit)
        session.dragTo(45f)
        assertFalse(session.hitLimit)
        session.dragTo(80f)
        assertTrue(session.hitLimit)
    }

    @Test
    fun `reaching the track end reports a limit`() {
        val spec = SliderSpec(0f, 100f, mode = SliderMode.Single)
        val session = single(spec, 80f)
        session.dragTo(95f)
        assertFalse(session.hitLimit)
        session.dragTo(100f)
        assertTrue(session.hitLimit)
    }

    @Test
    fun `maximum separation reports a limit`() {
        val spec = SliderSpec(0f, 100f, maxSeparation = 30f)
        val session = rangeEnd(spec, listOf(10f, 20f))
        session.dragTo(35f)
        assertFalse(session.hitLimit)
        session.dragTo(55f)
        assertEquals(40f, session.values[1], 0f)
        assertTrue(session.hitLimit)
    }

    @Test
    fun `blocked zone reports a limit`() {
        val spec = SliderSpec(0f, 100f, blockedRanges = listOf(40f..50f))
        val session = rangeEnd(spec, listOf(10f, 20f))
        session.dragTo(45f)
        assertEquals(40f, session.values[1], 0f)
        assertTrue(session.hitLimit)
    }

    @Test
    fun `stepped drag inside the track is not a limit`() {
        val spec = SliderSpec(0f, 100f, stepSize = 10f, mode = SliderMode.Single)
        val session = single(spec, 20f)
        session.dragTo(34f)
        assertEquals(30f, session.values[0], 0f)
        assertFalse(session.hitLimit)
    }

    @Test
    fun `range drag into the track end reports a limit`() {
        val spec = SliderSpec(0f, 100f, rangeDraggable = true)
        val session = DragSession(spec, listOf(70f, 90f), ThumbPick(null, false, 0..1, rangeIndex = 0), 80f)
        session.dragTo(85f)
        assertFalse(session.hitLimit)
        session.dragTo(95f)
        assertEquals(listOf(80f, 100f), session.values)
        assertTrue(session.hitLimit)
    }

    @Test
    fun `page step is a tenth of the track in whole steps`() {
        assertEquals(30f, SliderSpec(0f, 100f).pageFrom(20f, +1), 1e-4f)
        assertEquals(10f, SliderSpec(0f, 100f, stepSize = 5f).pageFrom(20f, -1), 0f)
        assertEquals(2f, SliderSpec(0f, 10f, stepSize = 2f).pageFrom(0f, +1), 0f)
        assertEquals(0f, SliderSpec(0f, 100f, stepSize = 5f).pageFrom(5f, -1), 0f)
    }

    @Test
    fun `page step through a value list skips a tenth of it`() {
        val list = (0..29).map { it.toFloat() }
        val spec = SliderSpec(0f, 29f, discreteValues = list)
        assertEquals(13f, spec.pageFrom(10f, +1), 0f)
        assertEquals(29f, spec.pageFrom(28f, +1), 0f)
        assertEquals(4f, SliderSpec(0f, 4f, discreteValues = listOf(0f, 1f, 2f, 3f, 4f)).pageFrom(3f, +1), 0f)
    }

    @Test
    fun `markerAt finds only exact matches`() {
        val spec = SliderSpec(0f, 100f, markers = markers)
        assertEquals("Average", spec.markerAt(30f)?.label)
        assertNull(spec.markerAt(31f))
    }
}

class SliderJumpTest {

    @Test
    fun `home and end stop at the other thumb`() {
        val spec = SliderSpec(0f, 100f)
        assertEquals(listOf(0f, 60f), spec.jump(listOf(20f, 60f), 0, SliderJump.Home))
        assertEquals(listOf(60f, 60f), spec.jump(listOf(20f, 60f), 0, SliderJump.End))
        assertEquals(listOf(20f, 100f), spec.jump(listOf(20f, 60f), 1, SliderJump.End))
    }

    @Test
    fun `page keys move a tenth of the track`() {
        val spec = SliderSpec(0f, 200f, stepSize = 5f, mode = SliderMode.Single)
        assertEquals(listOf(70f), spec.jump(listOf(50f), 0, SliderJump.PageUp))
        assertEquals(listOf(30f), spec.jump(listOf(50f), 0, SliderJump.PageDown))
    }

    @Test
    fun `shift moves the whole range`() {
        val spec = SliderSpec(0f, 100f, rangeDraggable = true)
        assertEquals(listOf(70f, 100f), spec.jump(listOf(20f, 50f), 0, SliderJump.End, wholeRange = true))
        assertEquals(listOf(0f, 30f), spec.jump(listOf(20f, 50f), 1, SliderJump.Home, wholeRange = true))
        assertEquals(listOf(30f, 60f), spec.jump(listOf(20f, 50f), 1, SliderJump.PageUp, wholeRange = true))
    }

    @Test
    fun `jumps stay out of blocked zones`() {
        val spec = SliderSpec(0f, 100f, mode = SliderMode.Single, blockedRanges = listOf(88f..100f))
        assertEquals(listOf(88f), spec.jump(listOf(80f), 0, SliderJump.PageUp))
    }
}
