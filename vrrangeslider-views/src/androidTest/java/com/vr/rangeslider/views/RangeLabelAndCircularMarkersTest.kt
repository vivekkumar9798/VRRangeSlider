package com.vr.rangeslider.views

import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vr.rangeslider.core.animation.SliderAnimation
import com.vr.rangeslider.core.format.RangeLabelFormatter
import com.vr.rangeslider.core.model.SliderMarker
import com.vr.rangeslider.core.model.SliderMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RangeLabelAndCircularMarkersTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    private fun main(block: () -> Unit) = instrumentation.runOnMainSync(block)

    private fun View.layoutAt(width: Int, height: Int = 0) {
        measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            if (height > 0) View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
            else View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
        )
        layout(0, 0, measuredWidth, measuredHeight)
    }

    @Test
    fun rangeLabelAddsRoomOnlyOnRanges() = main {
        fun slider(setup: VRRangeSlider.() -> Unit) = VRRangeSlider(context).apply { setup(); layoutAt(600) }
        val plain = slider {}
        val labelled = slider { rangeLabelFormatter = RangeLabelFormatter.minutes() }
        val single = slider { mode = SliderMode.Single; rangeLabelFormatter = RangeLabelFormatter.minutes() }
        assertTrue(labelled.measuredHeight > plain.measuredHeight)
        assertEquals(plain.measuredHeight, single.measuredHeight)
    }

    @Test
    fun circularDragSnapsOntoAMarker() = main {
        val dial = VRCircularRangeSlider(context).apply {
            sliderAnimation = SliderAnimation.None
            mode = SliderMode.Single
            valueFrom = 0f
            valueTo = 100f
            setValues(listOf(10f))
            markers = listOf(SliderMarker(50f, "Half"))
            markerSnap = 0.04f
            layoutAt(600, 600)
        }
        val g = dial.geometry!!
        fun at(v: Float) = g.xAt(v / 100f) to g.yAt(v / 100f)
        val down = SystemClock.uptimeMillis()
        val path = listOf(10f, 20f, 30f, 40f, 48f)
        val (x0, y0) = at(path.first())
        dial.dispatchTouchEvent(MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x0, y0, 0))
        path.drop(1).forEachIndexed { i, v ->
            val (x, y) = at(v)
            dial.dispatchTouchEvent(MotionEvent.obtain(down, down + 16L * (i + 1), MotionEvent.ACTION_MOVE, x, y, 0))
        }
        val (x1, y1) = at(path.last())
        dial.dispatchTouchEvent(MotionEvent.obtain(down, down + 200, MotionEvent.ACTION_UP, x1, y1, 0))
        assertEquals(50f, dial.values[0], 0.01f)
    }
}
