package com.vr.rangeslider.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.vr.rangeslider.compose.internal.SliderContent
import com.vr.rangeslider.compose.style.VRSliderDefaults
import com.vr.rangeslider.compose.style.VRSliderStyle
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderOrientation
import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.SnapMode

@Composable
fun VRCenteredSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = -50f..50f,
    anchor: Float = (valueRange.start + valueRange.endInclusive) / 2f,
    stepSize: Float = 0f,
    snapMode: SnapMode = SnapMode.Immediate,
    enabled: Boolean = true,
    orientation: SliderOrientation = SliderOrientation.Horizontal,
    style: VRSliderStyle = VRSliderDefaults.style(),
    contentDescription: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    onTrackingStart: (() -> Unit)? = null,
    onTrackingStop: (() -> Unit)? = null,
) {
    val spec = remember(valueRange, anchor, stepSize, snapMode) {
        SliderSpec(
            valueFrom = valueRange.start,
            valueTo = valueRange.endInclusive,
            stepSize = stepSize,
            mode = SliderMode.Centered,
            snapMode = snapMode,
            anchorValue = anchor,
        )
    }
    SliderContent(
        values = listOf(value),
        onValuesChange = { onValueChange(it.first()) },
        spec = spec,
        modifier = modifier,
        enabled = enabled,
        style = style,
        contentDescription = contentDescription,
        onValueChangeFinished = onValueChangeFinished,
        onTrackingStart = onTrackingStart?.let { callback -> { _: Int -> callback() } },
        onTrackingStop = onTrackingStop?.let { callback -> { _: Int -> callback() } },
        orientation = orientation,
    )
}
