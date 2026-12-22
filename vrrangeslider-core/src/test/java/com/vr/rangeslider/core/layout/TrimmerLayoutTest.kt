package com.vr.rangeslider.core.layout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrimmerLayoutTest {

    private val layout = TrimmerLayout(left = 0f, right = 220f, top = 0f, bottom = 50f, handleWidth = 10f)

    @Test
    fun `track leaves room for the handles`() {
        assertEquals(10f, layout.trackStart)
        assertEquals(210f, layout.trackEnd)
        assertEquals(110f, layout.xAt(0.5f))
        assertEquals(0.25f, layout.fractionAt(60f))
    }

    @Test
    fun `picks handles outside the selection and the clip inside`() {
        assertEquals(TrimTarget.Start, layout.pick(45f, 50f, 150f, null, 12f))
        assertEquals(TrimTarget.End, layout.pick(155f, 50f, 150f, null, 12f))
        assertEquals(TrimTarget.Clip, layout.pick(55f, 50f, 150f, null, 12f))
    }

    @Test
    fun `picks the playhead near it`() {
        assertEquals(TrimTarget.Playhead, layout.pick(95f, 50f, 150f, 100f, 12f))
        assertEquals(TrimTarget.Clip, layout.pick(70f, 50f, 150f, 100f, 12f))
    }

    @Test
    fun `knows a touch on the handle from a jump`() {
        assertTrue(layout.isOnHandle(TrimTarget.Start, 38f, 50f, 150f, 4f))
        assertFalse(layout.isOnHandle(TrimTarget.Start, 20f, 50f, 150f, 4f))
        assertTrue(layout.isOnHandle(TrimTarget.End, 162f, 50f, 150f, 4f))
    }
}
