package com.vr.rangeslider.core.model

import kotlin.math.exp
import kotlin.math.expm1
import kotlin.math.ln
import kotlin.math.ln1p
import kotlin.math.pow

/**
 * Maps values to positions on the track. A fraction of 0 is the start of the track and 1 is the end.
 *
 * Implement this interface for a custom scale. Both functions must be increasing and must undo each other.
 */
interface SliderScale {

    fun toFraction(value: Float, valueFrom: Float, valueTo: Float): Float

    fun toValue(fraction: Float, valueFrom: Float, valueTo: Float): Float

    /** Even spacing: the middle of the track is the middle value. */
    object Linear : SliderScale {
        override fun toFraction(value: Float, valueFrom: Float, valueTo: Float): Float =
            (value - valueFrom) / (valueTo - valueFrom)

        override fun toValue(fraction: Float, valueFrom: Float, valueTo: Float): Float =
            valueFrom + fraction * (valueTo - valueFrom)
    }

    /**
     * Small values get more room. Each step along the track multiplies the value, which suits prices,
     * file sizes and frequencies. When valueFrom is 0 or less the scale uses log(1 + value - valueFrom).
     */
    object Logarithmic : SliderScale {
        override fun toFraction(value: Float, valueFrom: Float, valueTo: Float): Float =
            if (valueFrom > 0f) {
                (ln(value.toDouble() / valueFrom) / ln(valueTo.toDouble() / valueFrom)).toFloat()
            } else {
                (ln1p((value - valueFrom).toDouble()) / ln1p((valueTo - valueFrom).toDouble())).toFloat()
            }

        override fun toValue(fraction: Float, valueFrom: Float, valueTo: Float): Float =
            if (valueFrom > 0f) {
                (valueFrom * exp(fraction * ln(valueTo.toDouble() / valueFrom))).toFloat()
            } else {
                (valueFrom + expm1(fraction * ln1p((valueTo - valueFrom).toDouble()))).toFloat()
            }
    }

    /**
     * Value grows with the track position raised to [exponent]. An exponent above 1 gives small values
     * more room, below 1 gives large values more room, and 1 is linear.
     */
    data class Power(val exponent: Float) : SliderScale {
        init {
            require(exponent > 0f && exponent.isFinite()) { "exponent must be positive, was $exponent" }
        }

        override fun toFraction(value: Float, valueFrom: Float, valueTo: Float): Float {
            val linear = ((value - valueFrom) / (valueTo - valueFrom)).coerceIn(0f, 1f)
            return linear.toDouble().pow(1.0 / exponent).toFloat()
        }

        override fun toValue(fraction: Float, valueFrom: Float, valueTo: Float): Float =
            valueFrom + fraction.coerceIn(0f, 1f).toDouble().pow(exponent.toDouble()).toFloat() * (valueTo - valueFrom)
    }
}
