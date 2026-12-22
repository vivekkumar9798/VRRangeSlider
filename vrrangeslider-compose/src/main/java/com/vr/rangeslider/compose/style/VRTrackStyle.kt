package com.vr.rangeslider.compose.style

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vr.rangeslider.core.model.GradientSpan
import com.vr.rangeslider.core.model.RangeColorProvider
import com.vr.rangeslider.core.model.TrackImageMode

@Immutable
data class VRTrackStyle(
    val height: Dp = 6.dp,
    val activeHeight: Dp? = null,
    val cornerRadius: Dp? = null,
    val color: Color,
    val activeColor: Color,
    val activeGradient: List<Color>? = null,
    val gradientSpan: GradientSpan = GradientSpan.Track,
    val rangeColors: RangeColorProvider? = null,
    val highlightActiveRange: Boolean = true,
    val activeImage: Painter? = null,
    val activeImageMode: TrackImageMode = TrackImageMode.Stretch,
    val blockedColor: Color = Color(0x33E5484D),
    val blockedStripeColor: Color = Color(0x8CE5484D),
)
