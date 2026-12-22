package com.vr.rangeslider.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vr.rangeslider.compose.style.VRSliderDefaults
import com.vr.rangeslider.core.animation.SliderAnimation
import com.vr.rangeslider.core.model.SliderMarker
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class MarkersAndKeysTest {

    @get:Rule
    val rule = createComposeRule()

    private var single by mutableStateOf(40f)
    private var range by mutableStateOf(20f..50f)

    private val style = VRSliderDefaults.style(animation = SliderAnimation.None)

    private fun showSingle(stepSize: Float = 0f, markers: List<SliderMarker> = emptyList(), snap: Float = 0f) =
        rule.setContent {
            Box(Modifier.width(320.dp)) {
                VRSlider(
                    value = single,
                    onValueChange = { single = it },
                    stepSize = stepSize,
                    markers = markers,
                    markerSnap = snap,
                    style = style,
                    modifier = Modifier.fillMaxWidth().testTag("slider"),
                )
            }
        }

    private fun focusAndPress(description: String, key: Key, shift: Boolean = false) {
        val node = rule.onNodeWithContentDescription(description)
        node.performSemanticsAction(SemanticsActions.RequestFocus)
        node.performKeyInput { if (shift) withKeyDown(Key.ShiftLeft) { pressKey(key) } else pressKey(key) }
        rule.waitForIdle()
    }

    @Test
    fun endAndHomeKeysJumpToTheTrackEnds() {
        showSingle()
        focusAndPress("Value", Key.MoveEnd)
        assertEquals(100f, single)
        focusAndPress("Value", Key.MoveHome)
        assertEquals(0f, single)
    }

    @Test
    fun pageKeysMoveATenth() {
        showSingle(stepSize = 5f)
        focusAndPress("Value", Key.PageUp)
        assertEquals(50f, single)
        focusAndPress("Value", Key.PageDown)
        focusAndPress("Value", Key.PageDown)
        assertEquals(30f, single)
    }

    @Test
    fun shiftEndMovesTheWholeRange() {
        rule.setContent {
            VRRangeSlider(value = range, onValueChange = { range = it }, rangeDraggable = true, style = style)
        }
        focusAndPress("Range start", Key.MoveEnd, shift = true)
        assertEquals(70f..100f, range)
    }

    @Test
    fun dragSnapsOntoANearbyMarker() {
        single = 10f
        showSingle(markers = listOf(SliderMarker(50f, "Average")), snap = 0.04f)
        rule.onNodeWithTag("slider").performTouchInput {
            // The track is inset by half the 48 dp touch target on each side.
            val inset = 24.dp.toPx()
            fun x(v: Float) = inset + (width - 2 * inset) * v / 100f
            down(Offset(x(10f), centerY))
            moveTo(Offset(x(30f), centerY))
            moveTo(Offset(x(48f), centerY))
            up()
        }
        rule.waitForIdle()
        assertEquals(50f, single, 0.01f)
    }
}
