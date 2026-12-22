package com.vr.rangeslider.core.model

/**
 * A pin on the track at [value], such as "Average" or "Recommended". [label] is drawn under the track
 * and [color] (ARGB) overrides the slider's marker color for this pin.
 */
data class SliderMarker(
    val value: Float,
    val label: String? = null,
    val color: Int? = null,
)
