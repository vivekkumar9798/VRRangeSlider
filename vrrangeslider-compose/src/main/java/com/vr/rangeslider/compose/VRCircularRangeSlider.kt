package com.vr.rangeslider.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.vr.rangeslider.compose.internal.CircularContent
import com.vr.rangeslider.compose.style.VRCircularStyle
import com.vr.rangeslider.compose.style.VRSliderDefaults
import com.vr.rangeslider.core.model.SliderMarker
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.ThumbCollision

@Composable
fun VRCircularSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    stepSize: Float = 0f,
    markers: List<SliderMarker> = emptyList(),
    markerSnap: Float = 0f,
    enabled: Boolean = true,
    style: VRCircularStyle = VRSliderDefaults.circular(),
    contentDescription: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    centerContent: (@Composable (Float) -> Unit)? = null,
) {
    val spec = remember(valueRange, stepSize, markers, markerSnap) {
        SliderSpec(
            valueFrom = valueRange.start,
            valueTo = valueRange.endInclusive,
            stepSize = stepSize,
            mode = SliderMode.Single,
            markers = markers,
            markerSnap = markerSnap,
        )
    }
    CircularContent(
        values = listOf(value),
        onValuesChange = { onValueChange(it.first()) },
        spec = spec,
        modifier = modifier,
        enabled = enabled,
        style = style,
        contentDescription = contentDescription,
        onValueChangeFinished = onValueChangeFinished,
        onTrackingStart = null,
        onTrackingStop = null,
        centerContent = centerContent?.let { content -> { values: List<Float> -> content(values.first()) } },
    )
}

@Composable
fun VRCircularRangeSlider(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    stepSize: Float = 0f,
    minSeparation: Float = 0f,
    collision: ThumbCollision = ThumbCollision.Block,
    markers: List<SliderMarker> = emptyList(),
    markerSnap: Float = 0f,
    enabled: Boolean = true,
    style: VRCircularStyle = VRSliderDefaults.circular(),
    contentDescription: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    onTrackingStart: ((thumbIndex: Int) -> Unit)? = null,
    onTrackingStop: ((thumbIndex: Int) -> Unit)? = null,
    centerContent: (@Composable (ClosedFloatingPointRange<Float>) -> Unit)? = null,
) {
    val spec = remember(valueRange, stepSize, minSeparation, collision, markers, markerSnap) {
        SliderSpec(
            valueFrom = valueRange.start,
            valueTo = valueRange.endInclusive,
            stepSize = stepSize,
            mode = SliderMode.Range,
            minSeparation = minSeparation,
            collision = collision,
            markers = markers,
            markerSnap = markerSnap,
        )
    }
    CircularContent(
        values = listOf(value.start, value.endInclusive),
        onValuesChange = { onValueChange(it[0]..it[1]) },
        spec = spec,
        modifier = modifier,
        enabled = enabled,
        style = style,
        contentDescription = contentDescription,
        onValueChangeFinished = onValueChangeFinished,
        onTrackingStart = onTrackingStart,
        onTrackingStop = onTrackingStop,
        centerContent = centerContent?.let { content -> { values: List<Float> -> content(values[0]..values[1]) } },
    )
}

@Composable
fun VRCircularRangeSlider(
    values: List<Float>,
    onValuesChange: (List<Float>) -> Unit,
    spec: SliderSpec,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: VRCircularStyle = VRSliderDefaults.circular(),
    contentDescription: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    onTrackingStart: ((thumbIndex: Int) -> Unit)? = null,
    onTrackingStop: ((thumbIndex: Int) -> Unit)? = null,
    centerContent: (@Composable (List<Float>) -> Unit)? = null,
) {
    CircularContent(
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
        centerContent = centerContent,
    )
}
