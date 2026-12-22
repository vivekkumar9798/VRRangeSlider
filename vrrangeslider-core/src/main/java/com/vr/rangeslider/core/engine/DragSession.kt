package com.vr.rangeslider.core.engine

import com.vr.rangeslider.core.model.SliderScale
import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.SnapMode

class DragSession(
    private val spec: SliderSpec,
    initial: List<Float>,
    private val pick: ThumbPick,
    private val downValue: Float,
) {
    /** The range being moved as a whole, or null when a single thumb is dragged. */
    val rangeIndex: Int? = pick.rangeIndex?.takeIf { it * 2 + 1 < initial.size }

    var thumbIndex: Int? = if (rangeIndex != null) rangeIndex * 2 else pick.thumbIndex
        private set

    var values: List<Float> = initial
        private set

    var visual: List<Float> = initial
        private set

    private val initialValues = initial

    fun dragTo(touchValue: Float): Boolean {
        val before = values
        val range = rangeIndex
        if (range != null) {
            val initialStart = initialValues[range * 2]
            val start = if (spec.scale == SliderScale.Linear) {
                initialStart + (touchValue - downValue)
            } else {
                spec.valueAt(spec.fractionOf(initialStart) + spec.fractionOf(touchValue) - spec.fractionOf(downValue))
            }
            values = spec.moveRange(values, range, start, snap = true)
            visual = if (spec.snapMode == SnapMode.OnRelease) spec.moveRange(visual, range, start, snap = false) else values
            return values != before
        }
        val active = thumbIndex ?: ThumbPicker.resolveByDirection(pick, touchValue - downValue).also { thumbIndex = it }
        values = spec.moveThumb(values, active, touchValue, snap = true)
        visual = if (spec.snapMode == SnapMode.OnRelease) {
            spec.moveThumb(visual, active, touchValue, snap = false)
        } else {
            values
        }
        return values != before
    }

    fun finish(): List<Float> {
        visual = values
        return values
    }
}
