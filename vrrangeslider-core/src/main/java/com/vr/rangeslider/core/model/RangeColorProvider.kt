package com.vr.rangeslider.core.model

import com.vr.rangeslider.core.color.GradientColors
import com.vr.rangeslider.core.color.SliderGradient
import kotlin.math.roundToInt

fun interface RangeColorProvider {

    fun colorFor(rangeIndex: Int, startFraction: Float, endFraction: Float): Int

    companion object {

        fun cycle(vararg colors: Int): RangeColorProvider {
            require(colors.isNotEmpty()) { "At least one color is required" }
            return RangeColorProvider { index, _, _ -> colors[index % colors.size] }
        }

        fun byPosition(vararg colors: Int): RangeColorProvider {
            require(colors.isNotEmpty()) { "At least one color is required" }
            return RangeColorProvider { _, start, end -> sample(colors, (start + end) / 2f) }
        }

        fun sample(colors: IntArray, fraction: Float): Int = GradientColors.sample(colors, fraction)

        fun byPosition(gradient: SliderGradient): RangeColorProvider = byPosition(*gradient.colors)

        fun blend(from: Int, to: Int, amount: Float): Int {
            val t = amount.coerceIn(0f, 1f)
            fun channel(shift: Int): Int {
                val a = (from shr shift) and 0xFF
                val b = (to shr shift) and 0xFF
                return (a + (b - a) * t).roundToInt() and 0xFF
            }
            return (channel(24) shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
        }
    }
}
