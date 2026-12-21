package com.vr.rangeslider.core.model

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToLong

data class SliderSpec(
    val valueFrom: Float = 0f,
    val valueTo: Float = 100f,
    val stepSize: Float = 0f,
    val discreteValues: List<Float> = emptyList(),
    val mode: SliderMode = SliderMode.Range,
    val rangeCount: Int = 1,
    val minSeparation: Float = 0f,
    val collision: ThumbCollision = ThumbCollision.Block,
    val snapMode: SnapMode = SnapMode.Immediate,
    val anchorValue: Float? = null,
) {

    init {
        require(valueFrom.isFinite() && valueTo.isFinite()) { "valueFrom and valueTo must be finite" }
        require(valueTo > valueFrom) { "valueTo ($valueTo) must be greater than valueFrom ($valueFrom)" }
        require(stepSize >= 0f) { "stepSize must not be negative, was $stepSize" }
        require(rangeCount >= 1) { "rangeCount must be at least 1, was $rangeCount" }
        require(minSeparation >= 0f) { "minSeparation must not be negative, was $minSeparation" }
        require(minSeparation * (thumbCount - 1) <= valueTo - valueFrom) {
            "minSeparation leaves no room for $thumbCount thumbs"
        }
    }

    private val sortedDiscrete: List<Float> =
        discreteValues.filter { it in valueFrom..valueTo }.distinct().sorted()

    val span: Float get() = valueTo - valueFrom

    val thumbCount: Int
        get() = when (mode) {
            SliderMode.Range -> rangeCount * 2
            SliderMode.Dual -> 2
            else -> 1
        }

    val isIndependent: Boolean get() = mode == SliderMode.Dual

    val isSingleThumb: Boolean get() = thumbCount == 1

    val anchor: Float get() = (anchorValue ?: (valueFrom + valueTo) / 2f).coerceIn(valueFrom, valueTo)

    val isDiscrete: Boolean get() = sortedDiscrete.isNotEmpty() || stepSize > 0f

    fun fractionOf(value: Float): Float = ((value - valueFrom) / span).coerceIn(0f, 1f)

    fun valueAt(fraction: Float): Float = valueFrom + fraction.coerceIn(0f, 1f) * span

    fun snap(value: Float): Float {
        val clamped = value.coerceIn(valueFrom, valueTo)
        if (sortedDiscrete.isNotEmpty()) return sortedDiscrete.minBy { abs(it - clamped) }
        if (stepSize <= 0f) return clamped
        val index = ((clamped - valueFrom) / stepSize).roundToLong()
        val stepped = (valueFrom + index * stepSize).let { if (it > valueTo) valueTo else it }
        return if (abs(valueTo - clamped) < abs(stepped - clamped)) valueTo else stepped
    }

    fun defaultValues(): List<Float> {
        val count = thumbCount
        if (count == 1) return listOf(if (mode == SliderMode.Centered) snap(anchor) else valueFrom)
        return List(count) { snap(valueFrom + span * it / (count - 1)) }
    }

    fun normalize(values: List<Float>): List<Float> {
        val count = thumbCount
        val base = if (values.size >= count) values.take(count) else values + defaultValues().drop(values.size)
        if (isIndependent) return base.map(::snap)
        val result = base.map(::snap).sorted().toMutableList()
        val gap = minSeparation
        for (i in 1 until count) {
            if (result[i] - result[i - 1] < gap) result[i] = snapUp(result[i - 1] + gap)
        }
        for (i in count - 2 downTo 0) {
            if (result[i + 1] - result[i] < gap) result[i] = snapDown(result[i + 1] - gap)
        }
        return result
    }

    fun moveThumb(values: List<Float>, index: Int, target: Float, snap: Boolean = true): List<Float> {
        val count = values.size
        val gap = minSeparation
        val next = values.toMutableList()
        val fitted = if (snap) snap(target) else target.coerceIn(valueFrom, valueTo)
        if (isIndependent) return next.also { it[index] = fitted }
        if (collision == ThumbCollision.Block || count == 1) {
            val low = if (index > 0) values[index - 1] + gap else valueFrom
            val high = if (index < count - 1) values[index + 1] - gap else valueTo
            var moved = fitted
            if (moved < low) moved = if (snap) snapUp(low) else low
            if (moved > high) moved = if (snap) snapDown(high) else high
            next[index] = if (moved < low - EPSILON || moved > high + EPSILON) values[index] else moved
            return next
        }
        val low = valueFrom + index * gap
        val high = valueTo - (count - 1 - index) * gap
        var moved = fitted
        if (moved < low) moved = if (snap) snapUp(low) else low
        if (moved > high) moved = if (snap) snapDown(high) else high
        next[index] = moved
        for (j in index + 1 until count) {
            if (next[j] - next[j - 1] < gap) next[j] = if (snap) snapUp(next[j - 1] + gap) else next[j - 1] + gap
        }
        for (j in index - 1 downTo 0) {
            if (next[j + 1] - next[j] < gap) next[j] = if (snap) snapDown(next[j + 1] - gap) else next[j + 1] - gap
        }
        return next
    }

    fun stepFrom(value: Float, direction: Int, continuousIncrementFraction: Float = 0.01f): Float {
        val sign = if (direction >= 0) 1 else -1
        if (sortedDiscrete.isNotEmpty()) {
            val next = if (sign > 0) {
                sortedDiscrete.firstOrNull { it > value + EPSILON }
            } else {
                sortedDiscrete.lastOrNull { it < value - EPSILON }
            }
            return next ?: value
        }
        val increment = if (stepSize > 0f) stepSize else span * continuousIncrementFraction
        return snap(value + sign * increment)
    }

    fun tickValues(maxTicks: Int = DEFAULT_MAX_TICKS): List<Float> {
        if (sortedDiscrete.isNotEmpty()) return sortedDiscrete
        if (stepSize <= 0f) return emptyList()
        val count = floor(span / stepSize + EPSILON).toLong() + 1
        if (count > maxTicks) return emptyList()
        val ticks = (0 until count).map { valueFrom + it * stepSize }
        return if (abs(ticks.last() - valueTo) > EPSILON * span) ticks + valueTo else ticks
    }

    fun activeSegments(values: List<Float>): List<ClosedFloatingPointRange<Float>> = when (mode) {
        SliderMode.Single -> listOf(valueFrom..values.first())
        SliderMode.Centered -> listOf(minOf(anchor, values.first())..maxOf(anchor, values.first()))
        SliderMode.Range -> values.chunked(2).filter { it.size == 2 }.map { it[0]..it[1] }
        SliderMode.Dual -> emptyList()
    }

    fun rangeIndexOf(thumbIndex: Int): Int = when (mode) {
        SliderMode.Range -> thumbIndex / 2
        SliderMode.Dual -> thumbIndex
        else -> 0
    }

    fun accentSpan(thumbIndex: Int, values: List<Float>): ClosedFloatingPointRange<Float>? =
        if (isIndependent) {
            values.getOrNull(thumbIndex)?.let { it..it }
        } else {
            activeSegments(values).getOrNull(rangeIndexOf(thumbIndex))
        }

    fun isInSelection(value: Float, values: List<Float>): Boolean =
        activeSegments(values).any { value >= it.start - EPSILON && value <= it.endInclusive + EPSILON }

    private fun snapUp(value: Float): Float {
        val snapped = snap(value)
        if (snapped >= value - EPSILON || !isDiscrete) return snapped.coerceAtMost(valueTo)
        return stepFrom(snapped, +1).coerceAtMost(valueTo)
    }

    private fun snapDown(value: Float): Float {
        val snapped = snap(value)
        if (snapped <= value + EPSILON || !isDiscrete) return snapped.coerceAtLeast(valueFrom)
        return stepFrom(snapped, -1).coerceAtLeast(valueFrom)
    }

    companion object {
        const val DEFAULT_MAX_TICKS = 200
        private const val EPSILON = 1e-4f
    }
}
