package com.vr.rangeslider.compose.style

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.vr.rangeslider.core.format.RangeLabelFormatter

/**
 * The label under the middle of each range, such as its length. A text color of
 * [androidx.compose.ui.graphics.Color.Unspecified] takes the range's own color.
 */
@Immutable
data class VRRangeLabelStyle(
    val formatter: RangeLabelFormatter,
    val textStyle: TextStyle,
    val margin: Dp,
)
