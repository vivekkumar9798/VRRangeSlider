package com.vr.rangeslider.core.engine

import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderSpec
import kotlin.math.abs

object ThumbPicker {

    /** Picks a thumb. [touchValue] and [hitRadius] are in value units, as on a linear scale. */
    fun pick(spec: SliderSpec, values: List<Float>, touchValue: Float, hitRadius: Float): ThumbPick =
        pickAt(spec, values, spec.fractionOf(touchValue), hitRadius / spec.span)

    /**
     * Picks a thumb from a position on the track. [touchFraction] and [hitFraction] are fractions of the
     * track length, so the hit area stays the same size on any [com.vr.rangeslider.core.model.SliderScale].
     *
     * When [SliderSpec.rangeDraggable] is on, a touch between two thumbs that is more than [rangeGrabFraction]
     * from both picks the whole range, even inside a thumb's touch area. Pass half the visible thumb width so
     * narrow ranges can still be grabbed.
     */
    fun pickAt(
        spec: SliderSpec,
        values: List<Float>,
        touchFraction: Float,
        hitFraction: Float,
        rangeGrabFraction: Float = hitFraction,
    ): ThumbPick {
        val fractions = values.map(spec::fractionOf)
        val nearest = fractions.indices.minBy { abs(fractions[it] - touchFraction) }
        val range = draggableRangeAt(spec, fractions, touchFraction, rangeGrabFraction)
        if (range != null) return ThumbPick(nearest, false, nearest..nearest, range)
        val nearestFraction = fractions[nearest]
        val isOnThumb = abs(nearestFraction - touchFraction) <= hitFraction
        val stack = fractions.indices.filter { abs(fractions[it] - nearestFraction) < hitFraction * STACK_FACTOR }
        val first = stack.first()
        val last = stack.last()
        if (stack.size == 1) return ThumbPick(nearest, isOnThumb, nearest..nearest)
        val chosen = when {
            nearestFraction <= 0f -> last
            nearestFraction >= 1f -> first
            !isOnThumb -> if (touchFraction < nearestFraction) first else last
            else -> null
        }
        return ThumbPick(chosen, isOnThumb, first..last)
    }

    fun resolveByDirection(pick: ThumbPick, deltaValue: Float): Int =
        pick.thumbIndex ?: if (deltaValue < 0f) pick.candidates.first else pick.candidates.last

    private fun draggableRangeAt(spec: SliderSpec, fractions: List<Float>, touchFraction: Float, grab: Float): Int? {
        if (!spec.rangeDraggable || spec.mode != SliderMode.Range) return null
        for (range in 0 until fractions.size / 2) {
            if (touchFraction > fractions[range * 2] + grab && touchFraction < fractions[range * 2 + 1] - grab) return range
        }
        return null
    }

    private const val STACK_FACTOR = 0.5f
}
