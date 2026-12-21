package com.vr.rangeslider.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.vr.rangeslider.compose.internal.SliderContent
import com.vr.rangeslider.compose.style.VRSliderDefaults
import com.vr.rangeslider.compose.style.VRSliderStyle
import com.vr.rangeslider.core.model.RangeColorProvider
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderOrientation
import com.vr.rangeslider.core.model.SliderSpec

@Composable
fun VRDualSlider(
    first: Float,
    second: Float,
    onValueChange: (first: Float, second: Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    stepSize: Float = 0f,
    discreteValues: List<Float> = emptyList(),
    firstColor: Color = Color.Unspecified,
    secondColor: Color = Color.Unspecified,
    enabled: Boolean = true,
    orientation: SliderOrientation = SliderOrientation.Horizontal,
    style: VRSliderStyle = VRSliderDefaults.style(),
    contentDescription: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    onTrackingStart: ((thumbIndex: Int) -> Unit)? = null,
    onTrackingStop: ((thumbIndex: Int) -> Unit)? = null,
) {
    val spec = remember(valueRange, stepSize, discreteValues) {
        SliderSpec(
            valueFrom = valueRange.start,
            valueTo = valueRange.endInclusive,
            stepSize = stepSize,
            discreteValues = discreteValues,
            mode = SliderMode.Dual,
        )
    }
    val tinted = remember(style, firstColor, secondColor) {
        if (firstColor == Color.Unspecified || secondColor == Color.Unspecified) {
            style
        } else {
            style.copy(track = style.track.copy(rangeColors = RangeColorProvider.cycle(firstColor.toArgb(), secondColor.toArgb())))
        }
    }
    SliderContent(
        values = listOf(first, second),
        onValuesChange = { onValueChange(it[0], it[1]) },
        spec = spec,
        modifier = modifier,
        enabled = enabled,
        style = tinted,
        contentDescription = contentDescription,
        onValueChangeFinished = onValueChangeFinished,
        onTrackingStart = onTrackingStart,
        onTrackingStop = onTrackingStop,
        orientation = orientation,
    )
}
