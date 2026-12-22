package com.vr.rangeslider.compose.style

import androidx.compose.runtime.Immutable
import com.vr.rangeslider.core.animation.SliderAnimation
import com.vr.rangeslider.core.format.ValueFormatter

@Immutable
data class VRSliderStyle(
    val track: VRTrackStyle,
    val thumb: VRThumbStyle,
    val tooltip: VRTooltipStyle,
    val ticks: VRTickStyle,
    val valueFormatter: ValueFormatter = ValueFormatter.Default,
    val hapticFeedback: Boolean = true,
    val animation: SliderAnimation = SliderAnimation.Smooth,
    val animationDurationMillis: Int? = null,
    val histogram: VRHistogramStyle? = null,
    val markers: VRMarkerStyle = VRSliderDefaults.markers(),
    /** When true (the default) a drag that runs into a limit, or lands on a marker, gives a short vibration. */
    val limitHaptic: Boolean = true,
    /** The label under the middle of each range, or null to hide it. See [VRSliderDefaults.rangeLabel]. */
    val rangeLabel: VRRangeLabelStyle? = null,
) {
    val resolvedDurationMillis: Int get() = animationDurationMillis ?: animation.durationMillis
}
