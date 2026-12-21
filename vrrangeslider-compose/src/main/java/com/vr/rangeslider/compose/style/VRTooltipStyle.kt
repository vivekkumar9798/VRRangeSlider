package com.vr.rangeslider.compose.style

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vr.rangeslider.core.model.TooltipMode

@Immutable
data class VRTooltipStyle(
    val mode: TooltipMode = TooltipMode.WhileDragging,
    val backgroundColor: Color,
    val textStyle: TextStyle = TextStyle(color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium),
    val cornerRadius: Dp = 8.dp,
    val paddingHorizontal: Dp = 10.dp,
    val paddingVertical: Dp = 5.dp,
    val arrowSize: Dp = 6.dp,
    val margin: Dp = 4.dp,
    val minWidth: Dp = 32.dp,
    val merge: Boolean = true,
    val rangeSeparator: String = " - ",
)
