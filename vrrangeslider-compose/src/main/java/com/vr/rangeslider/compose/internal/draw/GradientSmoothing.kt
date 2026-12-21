package com.vr.rangeslider.compose.internal.draw

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.vr.rangeslider.core.color.GradientColors

internal fun smoothGradient(colors: List<Color>): List<Color> {
    if (colors.size < 2) return colors
    val smooth = GradientColors.smooth(IntArray(colors.size) { colors[it].toArgb() })
    return smooth.map(::Color)
}
