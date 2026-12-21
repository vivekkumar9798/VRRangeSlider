package com.vr.rangeslider.core.color

import kotlin.math.cbrt
import kotlin.math.pow
import kotlin.math.roundToInt

object GradientColors {

    const val DEFAULT_STEPS = 8

    fun mix(from: Int, to: Int, amount: Float): Int {
        val t = amount.coerceIn(0f, 1f)
        val a = toOklab(from)
        val b = toOklab(to)
        val alpha = ((from ushr 24) + ((to ushr 24) - (from ushr 24)) * t).roundToInt()
        return fromOklab(
            a[0] + (b[0] - a[0]) * t,
            a[1] + (b[1] - a[1]) * t,
            a[2] + (b[2] - a[2]) * t,
            alpha,
        )
    }

    fun smooth(colors: IntArray, stepsPerStop: Int = DEFAULT_STEPS): IntArray {
        if (colors.size < 2 || stepsPerStop <= 1) return colors.copyOf()
        val result = IntArray((colors.size - 1) * stepsPerStop + 1)
        for (stop in 0 until colors.size - 1) {
            for (step in 0 until stepsPerStop) {
                result[stop * stepsPerStop + step] = mix(colors[stop], colors[stop + 1], step / stepsPerStop.toFloat())
            }
        }
        result[result.lastIndex] = colors.last()
        return result
    }

    fun sample(colors: IntArray, fraction: Float): Int {
        if (colors.size == 1) return colors[0]
        val scaled = fraction.coerceIn(0f, 1f) * (colors.size - 1)
        val index = scaled.toInt().coerceAtMost(colors.size - 2)
        return mix(colors[index], colors[index + 1], scaled - index)
    }

    private fun toLinear(channel: Int): Double {
        val c = channel / 255.0
        return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun toSrgb(linear: Double): Int {
        val c = linear.coerceIn(0.0, 1.0)
        val v = if (c <= 0.0031308) c * 12.92 else 1.055 * c.pow(1 / 2.4) - 0.055
        return (v * 255.0).roundToInt().coerceIn(0, 255)
    }

    private fun toOklab(color: Int): DoubleArray {
        val r = toLinear((color shr 16) and 0xFF)
        val g = toLinear((color shr 8) and 0xFF)
        val b = toLinear(color and 0xFF)
        val l = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
        val m = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
        val s = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)
        return doubleArrayOf(
            0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s,
            1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
            0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s,
        )
    }

    private fun fromOklab(lightness: Double, a: Double, b: Double, alpha: Int): Int {
        val l = (lightness + 0.3963377774 * a + 0.2158037573 * b).pow(3)
        val m = (lightness - 0.1055613458 * a - 0.0638541728 * b).pow(3)
        val s = (lightness - 0.0894841775 * a - 1.2914855480 * b).pow(3)
        val r = toSrgb(4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s)
        val g = toSrgb(-1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s)
        val bl = toSrgb(-0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s)
        return (alpha.coerceIn(0, 255) shl 24) or (r shl 16) or (g shl 8) or bl
    }
}
