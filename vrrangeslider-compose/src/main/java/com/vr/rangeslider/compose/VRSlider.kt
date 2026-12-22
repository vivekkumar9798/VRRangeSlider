package com.vr.rangeslider.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.vr.rangeslider.compose.internal.SliderContent
import com.vr.rangeslider.compose.style.VRSliderDefaults
import com.vr.rangeslider.compose.style.VRSliderStyle
import com.vr.rangeslider.core.model.SliderMarker
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderOrientation
import com.vr.rangeslider.core.model.SliderScale
import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.SnapMode

@Composable
fun VRSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    stepSize: Float = 0f,
    discreteValues: List<Float> = emptyList(),
    snapMode: SnapMode = SnapMode.Immediate,
    scale: SliderScale = SliderScale.Linear,
    blockedRanges: List<ClosedFloatingPointRange<Float>> = emptyList(),
    markers: List<SliderMarker> = emptyList(),
    markerSnap: Float = 0f,
    enabled: Boolean = true,
    orientation: SliderOrientation = SliderOrientation.Horizontal,
    style: VRSliderStyle = VRSliderDefaults.style(),
    contentDescription: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    onTrackingStart: (() -> Unit)? = null,
    onTrackingStop: (() -> Unit)? = null,
) {
    val spec = remember(valueRange, stepSize, discreteValues, snapMode, scale, blockedRanges, markers, markerSnap) {
        SliderSpec(
            valueFrom = valueRange.start,
            valueTo = valueRange.endInclusive,
            stepSize = stepSize,
            discreteValues = discreteValues,
            mode = SliderMode.Single,
            snapMode = snapMode,
            scale = scale,
            blockedRanges = blockedRanges,
            markers = markers,
            markerSnap = markerSnap,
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

@Composable
fun VRSlider(
    values: List<Float>,
    onValuesChange: (List<Float>) -> Unit,
    spec: SliderSpec,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    orientation: SliderOrientation = SliderOrientation.Horizontal,
    style: VRSliderStyle = VRSliderDefaults.style(),
    contentDescription: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    onTrackingStart: ((thumbIndex: Int) -> Unit)? = null,
    onTrackingStop: ((thumbIndex: Int) -> Unit)? = null,
) {
    SliderContent(
        values = values,
        onValuesChange = onValuesChange,
        spec = spec,
        modifier = modifier,
        enabled = enabled,
        style = style,
        contentDescription = contentDescription,
        onValueChangeFinished = onValueChangeFinished,
        onTrackingStart = onTrackingStart,
        onTrackingStop = onTrackingStop,
        orientation = orientation,
    )
}
