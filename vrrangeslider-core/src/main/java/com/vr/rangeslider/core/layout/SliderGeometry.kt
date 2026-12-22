package com.vr.rangeslider.core.layout

import com.vr.rangeslider.core.model.SliderOrientation
import com.vr.rangeslider.core.model.TickLabelPosition
import kotlin.math.max

data class SliderGeometry(
    val trackStart: Float,
    val trackEnd: Float,
    val centerY: Float,
    val tickLabelTop: Float,
    val tooltipBottom: Float,
    val isRtl: Boolean,
    val orientation: SliderOrientation = SliderOrientation.Horizontal,
    val length: Float = 0f,
    val contentStart: Float = 0f,
    val contentEnd: Float = length,
    val histogramTop: Float = centerY,
    val histogramBottom: Float = centerY,
    /** Top of the marker labels under the track. */
    val markerLabelTop: Float = centerY,
    /** Top of the labels under the middle of each range. */
    val rangeLabelTop: Float = centerY,
) {
    val histogramHeight: Float get() = histogramBottom - histogramTop

    val trackWidth: Float get() = trackEnd - trackStart

    val isVertical: Boolean get() = orientation == SliderOrientation.Vertical

    fun xAt(fraction: Float): Float {
        val f = fraction.coerceIn(0f, 1f)
        return trackStart + (if (isRtl) 1f - f else f) * trackWidth
    }

    fun fractionAt(x: Float): Float {
        if (trackWidth <= 0f) return 0f
        val f = ((x - trackStart) / trackWidth).coerceIn(0f, 1f)
        return if (isRtl) 1f - f else f
    }

    fun alongAxis(screenX: Float, screenY: Float): Float = if (isVertical) length - screenY else screenX

    fun screenX(along: Float, across: Float): Float = if (isVertical) across else along

    fun screenY(along: Float, across: Float): Float = if (isVertical) length - along else across

    companion object {
        fun compute(
            metrics: SliderMetrics,
            width: Float,
            height: Float,
            paddingLeft: Float,
            paddingTop: Float,
            paddingRight: Float,
            paddingBottom: Float,
            isRtl: Boolean,
            orientation: SliderOrientation = SliderOrientation.Horizontal,
        ): SliderGeometry {
            val vertical = orientation == SliderOrientation.Vertical
            val along = if (vertical) height else width
            val across = if (vertical) width else height
            val alongStartPadding = if (vertical) paddingBottom else paddingLeft
            val alongEndPadding = if (vertical) paddingTop else paddingRight
            val acrossStartPadding = if (vertical) paddingLeft else paddingTop
            val acrossEndPadding = if (vertical) paddingRight else paddingBottom

            val inset = metrics.thumbHalfExtent
            val start = alongStartPadding + inset
            val end = max(start, along - alongEndPadding - inset)
            val available = across - acrossStartPadding - acrossEndPadding
            val top = acrossStartPadding + max(0f, (available - metrics.contentHeight) / 2f)
            val tooltipBand = if (metrics.tooltipHeight > 0f) metrics.tooltipHeight + metrics.tooltipMargin else 0f
            val labelsAbove = metrics.tickLabelPosition == TickLabelPosition.Above && metrics.tickLabelHeight > 0f
            val labelBand = if (metrics.tickLabelHeight > 0f) metrics.tickLabelHeight + metrics.tickLabelMargin else 0f
            val histogramExtra = metrics.histogramExtra
            val overlap = metrics.tooltipOverlapsHistogram
            val upperEdge = if (overlap) {
                top + max(0f, tooltipBand - histogramExtra)
            } else {
                top + tooltipBand + (if (labelsAbove) labelBand else 0f)
            }
            val bandTop = upperEdge + histogramExtra
            val centerY = bandTop + metrics.thumbBand / 2f
            val labelTop = if (labelsAbove) {
                upperEdge - labelBand
            } else {
                bandTop + metrics.thumbBand + metrics.tickLabelMargin
            }
            val hasHistogram = metrics.histogramHeight > 0f
            val histogramTop = if (hasHistogram) centerY - metrics.histogramReach else centerY
            val histogramBottom = if (hasHistogram) histogramTop + metrics.histogramHeight else centerY
            val belowThumbs = bandTop + metrics.thumbBand + (if (labelsAbove) 0f else labelBand)
            val markerLabelTop = belowThumbs + metrics.markerLabelMargin
            val rangeLabelTop = belowThumbs + metrics.markerLabelBand + metrics.rangeLabelMargin
            val thumbOnlyTop = centerY - metrics.thumbHeight * metrics.thumbPressedScale / 2f
            val thumbTop = if (overlap) thumbOnlyTop else minOf(thumbOnlyTop, histogramTop)
            return SliderGeometry(
                trackStart = start,
                trackEnd = end,
                centerY = centerY,
                tickLabelTop = labelTop,
                tooltipBottom = (if (labelsAbove) upperEdge - labelBand else thumbTop) - metrics.tooltipMargin,
                isRtl = isRtl && !vertical,
                orientation = orientation,
                length = along,
                contentStart = alongStartPadding,
                contentEnd = along - alongEndPadding,
                histogramTop = histogramTop,
                histogramBottom = histogramBottom,
                markerLabelTop = markerLabelTop,
                rangeLabelTop = rangeLabelTop,
            )
        }

        fun placeBubble(anchorX: Float, bubbleWidth: Float, minX: Float, maxX: Float): Float {
            val ideal = anchorX - bubbleWidth / 2f
            if (bubbleWidth >= maxX - minX) return minX
            return ideal.coerceIn(minX, maxX - bubbleWidth)
        }

        fun separate(first: Float, second: Float, size: Float, minX: Float, maxX: Float): Pair<Float, Float> {
            val low = minOf(first, second)
            val high = maxOf(first, second)
            if (high - low >= size) return first to second
            val mid = ((low + high) / 2f).coerceIn(minX + size, maxX - size)
            val a = mid - size / 2f
            val b = mid + size / 2f
            return if (first <= second) a to b else b to a
        }
    }
}
