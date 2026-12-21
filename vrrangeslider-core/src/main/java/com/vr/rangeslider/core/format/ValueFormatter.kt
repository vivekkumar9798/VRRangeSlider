package com.vr.rangeslider.core.format

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.roundToInt

fun interface ValueFormatter {
    fun format(value: Float): String

    fun withPrefix(prefix: String): ValueFormatter = ValueFormatter { prefix + format(it) }

    fun withSuffix(suffix: String): ValueFormatter = ValueFormatter { format(it) + suffix }

    companion object {
        val Default: ValueFormatter = decimal("0.##")

        fun decimal(pattern: String, locale: Locale = Locale.getDefault()): ValueFormatter {
            val symbols = DecimalFormatSymbols.getInstance(locale)
            return ValueFormatter { value -> DecimalFormat(pattern, symbols).format(value.toDouble()) }
        }

        fun timeOfDay(is24Hour: Boolean = false): ValueFormatter = ValueFormatter { value ->
            val total = value.roundToInt().mod(MINUTES_PER_DAY)
            val hours = total / 60
            val minutes = total % 60
            if (is24Hour) {
                String.format(Locale.US, "%02d:%02d", hours, minutes)
            } else {
                val hour12 = if (hours % 12 == 0) 12 else hours % 12
                val suffix = if (hours < 12) "AM" else "PM"
                String.format(Locale.US, "%d:%02d %s", hour12, minutes, suffix)
            }
        }

        private const val MINUTES_PER_DAY = 24 * 60
    }
}
