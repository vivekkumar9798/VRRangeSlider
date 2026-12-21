package com.vr.rangeslider.core.engine

import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.SnapMode

class DragSession(
    private val spec: SliderSpec,
    initial: List<Float>,
    private val pick: ThumbPick,
    private val downValue: Float,
) {
    var thumbIndex: Int? = pick.thumbIndex
        private set

    var values: List<Float> = initial
        private set

    var visual: List<Float> = initial
        private set

    fun dragTo(touchValue: Float): Boolean {
        val active = thumbIndex ?: ThumbPicker.resolveByDirection(pick, touchValue - downValue).also { thumbIndex = it }
        val before = values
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
