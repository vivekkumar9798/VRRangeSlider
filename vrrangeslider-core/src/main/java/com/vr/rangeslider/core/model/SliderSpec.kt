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
    val maxSeparation: Float = 0f,
    val scale: SliderScale = SliderScale.Linear,
    val rangeDraggable: Boolean = false,
    val blockedRanges: List<ClosedFloatingPointRange<Float>> = emptyList(),
    val markers: List<SliderMarker> = emptyList(),
    /** How close a dragged thumb must come to a marker, as a fraction of the track, to snap onto it. 0 turns it off. */
    val markerSnap: Float = 0f,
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
        require(maxSeparation >= 0f) { "maxSeparation must not be negative, was $maxSeparation" }
        require(maxSeparation == 0f || maxSeparation >= minSeparation) {
            "maxSeparation ($maxSeparation) must be at least minSeparation ($minSeparation)"
        }
        require(markerSnap in 0f..1f) { "markerSnap must be between 0 and 1, was $markerSnap" }
    }

    private val sortedDiscrete: List<Float> =
        discreteValues.filter { it in valueFrom..valueTo }.distinct().sorted()

    /** [blockedRanges] clipped to the track, sorted and merged. Thumbs and ranges stay out of them. */
    val blockedZones: List<ClosedFloatingPointRange<Float>> = mergeZones(blockedRanges, valueFrom, valueTo)

    val hasBlockedZones: Boolean get() = blockedZones.isNotEmpty()

    /** [markers] that lie on the track, sorted by value. */
    val trackMarkers: List<SliderMarker> = markers.filter { it.value in valueFrom..valueTo }.sortedBy { it.value }

    /** The marker sitting exactly at [value], if any. */
    fun markerAt(value: Float): SliderMarker? =
        trackMarkers.firstOrNull { abs(it.value - value) <= EPSILON * maxOf(1f, abs(valueTo - valueFrom)) }

    /**
     * [value] pulled onto the nearest marker when it lies within [markerSnap] of it, measured along the
     * track. Markers inside a blocked zone never pull.
     */
    fun magnet(value: Float): Float {
        if (markerSnap <= 0f || trackMarkers.isEmpty()) return value
        val at = fractionOf(value)
        val nearest = trackMarkers
            .filter { !isBlocked(it.value) }
            .minByOrNull { abs(fractionOf(it.value) - at) } ?: return value
        return if (abs(fractionOf(nearest.value) - at) <= markerSnap) nearest.value else value
    }

    /** True when [value] lies inside a blocked zone. The zone edges themselves are free. */
    fun isBlocked(value: Float): Boolean = zoneAt(value) != null

    /** The start of the free stretch that ends at or after [value]: the end of the last zone before it. */
    fun freeStartBefore(value: Float): Float =
        blockedZones.lastOrNull { it.endInclusive <= value + EPSILON }?.endInclusive ?: valueFrom

    /** The end of the free stretch that starts at or before [value]: the start of the next zone after it. */
    fun freeEndAfter(value: Float): Float =
        blockedZones.firstOrNull { it.start >= value - EPSILON }?.start ?: valueTo

    /** True when a range from [start] to [end] would cover part of a blocked zone. */
    fun crossesBlocked(start: Float, end: Float): Boolean =
        blockedZones.any { it.start < end - EPSILON && it.endInclusive > start + EPSILON }

    private fun zoneAt(value: Float): ClosedFloatingPointRange<Float>? =
        blockedZones.firstOrNull { value > it.start + EPSILON && value < it.endInclusive - EPSILON }

    /** Moves a lone thumb out of a blocked zone to the nearest free edge, or returns null if none is free. */
    private fun outOfBlocked(value: Float, snap: Boolean, near: Float = value): Float? {
        val zone = zoneAt(value) ?: return value
        val below = if (snap) snapDown(zone.start) else zone.start
        val above = if (snap) snapUp(zone.endInclusive) else zone.endInclusive
        return listOf(below, above)
            .filter { it >= valueFrom - EPSILON && it <= valueTo + EPSILON && !isBlocked(it) }
            .minByOrNull { abs(it - near) }
    }

    private fun rangesCrossBlocked(values: List<Float>): Boolean =
        mode == SliderMode.Range && values.chunked(2).any { it.size == 2 && crossesBlocked(it[0], it[1]) }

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

    /** True when range thumbs are limited by [maxSeparation]. */
    val hasMaxSeparation: Boolean get() = maxSeparation > 0f && mode == SliderMode.Range

    fun fractionOf(value: Float): Float {
        val clamped = value.coerceIn(valueFrom, valueTo)
        return scale.toFraction(clamped, valueFrom, valueTo).let { if (it.isNaN()) 0f else it.coerceIn(0f, 1f) }
    }

    fun valueAt(fraction: Float): Float {
        val f = fraction.coerceIn(0f, 1f)
        if (f <= 0f) return valueFrom
        if (f >= 1f) return valueTo
        return scale.toValue(f, valueFrom, valueTo).let { if (it.isNaN()) valueFrom else it.coerceIn(valueFrom, valueTo) }
    }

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
        if (isIndependent) return base.map { v -> snap(v).let { outOfBlocked(it, true) ?: it } }
        val result = base.map(::snap).sorted().toMutableList()
        val gap = minSeparation
        for (i in 1 until count) {
            if (result[i] - result[i - 1] < gap) result[i] = snapUp(result[i - 1] + gap)
        }
        for (i in count - 2 downTo 0) {
            if (result[i + 1] - result[i] < gap) result[i] = snapDown(result[i + 1] - gap)
        }
        if (hasMaxSeparation) {
            for (i in 0 until count - 1 step 2) {
                if (result[i + 1] - result[i] > maxSeparation + EPSILON) result[i + 1] = snapDown(result[i] + maxSeparation)
            }
        }
        if (hasBlockedZones) {
            if (count == 1) {
                result[0] = outOfBlocked(result[0], true) ?: result[0]
            } else if (mode == SliderMode.Range) {
                for (i in 0 until count - 1 step 2) {
                    zoneAt(result[i])?.let { result[i] = snapUp(it.endInclusive) }
                    val limit = freeEndAfter(result[i])
                    if (result[i + 1] > limit + EPSILON) result[i + 1] = snapDown(limit)
                    if (result[i + 1] < result[i]) result[i + 1] = result[i]
                }
            }
        }
        return result
    }

    fun moveThumb(values: List<Float>, index: Int, target: Float, snap: Boolean = true): List<Float> {
        val count = values.size
        val gap = minSeparation
        val next = values.toMutableList()
        val fitted = if (snap) snap(target) else target.coerceIn(valueFrom, valueTo)
        if (isIndependent) return next.also { it[index] = outOfBlocked(fitted, snap, target) ?: values[index] }
        if (collision == ThumbCollision.Block || count == 1) {
            var low = if (index > 0) values[index - 1] + gap else valueFrom
            var high = if (index < count - 1) values[index + 1] - gap else valueTo
            if (hasMaxSeparation) {
                if (index % 2 == 0) {
                    low = maxOf(low, values[index + 1] - maxSeparation)
                } else {
                    high = minOf(high, values[index - 1] + maxSeparation)
                }
            }
            if (hasBlockedZones && mode == SliderMode.Range) {
                if (index % 2 == 0) low = maxOf(low, freeStartBefore(values[index + 1])) else high = minOf(high, freeEndAfter(values[index - 1]))
            }
            var moved = fitted
            if (moved < low) moved = if (snap) snapUp(low) else low
            if (moved > high) moved = if (snap) snapDown(high) else high
            if (count == 1 && hasBlockedZones) moved = outOfBlocked(moved, snap, target) ?: values[index]
            next[index] = if (moved < low - EPSILON || moved > high + EPSILON) values[index] else moved
            return next
        }
        var low = valueFrom + index * gap
        var high = valueTo - (count - 1 - index) * gap
        if (hasMaxSeparation) {
            if (index % 2 == 0) {
                low = maxOf(low, values[index + 1] - maxSeparation)
            } else {
                high = minOf(high, values[index - 1] + maxSeparation)
            }
        }
        if (hasBlockedZones && mode == SliderMode.Range) {
            if (index % 2 == 0) low = maxOf(low, freeStartBefore(values[index + 1])) else high = minOf(high, freeEndAfter(values[index - 1]))
        }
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
        if (hasBlockedZones && rangesCrossBlocked(next)) return values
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
        if (stepSize > 0f) return snap(value + sign * stepSize)
        if (scale == SliderScale.Linear) return snap(value + sign * span * continuousIncrementFraction)
        return snap(valueAt(fractionOf(value) + sign * continuousIncrementFraction))
    }

    /**
     * One big step from [value] for Page Up and Page Down: a tenth of the track, rounded to whole steps.
     * With a list of values it skips a tenth of the list, at least one entry.
     */
    fun pageFrom(value: Float, direction: Int, pageFraction: Float = 0.1f): Float {
        val sign = if (direction >= 0) 1 else -1
        if (sortedDiscrete.isNotEmpty()) {
            val jump = maxOf(1, (sortedDiscrete.size * pageFraction).toInt())
            val here = sortedDiscrete.indices.minBy { abs(sortedDiscrete[it] - value) }
            return sortedDiscrete[(here + sign * jump).coerceIn(0, sortedDiscrete.lastIndex)]
        }
        if (stepSize > 0f) {
            val steps = maxOf(1f, (span * pageFraction / stepSize).roundToLong().toFloat())
            return snap(value + sign * steps * stepSize)
        }
        return stepFrom(value, direction, pageFraction)
    }

    /**
     * The value [t] of the way from [from] to [to], measured along the track. On a linear scale this is
     * plain interpolation; on other scales the thumb moves at an even speed on screen.
     */
    fun lerp(from: Float, to: Float, t: Float): Float {
        if (scale == SliderScale.Linear) return from + (to - from) * t
        val a = fractionOf(from)
        return valueAt(a + (fractionOf(to) - a) * t)
    }

    /** Moves the whole range [rangeIndex] one step in [direction], keeping its width. */
    fun stepRange(values: List<Float>, rangeIndex: Int, direction: Int): List<Float> {
        val first = rangeIndex * 2
        if (mode != SliderMode.Range || first + 1 > values.lastIndex) return values
        val target = stepFrom(values[first], direction)
        if (target == values[first]) return values
        return moveRange(values, rangeIndex, target)
    }

    /**
     * Moves the whole range [rangeIndex] so it starts at [targetStart], keeping its width. The range stops
     * at the track ends and at its neighbours, respecting [minSeparation].
     */
    fun moveRange(values: List<Float>, rangeIndex: Int, targetStart: Float, snap: Boolean = true): List<Float> {
        if (mode != SliderMode.Range) return values
        val first = rangeIndex * 2
        val last = first + 1
        if (first < 0 || last > values.lastIndex) return values
        val width = values[last] - values[first]
        var low = if (first > 0) values[first - 1] + minSeparation else valueFrom
        var high = if (last < values.lastIndex) values[last + 1] - minSeparation else valueTo
        if (hasBlockedZones) {
            low = maxOf(low, freeStartBefore(values[first]))
            high = minOf(high, freeEndAfter(values[last]))
        }
        if (high - low < width - EPSILON) return values
        var start = targetStart.coerceIn(low, high - width)
        var end = start + width
        if (snap && isDiscrete) {
            start = snap(start)
            if (start < low - EPSILON) start = snapUp(low)
            end = snap(start + width)
            if (end > high + EPSILON) {
                end = snapDown(high)
                start = snap(end - width)
            }
            val gap = end - start
            val tooWide = hasMaxSeparation && gap > maxSeparation + EPSILON
            if (start < low - EPSILON || end > high + EPSILON || gap < minSeparation - EPSILON || tooWide) return values
        }
        return values.toMutableList().also {
            it[first] = start
            it[last] = end
        }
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

        private fun mergeZones(
            zones: List<ClosedFloatingPointRange<Float>>,
            from: Float,
            to: Float,
        ): List<ClosedFloatingPointRange<Float>> {
            val clipped = zones
                .map { minOf(it.start, it.endInclusive).coerceIn(from, to)..maxOf(it.start, it.endInclusive).coerceIn(from, to) }
                .filter { it.endInclusive > it.start }
                .sortedBy { it.start }
            val merged = mutableListOf<ClosedFloatingPointRange<Float>>()
            for (zone in clipped) {
                val last = merged.lastOrNull()
                if (last != null && zone.start <= last.endInclusive) {
                    merged[merged.lastIndex] = last.start..maxOf(last.endInclusive, zone.endInclusive)
                } else {
                    merged += zone
                }
            }
            return merged
        }
    }
}
