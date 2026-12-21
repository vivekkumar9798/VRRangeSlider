package com.vr.rangeslider.core.engine

import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.SnapMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DragSessionTest {

    @Test
    fun `on release snapping keeps visual smooth and values snapped`() {
        val spec = SliderSpec(0f, 100f, stepSize = 10f, snapMode = SnapMode.OnRelease)
        val initial = listOf(0f, 50f)
        val session = DragSession(spec, initial, ThumbPicker.pick(spec, initial, 50f, 3f), 50f)
        assertTrue(session.dragTo(63f))
        assertEquals(60f, session.values[1], 1e-4f)
        assertEquals(63f, session.visual[1], 1e-4f)
        assertEquals(60f, session.finish()[1], 1e-4f)
    }

    @Test
    fun `ambiguous pick resolves from movement`() {
        val spec = SliderSpec(0f, 100f)
        val initial = listOf(40f, 40f)
        val session = DragSession(spec, initial, ThumbPicker.pick(spec, initial, 40f, 3f), 40f)
        session.dragTo(30f)
        assertEquals(0, session.thumbIndex)
        assertEquals(listOf(30f, 40f), session.values)
    }
}
