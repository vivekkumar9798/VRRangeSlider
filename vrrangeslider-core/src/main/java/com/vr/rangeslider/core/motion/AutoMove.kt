package com.vr.rangeslider.core.motion

import com.vr.rangeslider.core.animation.SliderAnimation
import com.vr.rangeslider.core.model.SliderSpec
import kotlin.time.Duration

class AutoMove(
    val from: List<Float>,
    val to: List<Float>,
    val duration: Duration,
    val repeat: AutoMoveRepeat = AutoMoveRepeat.Once,
    val animation: SliderAnimation = SliderAnimation.Linear,
    /** When set, values move at an even speed along the track on this spec's scale. */
    val spec: SliderSpec? = null,
) {

    init {
        require(from.size == to.size) { "from has ${from.size} values but to has ${to.size}" }
        require(duration.isPositive() && duration.isFinite()) { "duration must be positive and finite, was $duration" }
    }

    val durationMillis: Long get() = duration.inWholeMilliseconds.coerceAtLeast(1L)

    fun isFinished(elapsedMillis: Long): Boolean = repeat == AutoMoveRepeat.Once && elapsedMillis >= durationMillis

    fun progressAt(elapsedMillis: Long): Float {
        val elapsed = elapsedMillis.coerceAtLeast(0L)
        val cycle = elapsed / durationMillis
        val within = (elapsed % durationMillis).toFloat() / durationMillis
        return when (repeat) {
            AutoMoveRepeat.Once -> if (elapsed >= durationMillis) 1f else within
            AutoMoveRepeat.Restart -> within
            AutoMoveRepeat.Reverse -> if (cycle % 2 == 0L) within else 1f - within
        }
    }

    fun valuesAt(elapsedMillis: Long): List<Float> {
        val eased = animation.transform(progressAt(elapsedMillis))
        val path = spec
        return if (path == null) {
            from.indices.map { from[it] + (to[it] - from[it]) * eased }
        } else {
            from.indices.map { path.lerp(from[it], to[it], eased) }
        }
    }
}
