package com.vr.rangeslider.compose.style

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.vr.rangeslider.core.color.GradientColors
import com.vr.rangeslider.core.color.SliderGradient

fun SliderGradient.toColors(): List<Color> = colors.map(::Color)

fun SliderGradient.toBrush(): Brush = Brush.horizontalGradient(smoothColors.map(::Color))

fun smoothGradientOf(colors: List<Color>): List<Color> =
    GradientColors.smooth(IntArray(colors.size) { colors[it].toArgb() }).map(::Color)
