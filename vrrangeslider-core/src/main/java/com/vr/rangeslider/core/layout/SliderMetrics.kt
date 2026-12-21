package com.vr.rangeslider.core.layout

import com.vr.rangeslider.core.model.TickLabelPosition
import kotlin.math.max

data class SliderMetrics(
    val thumbWidth: Float,
    val thumbHeight: Float,
    val thumbPressedScale: Float,
    val haloRadius: Float,
    val touchTargetSize: Float,
    val trackHeight: Float,

    val tooltipHeight: Float,
    val tooltipMargin: Float,

    val tickLabelHeight: Float,
    val tickLabelMargin: Float,
    val tickLabelPosition: TickLabelPosition = TickLabelPosition.Below,
) {
    val thumbHalfExtent: Float
        get() = max(max(thumbWidth * thumbPressedScale, haloRadius * 2f), touchTargetSize) / 2f

    val thumbBand: Float
        get() = maxOf(thumbHeight * thumbPressedScale, haloRadius * 2f, trackHeight, touchTargetSize)

    private val tickLabelBand: Float
        get() = if (tickLabelHeight > 0f) tickLabelHeight + tickLabelMargin else 0f

    private val tooltipBand: Float
        get() = if (tooltipHeight > 0f) tooltipHeight + tooltipMargin else 0f

    val contentHeight: Float
        get() = tooltipBand + thumbBand + tickLabelBand
}
