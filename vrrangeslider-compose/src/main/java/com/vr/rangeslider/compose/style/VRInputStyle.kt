package com.vr.rangeslider.compose.style

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Look of the boxes drawn by [com.vr.rangeslider.compose.VRRangeInputs]. */
@Immutable
data class VRInputStyle(
    val textStyle: TextStyle,
    val labelStyle: TextStyle,
    val containerColor: Color,
    val borderColor: Color,
    val focusedBorderColor: Color,
    val cursorColor: Color,
    val borderWidth: Dp = 1.dp,
    val focusedBorderWidth: Dp = 2.dp,
    val cornerRadius: Dp = 12.dp,
    val spacing: Dp = 12.dp,
    val separator: String = "-",
)
