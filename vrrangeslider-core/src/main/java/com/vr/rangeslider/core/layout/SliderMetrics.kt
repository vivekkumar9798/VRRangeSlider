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
    val histogramHeight: Float = 0f,
    val histogramMargin: Float = 0f,
    /** Lets the value bubble float over the histogram instead of reserving room above it. */
    val tooltipOverHistogram: Boolean = true,
    /** Height of the marker labels under the track (their widest width on a vertical slider), or 0. */
    val markerLabelHeight: Float = 0f,
    val markerLabelMargin: Float = 0f,
    /** How far a marker pin reaches past the track center on each side. */
    val markerReach: Float = 0f,
    /** Height of the label under the middle of each range (its width on a vertical slider), or 0. */
    val rangeLabelHeight: Float = 0f,
    val rangeLabelMargin: Float = 0f,
) {
    val thumbHalfExtent: Float
        get() = max(max(thumbWidth * thumbPressedScale, haloRadius * 2f), touchTargetSize) / 2f

    val thumbBand: Float
        get() = maxOf(thumbHeight * thumbPressedScale, haloRadius * 2f, trackHeight, touchTargetSize, markerReach * 2f)

    /** Room the marker labels take under everything else. */
    val markerLabelBand: Float
        get() = if (markerLabelHeight > 0f) markerLabelHeight + markerLabelMargin else 0f

    /** Room the range labels take under the marker labels. */
    val rangeLabelBand: Float
        get() = if (rangeLabelHeight > 0f) rangeLabelHeight + rangeLabelMargin else 0f

    private val tickLabelBand: Float
        get() = if (tickLabelHeight > 0f) tickLabelHeight + tickLabelMargin else 0f

    private val tooltipBand: Float
        get() = if (tooltipHeight > 0f) tooltipHeight + tooltipMargin else 0f

    /** Distance from the track center to the top of the histogram bars, or 0 without a histogram. */
    val histogramReach: Float
        get() = if (histogramHeight > 0f) thumbHeight * thumbPressedScale / 2f + histogramMargin + histogramHeight else 0f

    /** Room the histogram needs above the thumb band. */
    val histogramExtra: Float
        get() = max(0f, histogramReach - thumbBand / 2f)

    /** True when the bubble shares the space above the thumbs with the histogram. */
    val tooltipOverlapsHistogram: Boolean
        get() = tooltipOverHistogram && histogramExtra > 0f &&
            !(tickLabelPosition == TickLabelPosition.Above && tickLabelHeight > 0f)

    val contentHeight: Float
        get() = (if (tooltipOverlapsHistogram) max(tooltipBand, histogramExtra) else tooltipBand + histogramExtra) +
            thumbBand + tickLabelBand + markerLabelBand + rangeLabelBand
}
