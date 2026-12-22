package com.vr.rangeslider.core.format

import java.text.DecimalFormatSymbols
import java.util.Locale

/** Reads a value typed by the user. Returns null when the text holds no number. */
fun interface ValueParser {
    fun parse(text: String): Float?

    companion object {
        /** Reads plain numbers and ignores currency signs, units and grouping, so "$1,200" reads as 1200. */
        val Default: ValueParser = number()

        fun number(locale: Locale = Locale.getDefault()): ValueParser {
            val decimal = DecimalFormatSymbols.getInstance(locale).decimalSeparator
            return ValueParser { text ->
                val cleaned = buildString {
                    for (c in text) {
                        when {
                            c.isDigit() -> append(c)
                            c == decimal -> append('.')
                            (c == '-' || c == '\u2212') && isEmpty() -> append('-')
                        }
                    }
                }
                cleaned.toFloatOrNull()?.takeIf { it.isFinite() }
            }
        }
    }
}
