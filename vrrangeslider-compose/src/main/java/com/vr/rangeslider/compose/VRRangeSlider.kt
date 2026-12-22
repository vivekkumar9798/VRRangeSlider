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
import com.vr.rangeslider.core.model.ThumbCollision

@Composable
fun VRRangeSlider(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    stepSize: Float = 0f,
    discreteValues: List<Float> = emptyList(),
    minSeparation: Float = 0f,
    collision: ThumbCollision = ThumbCollision.Block,
    snapMode: SnapMode = SnapMode.Immediate,
    maxSeparation: Float = 0f,
    rangeDraggable: Boolean = false,
    scale: SliderScale = SliderScale.Linear,
    blockedRanges: List<ClosedFloatingPointRange<Float>> = emptyList(),
    markers: List<SliderMarker> = emptyList(),
    markerSnap: Float = 0f,
    enabled: Boolean = true,
    orientation: SliderOrientation = SliderOrientation.Horizontal,
    style: VRSliderStyle = VRSliderDefaults.style(),
    contentDescription: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    onTrackingStart: ((thumbIndex: Int) -> Unit)? = null,
    onTrackingStop: ((thumbIndex: Int) -> Unit)? = null,
) {
    val spec = remember(valueRange, stepSize, discreteValues, minSeparation, collision, snapMode, maxSeparation, rangeDraggable, scale, blockedRanges, markers, markerSnap) {
        SliderSpec(
            valueFrom = valueRange.start,
            valueTo = valueRange.endInclusive,
            stepSize = stepSize,
            discreteValues = discreteValues,
            mode = SliderMode.Range,
            minSeparation = minSeparation,
            collision = collision,
            snapMode = snapMode,
            maxSeparation = maxSeparation,
            scale = scale,
            blockedRanges = blockedRanges,
            markers = markers,
            markerSnap = markerSnap,
            rangeDraggable = rangeDraggable,
        )
    }
    SliderContent(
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
        orientation = orientation,
    )
}
