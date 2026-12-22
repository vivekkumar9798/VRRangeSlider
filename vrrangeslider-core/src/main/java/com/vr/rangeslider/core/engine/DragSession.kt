package com.vr.rangeslider.core.engine

import com.vr.rangeslider.core.model.SliderScale
import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.SnapMode
import kotlin.math.abs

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

    private var atLimit = false

    private var onMarker = false

    /**
     * True right after the last [dragTo] ran into something: the track end, the other thumb, the
     * maximum separation or a blocked zone. It is true once per push, not on every move while held there.
     */
    var hitLimit: Boolean = false
        private set

    /** True right after the last [dragTo] moved a thumb onto a marker. */
    var hitMarker: Boolean = false
        private set

    fun dragTo(touchValue: Float): Boolean {
        val before = values
        val range = rangeIndex
        val limited: Boolean
        val marked: Boolean
        if (range != null) {
            val initialStart = initialValues[range * 2]
            val width = initialValues[range * 2 + 1] - initialStart
            var start = if (spec.scale == SliderScale.Linear) {
                initialStart + (touchValue - downValue)
            } else {
                spec.valueAt(spec.fractionOf(initialStart) + spec.fractionOf(touchValue) - spec.fractionOf(downValue))
            }
            val pulledStart = spec.magnet(start)
            start = if (pulledStart != start) pulledStart else spec.magnet(start + width) - width
            values = spec.moveRange(values, range, start, snap = true)
            visual = if (spec.snapMode == SnapMode.OnRelease) spec.moveRange(visual, range, start, snap = false) else values
            val wanted = if (spec.isDiscrete) spec.snap(start) else start
            limited = abs(values[range * 2] - wanted) > tolerance() && abs(values[range * 2] - start) > tolerance()
            marked = spec.markerAt(values[range * 2]) != null || spec.markerAt(values[range * 2 + 1]) != null
        } else {
            val active = thumbIndex ?: ThumbPicker.resolveByDirection(pick, touchValue - downValue).also { thumbIndex = it }
            val target = spec.magnet(touchValue)
            values = spec.moveThumb(values, active, target, snap = true)
            visual = if (spec.snapMode == SnapMode.OnRelease) {
                spec.moveThumb(visual, active, target, snap = false)
            } else {
                values
            }
            val moved = values[active]
            val wanted = spec.snap(target)
            val atEnd = abs(moved - spec.valueFrom) <= tolerance() || abs(moved - spec.valueTo) <= tolerance()
            limited = abs(moved - wanted) > tolerance() || (atEnd && moved != before[active])
            marked = spec.markerAt(moved) != null
        }
        hitLimit = limited && !atLimit
        atLimit = limited
        hitMarker = marked && !onMarker && values != before
        onMarker = marked
        return values != before
    }

    private fun tolerance(): Float = (spec.valueTo - spec.valueFrom) * 1e-4f

    fun finish(): List<Float> {
        visual = values
        return values
    }
}
