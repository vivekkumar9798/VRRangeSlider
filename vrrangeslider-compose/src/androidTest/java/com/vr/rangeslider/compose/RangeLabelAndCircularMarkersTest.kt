package com.vr.rangeslider.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vr.rangeslider.compose.style.VRSliderDefaults
import com.vr.rangeslider.core.animation.SliderAnimation
import com.vr.rangeslider.core.format.RangeLabelFormatter
import com.vr.rangeslider.core.model.SliderMarker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.cos
import kotlin.math.sin

@RunWith(AndroidJUnit4::class)
class RangeLabelAndCircularMarkersTest {

    @get:Rule
    val rule = createComposeRule()

    private var dial by mutableStateOf(10f)

    @Test
    fun rangeLabelAddsRoom() {
        rule.setContent {
            Column(Modifier.width(320.dp)) {
                VRRangeSlider(value = 20f..50f, onValueChange = {}, modifier = Modifier.fillMaxWidth().testTag("plain"))
                VRRangeSlider(
                    value = 20f..50f,
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth().testTag("labelled"),
                    style = VRSliderDefaults.style(rangeLabel = VRSliderDefaults.rangeLabel(RangeLabelFormatter.minutes())),
                )
            }
        }
        val plain = rule.onNodeWithTag("plain").getBoundsInRoot()
        val labelled = rule.onNodeWithTag("labelled").getBoundsInRoot()
        assertTrue(labelled.bottom - labelled.top > plain.bottom - plain.top)
    }

    @Test
    fun circularDragSnapsOntoAMarker() {
        rule.setContent {
            Box(Modifier.size(300.dp)) {
                VRCircularSlider(
                    value = dial,
                    onValueChange = { dial = it },
                    markers = listOf(SliderMarker(50f, "Half")),
                    markerSnap = 0.04f,
                    style = VRSliderDefaults.circular(animation = SliderAnimation.None),
                    modifier = Modifier.size(300.dp).testTag("dial"),
                )
            }
        }
        rule.onNodeWithTag("dial").performTouchInput {
            // Same ring as the library: inset by half the 48 dp touch target, 135 degree start, 270 degree sweep.
            val r = width / 2f - 24.dp.toPx()
            fun at(v: Float): Offset {
                val a = Math.toRadians((135f + 270f * v / 100f).toDouble())
                return Offset(width / 2f + r * cos(a).toFloat(), height / 2f + r * sin(a).toFloat())
            }
            down(at(10f))
            listOf(20f, 30f, 40f, 48f).forEach { moveTo(at(it)) }
            up()
        }
        rule.waitForIdle()
        assertEquals(50f, dial, 0.01f)
    }
}
