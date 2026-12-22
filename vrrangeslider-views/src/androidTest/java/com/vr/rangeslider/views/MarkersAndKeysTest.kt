package com.vr.rangeslider.views

import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vr.rangeslider.core.model.SliderMarker
import com.vr.rangeslider.core.model.SliderMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MarkersAndKeysTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    private fun main(block: () -> Unit) = instrumentation.runOnMainSync(block)

    private fun slider(setup: VRRangeSlider.() -> Unit = {}): VRRangeSlider = VRRangeSlider(context).apply {
        sliderAnimation = com.vr.rangeslider.core.animation.SliderAnimation.None
        setValueRange(0f, 100f)
        setup()
        layoutAt(600)
    }

    private fun View.layoutAt(width: Int) {
        measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
        )
        layout(0, 0, measuredWidth, measuredHeight)
    }

    private fun VRRangeSlider.press(keyCode: Int, shift: Boolean = false) {
        val meta = if (shift) KeyEvent.META_SHIFT_ON else 0
        val now = SystemClock.uptimeMillis()
        onKeyDown(keyCode, KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0, meta))
    }

    private fun VRRangeSlider.drag(vararg values: Float) {
        val g = geometry!!
        fun x(v: Float) = g.xAt(spec.fractionOf(v))
        val y = g.centerY
        val down = SystemClock.uptimeMillis()
        dispatchTouchEvent(MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x(values.first()), y, 0))
        for ((i, v) in values.drop(1).withIndex()) {
            dispatchTouchEvent(MotionEvent.obtain(down, down + 16L * (i + 1), MotionEvent.ACTION_MOVE, x(v), y, 0))
        }
        dispatchTouchEvent(MotionEvent.obtain(down, down + 16L * values.size, MotionEvent.ACTION_UP, x(values.last()), y, 0))
    }

    @Test
    fun endAndHomeKeysJumpToTheTrackEnds() = main {
        val view = slider { mode = SliderMode.Single; setValues(listOf(40f)) }
        view.press(KeyEvent.KEYCODE_MOVE_END)
        assertEquals(listOf(100f), view.values)
        view.press(KeyEvent.KEYCODE_MOVE_HOME)
        assertEquals(listOf(0f), view.values)
    }

    @Test
    fun pageKeysMoveATenth() = main {
        val view = slider { mode = SliderMode.Single; stepSize = 5f; setValues(listOf(40f)) }
        view.press(KeyEvent.KEYCODE_PAGE_UP)
        assertEquals(listOf(50f), view.values)
        view.press(KeyEvent.KEYCODE_PAGE_DOWN)
        view.press(KeyEvent.KEYCODE_PAGE_DOWN)
        assertEquals(listOf(30f), view.values)
    }

    @Test
    fun shiftEndMovesTheWholeRange() = main {
        val view = slider { isRangeDraggable = true; setValues(20f, 50f) }
        view.press(KeyEvent.KEYCODE_MOVE_END, shift = true)
        assertEquals(listOf(70f, 100f), view.values)
    }

    @Test
    fun dragSnapsOntoANearbyMarker() = main {
        val view = slider {
            mode = SliderMode.Single
            setValues(listOf(10f))
            markers = listOf(SliderMarker(50f, "Average"))
            markerSnap = 0.04f
        }
        view.drag(10f, 30f, 48f)
        assertEquals(50f, view.values[0], 0.01f)
        view.drag(50f, 60f, 70f)
        assertEquals(70f, view.values[0], 0.5f)
    }

    @Test
    fun markerLabelsAddRoomUnderTheTrack() = main {
        val plain = slider()
        val pins = slider { markers = listOf(SliderMarker(30f), SliderMarker(70f)) }
        val labelled = slider { markers = listOf(SliderMarker(30f, "Low"), SliderMarker(70f, "High")) }
        assertEquals(plain.measuredHeight, pins.measuredHeight)
        assertTrue(labelled.measuredHeight > plain.measuredHeight)
        assertEquals(listOf(30f, 70f), labelled.spec.trackMarkers.map { it.value })
    }
}
