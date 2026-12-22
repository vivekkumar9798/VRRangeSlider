package com.vr.rangeslider.compose.style

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vr.rangeslider.core.animation.SliderAnimation
import com.vr.rangeslider.core.format.ValueFormatter
import com.vr.rangeslider.core.model.CircularDirection
import com.vr.rangeslider.core.model.RangeColorProvider

@Immutable
data class VRCircularStyle(
    val startAngle: Float,
    val sweepAngle: Float,
    val direction: CircularDirection,
    val trackWidth: Dp,
    val trackColor: Color,
    val activeColor: Color,
    val activeGradient: List<Color>?,
    val rangeColors: RangeColorProvider?,
    val highlightActiveRange: Boolean,
    val thumbSize: Dp,
    val thumbColor: Color,
    val thumbStrokeColor: Color,
    val thumbStrokeWidth: Dp,
    val thumbElevation: Dp,
    val thumbPressedScale: Float,
    val haloColor: Color,
    val touchSize: Dp,
    val icon: Painter?,
    val image: Painter?,
    val images: List<Painter?>,
    val icons: List<Painter?>,
    val iconTint: Color?,
    val iconSize: Dp,
    val tintThumbsWithRangeColor: Boolean,
    val showTicks: Boolean,
    val tickColor: Color,
    val activeTickColor: Color,
    val tickSize: Dp,
    val valueFormatter: ValueFormatter,
    val rangeSeparator: String,
    val centerTextStyle: TextStyle,
    val captionTextStyle: TextStyle,
    val caption: String?,
    val hapticFeedback: Boolean,
    val animation: SliderAnimation,
    val animationDurationMillis: Int?,
    /** Pins across the ring and their labels just inside it. */
    val markers: VRMarkerStyle = VRSliderDefaults.markers(height = 20.dp, labelMargin = 6.dp),
    /** When true (the default) a drag that runs into a limit, or lands on a marker, gives a short vibration. */
    val limitHaptic: Boolean = true,
) {
    val resolvedDurationMillis: Int get() = animationDurationMillis ?: animation.durationMillis

    fun iconFor(index: Int): Painter? = icons.getOrNull(index) ?: icon

    fun imageFor(index: Int): Painter? = images.getOrNull(index) ?: image
}
