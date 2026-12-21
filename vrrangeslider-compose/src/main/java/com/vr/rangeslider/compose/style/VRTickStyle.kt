package com.vr.rangeslider.compose.style

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vr.rangeslider.core.format.ValueFormatter
import com.vr.rangeslider.core.model.TickLabelPosition

@Immutable
data class VRTickStyle(
    val showTicks: Boolean = false,
    val size: Dp = 4.dp,
    val color: Color,
    val activeColor: Color = Color.White.copy(alpha = 0.7f),
    val showLabels: Boolean = false,
    val labels: List<String>? = null,
    val labelEvery: Int = 1,
    val labelTextStyle: TextStyle = TextStyle(color = Color(0xFF66708A), fontSize = 12.sp),
    val activeLabelColor: Color? = null,
    val labelMargin: Dp = 6.dp,
    val labelPosition: TickLabelPosition = TickLabelPosition.Below,
    val labelFormatter: ValueFormatter? = null,
)
