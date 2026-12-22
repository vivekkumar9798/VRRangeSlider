package com.vr.rangeslider.core.format

import kotlin.math.roundToInt

/** Text for the label drawn under the middle of a range, such as "2 h 30 min" or "$50,000". */
fun interface RangeLabelFormatter {
    fun format(start: Float, end: Float): String

    companion object {
        /** The width of the range, end minus start, written with [formatter]. */
        fun width(formatter: ValueFormatter = ValueFormatter.Default): RangeLabelFormatter =
            RangeLabelFormatter { start, end -> formatter.format(end - start) }

        /** The width of a range of minutes as a duration: "45 min", "2 h" or "2 h 30 min". */
        fun minutes(): RangeLabelFormatter = RangeLabelFormatter { start, end -> duration((end - start).roundToInt()) }

        /** The width of a range of seconds as a clip length: "0:45" or "12:05". */
        fun seconds(): RangeLabelFormatter = RangeLabelFormatter { start, end ->
            val total = (end - start).roundToInt().coerceAtLeast(0)
            "%d:%02d".format(total / 60, total % 60)
        }

        private fun duration(totalMinutes: Int): String {
            val minutes = totalMinutes.coerceAtLeast(0)
            val hours = minutes / 60
            val rest = minutes % 60
            return when {
                hours == 0 -> "$rest min"
                rest == 0 -> "$hours h"
                else -> "$hours h $rest min"
            }
        }
    }
}
