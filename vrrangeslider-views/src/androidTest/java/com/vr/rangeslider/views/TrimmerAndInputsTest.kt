package com.vr.rangeslider.views

import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vr.rangeslider.views.input.bindRangeInputs
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TrimmerAndInputsTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    private fun main(block: () -> Unit) = instrumentation.runOnMainSync(block)

    /** 0..48 over a 480 px track that starts at x = 20, so 10 px is one second. */
    private fun trimmer(): VRTrimmerView = VRTrimmerView(context).apply {
        setPadding(0, 0, 0, 0)
        handleWidth = 20f
        touchSlop = 10f
        setValueRange(0f, 48f)
        setRange(6f, 30f)
        playhead = 12f
        measure(
            View.MeasureSpec.makeMeasureSpec(520, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.EXACTLY),
        )
        layout(0, 0, 520, 200)
    }

    private fun View.gesture(vararg xs: Float) {
        val down = SystemClock.uptimeMillis()
        dispatchTouchEvent(MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, xs.first(), 100f, 0))
        for ((i, x) in xs.drop(1).withIndex()) {
            dispatchTouchEvent(MotionEvent.obtain(down, down + 16L * (i + 1), MotionEvent.ACTION_MOVE, x, 100f, 0))
        }
        dispatchTouchEvent(MotionEvent.obtain(down, down + 16L * xs.size, MotionEvent.ACTION_UP, xs.last(), 100f, 0))
    }

    @Test
    fun dragEndHandleMovesOnlyTheEnd() = main {
        val view = trimmer()
        view.gesture(330f, 400f, 470f)
        assertEquals(listOf(6f, 44f), view.values)
    }

    @Test
    fun dragStartHandleMovesOnlyTheStart() = main {
        val view = trimmer()
        view.gesture(70f, 60f, 40f)
        assertEquals(listOf(3f, 30f), view.values)
        assertEquals(12f, view.playhead)
    }

    @Test
    fun dragInsideMovesTheWholeClip() = main {
        val view = trimmer()
        view.gesture(250f, 270f, 200f)
        assertEquals(listOf(1f, 25f), view.values)
    }

    @Test
    fun tapInsideSeeks() = main {
        val view = trimmer()
        view.gesture(250f)
        assertEquals(listOf(6f, 30f), view.values)
        assertEquals(23f, view.playhead!!, 0.01f)
    }

    @Test
    fun dragPlayheadSeeksInsideTheClip() = main {
        val view = trimmer()
        view.gesture(140f, 200f, 600f)
        assertEquals(listOf(6f, 30f), view.values)
        assertEquals(30f, view.playhead!!, 0.01f)
    }

    @Test
    fun tapLeftOfTheSelectionMovesTheStartThere() = main {
        val view = trimmer()
        view.gesture(30f)
        assertEquals(listOf(1f, 30f), view.values)
    }

    @Test
    fun verticalMoveOnAHandleDoesNotTrim() = main {
        val view = trimmer()
        val down = SystemClock.uptimeMillis()
        view.dispatchTouchEvent(MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, 330f, 100f, 0))
        view.dispatchTouchEvent(MotionEvent.obtain(down, down + 16, MotionEvent.ACTION_MOVE, 335f, 160f, 0))
        view.dispatchTouchEvent(MotionEvent.obtain(down, down + 32, MotionEvent.ACTION_CANCEL, 335f, 160f, 0))
        assertEquals(listOf(6f, 30f), view.values)
    }

    @Test
    fun typedValuesMoveTheSliderAndFollowItsRules() = main {
        val slider = VRRangeSlider(context).apply {
            setValueRange(0f, 1000f)
            stepSize = 10f
            setValues(100f, 500f)
        }
        val start = EditText(context)
        val end = EditText(context)
        slider.bindRangeInputs(start, end)
        assertEquals("100", start.text.toString())

        start.setText("$254")
        start.onEditorAction(EditorInfo.IME_ACTION_NEXT)
        assertEquals(listOf(250f, 500f), slider.values)
        assertEquals("250", start.text.toString())

        end.setText("90")
        end.onEditorAction(EditorInfo.IME_ACTION_DONE)
        assertEquals(listOf(250f, 250f), slider.values)
        assertEquals("250", end.text.toString())

        slider.setValues(300f, 700f)
        assertEquals("700", end.text.toString())
    }
}
