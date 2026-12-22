package com.vr.rangeslider.compose.style

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Look of [com.vr.rangeslider.compose.VRTrimmer]. Build one with [VRSliderDefaults.trimmer]. */
@Immutable
data class VRTrimmerStyle(
    val handleColor: Color,
    val gripColor: Color,
    val stripColor: Color,
    val dimColor: Color,
    val waveformColor: Color,
    val waveformActiveColor: Color,
    val playheadColor: Color,
    val stripHeight: Dp = 56.dp,
    val handleWidth: Dp = 16.dp,
    val cornerRadius: Dp = 10.dp,
    val borderWidth: Dp = 3.dp,
    val waveformBarWidth: Dp = 3.dp,
    val waveformBarSpacing: Dp = 2.dp,
    val playheadWidth: Dp = 3.dp,
    val playheadOverhang: Dp = 6.dp,
    val touchSlop: Dp = 16.dp,
)
