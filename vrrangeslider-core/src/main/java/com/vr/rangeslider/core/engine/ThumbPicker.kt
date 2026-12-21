package com.vr.rangeslider.core.engine

import com.vr.rangeslider.core.model.SliderSpec
import kotlin.math.abs

object ThumbPicker {

    fun pick(spec: SliderSpec, values: List<Float>, touchValue: Float, hitRadius: Float): ThumbPick {
        val nearest = values.indices.minBy { abs(values[it] - touchValue) }
        val nearestValue = values[nearest]
        val isOnThumb = abs(nearestValue - touchValue) <= hitRadius
        val stack = values.indices.filter { abs(values[it] - nearestValue) < hitRadius * STACK_FACTOR }
        val first = stack.first()
        val last = stack.last()
        if (stack.size == 1) return ThumbPick(nearest, isOnThumb, nearest..nearest)
        val chosen = when {
            nearestValue <= spec.valueFrom -> last
            nearestValue >= spec.valueTo -> first
            !isOnThumb -> if (touchValue < nearestValue) first else last
            else -> null
        }
        return ThumbPick(chosen, isOnThumb, first..last)
    }

    fun resolveByDirection(pick: ThumbPick, deltaValue: Float): Int =
        pick.thumbIndex ?: if (deltaValue < 0f) pick.candidates.first else pick.candidates.last

    private const val STACK_FACTOR = 0.5f
}
