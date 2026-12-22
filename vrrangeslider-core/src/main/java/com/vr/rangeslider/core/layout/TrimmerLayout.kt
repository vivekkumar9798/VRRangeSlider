package com.vr.rangeslider.core.layout

import kotlin.math.abs

/** What a touch on a trimmer grabs. */
enum class TrimTarget { Start, End, Clip, Playhead }

/**
 * Positions for a trimmer strip. The handles sit outside the selection, so the track runs from
 * [left] + [handleWidth] to [right] - [handleWidth] and a handle at either end still fits.
 */
class TrimmerLayout(
    val left: Float,
    val right: Float,
    val top: Float,
    val bottom: Float,
    val handleWidth: Float,
) {
    val trackStart: Float get() = left + handleWidth
    val trackEnd: Float get() = maxOf(trackStart, right - handleWidth)
    val trackWidth: Float get() = trackEnd - trackStart
    val height: Float get() = bottom - top
    val centerY: Float get() = (top + bottom) / 2f

    fun xAt(fraction: Float): Float = trackStart + trackWidth * fraction.coerceIn(0f, 1f)

    fun fractionAt(x: Float): Float = if (trackWidth <= 0f) 0f else ((x - trackStart) / trackWidth).coerceIn(0f, 1f)

    /**
     * Picks what a touch at [x] grabs. Left of the selection is the start handle, right of it the end
     * handle. Inside, a touch within [slop] of the playhead grabs it, and anywhere else grabs the clip.
     */
    fun pick(x: Float, startX: Float, endX: Float, playheadX: Float?, slop: Float): TrimTarget = when {
        x <= startX -> TrimTarget.Start
        x >= endX -> TrimTarget.End
        playheadX != null && abs(x - playheadX) <= slop -> TrimTarget.Playhead
        else -> TrimTarget.Clip
    }

    /** True when [x] is on the handle drawn left of [startX] (or right of [endX]), give or take [slop]. */
    fun isOnHandle(target: TrimTarget, x: Float, startX: Float, endX: Float, slop: Float): Boolean = when (target) {
        TrimTarget.Start -> x >= startX - handleWidth - slop
        TrimTarget.End -> x <= endX + handleWidth + slop
        else -> false
    }
}
