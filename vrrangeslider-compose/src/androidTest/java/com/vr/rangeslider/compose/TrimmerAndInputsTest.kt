package com.vr.rangeslider.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TrimmerAndInputsTest {

    @get:Rule
    val rule = createComposeRule()

    private var clip by mutableStateOf(6f..30f)
    private var head by mutableStateOf(12f)

    private fun showTrimmer() = rule.setContent {
        Box(Modifier.width(320.dp)) {
            VRTrimmer(
                value = clip,
                onValueChange = { clip = it },
                valueRange = 0f..48f,
                playhead = head,
                onPlayheadChange = { head = it },
                modifier = Modifier.fillMaxWidth().testTag("trimmer"),
            )
        }
    }

    /** Screen x of [value]: the track runs between the two 16 dp handles. */
    private fun androidx.compose.ui.test.TouchInjectionScope.x(value: Float): Float {
        val handle = 16.dp.toPx()
        return handle + (width - 2 * handle) * value / 48f
    }

    @Test
    fun dragEndHandleMovesOnlyTheEnd() {
        showTrimmer()
        rule.onNodeWithTag("trimmer").performTouchInput {
            val handle = 16.dp.toPx()
            down(Offset(x(30f) + handle / 2f, centerY))
            moveTo(Offset(x(35f) + handle / 2f, centerY))
            moveTo(Offset(x(40f) + handle / 2f, centerY))
            up()
        }
        rule.runOnIdle {
            assertEquals(6f, clip.start)
            assertEquals(40f, clip.endInclusive, 0.2f)
        }
    }

    @Test
    fun dragInsideMovesTheWholeClip() {
        showTrimmer()
        rule.onNodeWithTag("trimmer").performTouchInput {
            down(Offset(x(24f), centerY))
            moveTo(Offset(x(28f), centerY))
            moveTo(Offset(x(34f), centerY))
            up()
        }
        rule.runOnIdle {
            assertEquals(16f, clip.start, 0.2f)
            assertEquals(40f, clip.endInclusive, 0.2f)
        }
    }

    @Test
    fun tapInsideSeeks() {
        showTrimmer()
        rule.onNodeWithTag("trimmer").performTouchInput { click(Offset(x(24f), centerY)) }
        rule.runOnIdle {
            assertEquals(6f..30f, clip)
            assertEquals(24f, head, 0.2f)
        }
    }

    @Test
    fun typedValuesFollowTheSliderRules() {
        var range by mutableStateOf(100f..500f)
        rule.setContent {
            VRRangeInputs(value = range, onValueChange = { range = it }, valueRange = 0f..1000f, stepSize = 10f)
        }
        rule.onNodeWithContentDescription("Min").performTextReplacement("$254")
        rule.onNodeWithContentDescription("Min").performImeAction()
        rule.runOnIdle { assertEquals(250f..500f, range) }
        rule.onNodeWithContentDescription("Max").performTextReplacement("90")
        rule.onNodeWithContentDescription("Max").performImeAction()
        rule.runOnIdle { assertEquals(250f..250f, range) }
    }
}
