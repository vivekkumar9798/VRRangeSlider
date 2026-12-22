package com.vr.rangeslider.core.layout

import com.vr.rangeslider.core.model.SliderSpec

/** Helpers for the bars drawn above the track. Bars split the track into equal widths. */
object Histogram {

    /** Track fraction where bar [index] of [count] starts. */
    fun barStart(index: Int, count: Int): Float = index.toFloat() / count

    /** Track fraction where bar [index] of [count] ends. */
    fun barEnd(index: Int, count: Int): Float = (index + 1).toFloat() / count

    /** Bar height from 0 to 1, relative to the tallest bar. */
    fun level(data: List<Float>, index: Int, max: Float): Float =
        if (max <= 0f) 0f else (data[index].coerceAtLeast(0f) / max).coerceIn(0f, 1f)

    /** True when the middle of bar [index] lies inside the selection. */
    fun isSelected(spec: SliderSpec, values: List<Float>, index: Int, count: Int): Boolean =
        spec.isInSelection(spec.valueAt((index + 0.5f) / count), values)
}
