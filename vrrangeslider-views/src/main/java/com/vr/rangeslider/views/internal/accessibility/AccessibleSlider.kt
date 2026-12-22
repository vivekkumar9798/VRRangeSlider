package com.vr.rangeslider.views.internal.accessibility

import android.graphics.PointF
import com.vr.rangeslider.core.model.SliderSpec

internal interface AccessibleSlider {
    val spec: SliderSpec
    val values: List<Float>
    val thumbIndices: IntRange
    val thumbTouchSize: Float
    fun isEnabled(): Boolean
    fun describe(index: Int): String
    fun stepThumb(index: Int, direction: Int): Boolean
    fun setThumbFromUser(index: Int, target: Float): Boolean
    fun stepRange(index: Int, direction: Int): Boolean = false
    fun thumbCenter(index: Int, out: PointF): Boolean
}
