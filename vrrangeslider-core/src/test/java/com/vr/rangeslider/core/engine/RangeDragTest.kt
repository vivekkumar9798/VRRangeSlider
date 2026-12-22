package com.vr.rangeslider.core.engine

import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.SnapMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RangeDragTest {

    private val spec = SliderSpec(0f, 100f, rangeDraggable = true)

    @Test
    fun `touch inside the range picks the range`() {
        val pick = ThumbPicker.pick(spec, listOf(20f, 60f), 40f, 3f)
        assertEquals(0, pick.rangeIndex)
    }

    @Test
    fun `touch on a thumb does not pick the range`() {
        assertNull(ThumbPicker.pick(spec, listOf(20f, 60f), 21f, 3f).rangeIndex)
    }

    @Test
    fun `narrow range is grabbed between the visible thumbs`() {
        val pick = ThumbPicker.pickAt(spec, listOf(0.40f, 0.50f).map { it * 100f }, 0.45f, hitFraction = 0.08f, rangeGrabFraction = 0.03f)
        assertEquals(0, pick.rangeIndex)
        val onThumb = ThumbPicker.pickAt(spec, listOf(40f, 50f), 0.42f, hitFraction = 0.08f, rangeGrabFraction = 0.03f)
        assertNull(onThumb.rangeIndex)
    }

    @Test
    fun `range is not picked unless enabled`() {
        assertNull(ThumbPicker.pick(SliderSpec(0f, 100f), listOf(20f, 60f), 40f, 3f).rangeIndex)
    }

    @Test
    fun `dragging moves both thumbs and keeps the width`() {
        val initial = listOf(20f, 60f)
        val session = DragSession(spec, initial, ThumbPicker.pick(spec, initial, 40f, 3f), 40f)
        session.dragTo(55f)
        assertEquals(listOf(35f, 75f), session.values)
        assertEquals(0, session.thumbIndex)
    }

    @Test
    fun `range stops at the track end`() {
        val initial = listOf(20f, 60f)
        val session = DragSession(spec, initial, ThumbPicker.pick(spec, initial, 40f, 3f), 40f)
        session.dragTo(100f)
        assertEquals(listOf(60f, 100f), session.values)
    }

    @Test
    fun `range stops at its neighbour with min separation`() {
        val multi = SliderSpec(0f, 100f, rangeCount = 2, minSeparation = 5f, rangeDraggable = true)
        val next = multi.moveRange(listOf(10f, 20f, 50f, 70f), 0, 40f)
        assertEquals(listOf(35f, 45f, 50f, 70f), next)
    }

    @Test
    fun `stepped range snaps while keeping the width`() {
        val stepped = SliderSpec(0f, 100f, stepSize = 10f, rangeDraggable = true)
        assertEquals(listOf(30f, 50f), stepped.moveRange(listOf(10f, 30f), 0, 33f))
    }

    @Test
    fun `on release snapping keeps the visual smooth`() {
        val smooth = SliderSpec(0f, 100f, stepSize = 10f, snapMode = SnapMode.OnRelease, rangeDraggable = true)
        val initial = listOf(10f, 30f)
        val session = DragSession(smooth, initial, ThumbPicker.pick(smooth, initial, 20f, 3f), 20f)
        session.dragTo(24f)
        assertEquals(listOf(10f, 30f), session.values)
        assertEquals(14f, session.visual[0], 1e-4f)
    }

    @Test
    fun `step range moves both thumbs one step`() {
        val stepped = SliderSpec(0f, 100f, stepSize = 5f)
        assertEquals(listOf(15f, 35f), stepped.stepRange(listOf(10f, 30f), 0, +1))
        assertEquals(listOf(80f, 100f), stepped.stepRange(listOf(80f, 100f), 0, +1))
    }
}
