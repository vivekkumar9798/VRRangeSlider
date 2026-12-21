package com.vr.rangeslider.core.animation

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sin

sealed interface AnimationCurve {

    fun transform(t: Float): Float

    data object Instant : AnimationCurve {
        override fun transform(t: Float): Float = 1f
    }

    data object Linear : AnimationCurve {
        override fun transform(t: Float): Float = t
    }

    class Cubic(private val x1: Float, private val y1: Float, private val x2: Float, private val y2: Float) : AnimationCurve {

        override fun transform(t: Float): Float {
            if (t <= 0f) return 0f
            if (t >= 1f) return 1f
            var u = t
            repeat(NEWTON_STEPS) {
                val x = bezier(u, x1, x2) - t
                if (abs(x) < EPSILON) return bezier(u, y1, y2)
                val slope = slope(u, x1, x2)
                if (abs(slope) < EPSILON) return@repeat
                u -= x / slope
            }
            var low = 0f
            var high = 1f
            u = t
            repeat(BISECTION_STEPS) {
                val x = bezier(u, x1, x2)
                if (abs(x - t) < EPSILON) return bezier(u, y1, y2)
                if (x < t) low = u else high = u
                u = (low + high) / 2f
            }
            return bezier(u, y1, y2)
        }

        private fun bezier(u: Float, p1: Float, p2: Float): Float {
            val inv = 1f - u
            return 3f * inv * inv * u * p1 + 3f * inv * u * u * p2 + u * u * u
        }

        private fun slope(u: Float, p1: Float, p2: Float): Float {
            val inv = 1f - u
            return 3f * inv * inv * p1 + 6f * inv * u * (p2 - p1) + 3f * u * u * (1f - p2)
        }

        private companion object {
            const val NEWTON_STEPS = 8
            const val BISECTION_STEPS = 20
            const val EPSILON = 1e-5f
        }
    }

    class Overshoot(private val tension: Float) : AnimationCurve {
        override fun transform(t: Float): Float {
            val s = t - 1f
            return s * s * ((tension + 1f) * s + tension) + 1f
        }
    }

    data object Elastic : AnimationCurve {
        private const val PERIOD = (2.0 * PI / 3.0).toFloat()

        override fun transform(t: Float): Float = when {
            t <= 0f -> 0f
            t >= 1f -> 1f
            else -> 2f.pow(-10f * t) * sin((t * 10f - 0.75f) * PERIOD) + 1f
        }
    }

    data object Bounce : AnimationCurve {
        private const val N = 7.5625f
        private const val D = 2.75f

        override fun transform(t: Float): Float = when {
            t < 1f / D -> N * t * t
            t < 2f / D -> (t - 1.5f / D).let { N * it * it + 0.75f }
            t < 2.5f / D -> (t - 2.25f / D).let { N * it * it + 0.9375f }
            else -> (t - 2.625f / D).let { N * it * it + 0.984375f }
        }
    }
}
