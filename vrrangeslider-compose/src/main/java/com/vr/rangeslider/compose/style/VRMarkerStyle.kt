package com.vr.rangeslider.compose.style

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp

/** Look of the marker pins on the track and of their labels under it. */
@Immutable
data class VRMarkerStyle(
    val color: Color,
    val width: Dp,
    /** Full length of a pin across the track. */
    val height: Dp,
    val labelTextStyle: TextStyle,
    val labelMargin: Dp,
)
