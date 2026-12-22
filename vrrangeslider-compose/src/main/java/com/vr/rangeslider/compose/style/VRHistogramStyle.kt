package com.vr.rangeslider.compose.style

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Bars drawn above the track, such as how many items fall in each price band. [values] holds one height
 * per bar; bars split the track into equal widths and are scaled to the tallest one. Bars inside the
 * selection use [activeColor]. With [tooltipOverlap] the value bubble floats over the bars instead of
 * reserving room above them.
 */
@Immutable
data class VRHistogramStyle(
    val values: List<Float>,
    val height: Dp = 48.dp,
    val margin: Dp = 6.dp,
    val barSpacing: Dp = 2.dp,
    val cornerRadius: Dp = 2.dp,
    val color: Color,
    val activeColor: Color,
    val tooltipOverlap: Boolean = true,
)
