package com.vrrangeslider.ui.common

import com.vr.rangeslider.core.format.ValueFormatter
import com.vr.rangeslider.core.model.SliderMarker
import kotlin.math.roundToInt

object SliderReadouts {

    val time: ValueFormatter = ValueFormatter.timeOfDay()
    val clock: ValueFormatter = ValueFormatter.timeOfDay(is24Hour = true)
    val money: ValueFormatter = ValueFormatter.decimal("#,##0").withPrefix("$")
    val kilometres: ValueFormatter = ValueFormatter.decimal("0").withSuffix(" km")
    val percent: ValueFormatter = ValueFormatter { value ->
        val rounded = value.roundToInt()
        if (rounded > 0) "+$rounded%" else "$rounded%"
    }
    val plainFormatter: ValueFormatter = ValueFormatter.decimal("0")
    val ratingLabels = listOf("Poor", "Fair", "Good", "Great", "Superb")
    val rating: ValueFormatter = ValueFormatter { ratingLabels.getOrElse(it.roundToInt() - 1) { "" } }

    fun radius(value: Float) = kilometres.format(value)

    fun dual(you: Float, market: Float): String {
        val gap = kotlin.math.abs(you - market)
        val side = when {
            gap < 1f -> "level with the market"
            you < market -> "${money.format(gap)} under the market"
            else -> "${money.format(gap)} over the market"
        }
        return "You ${money.format(you)}, $side"
    }

    fun autoMove(start: Float, end: Float, duration: String) = "${time.format(start)} to ${time.format(end)} in $duration"

    fun gradient(name: String, start: Float, end: Float) = "$name, ${start.roundToInt()} to ${end.roundToInt()}"

    fun budget(start: Float, end: Float) = "${money.format(start)} to ${money.format(end)}"

    fun hours(start: Float, end: Float) = "${time.format(start)} to ${time.format(end)}"

    fun split(values: List<Float>) = values.chunked(2).joinToString(", ") { "${clock.format(it[0])} to ${clock.format(it[1])}" }

    fun adjustment(value: Float) = percent.format(value)

    fun crew(start: Float, end: Float) = "${start.roundToInt()} to ${end.roundToInt()} people"

    fun rating(start: Float, end: Float) = "${rating.format(start)} to ${rating.format(end)}"

    fun distance(start: Float, end: Float) = "${kilometres.format(start)} to ${kilometres.format(end)}"

    fun urgency(start: Float, end: Float) = "Score ${start.roundToInt()} to ${end.roundToInt()}"

    fun experience(start: Float, end: Float) = "${start.roundToInt()} to ${end.roundToInt()} years"

    fun floors(start: Float, end: Float, load: Float) =
        "Floor ${start.roundToInt()} to ${end.roundToInt()}, up to ${load.roundToInt()} kg"

    val kilograms: ValueFormatter = ValueFormatter.decimal("0").withSuffix(" kg")

    fun surge(start: Float, end: Float, shadeStart: Float, shadeEnd: Float) =
        "${hours(start, end)}, shades ${shadeStart.roundToInt()} to ${shadeEnd.roundToInt()}"

    fun dials(start: Float, end: Float, fee: Float) = "${hours(start, end)}, fee ${fee.roundToInt()}%"

    val feePercent: ValueFormatter = ValueFormatter.decimal("0").withSuffix("%")

    fun stay(start: Float, end: Float): String {
        val nights = (end - start).roundToInt()
        return "Day ${start.roundToInt()} to ${end.roundToInt()}, $nights night${if (nights == 1) "" else "s"}"
    }

    val fileSize: ValueFormatter = ValueFormatter { mb ->
        when {
            mb >= 1024f -> "%.1f GB".format(mb / 1024f)
            mb >= 10f -> "${mb.roundToInt()} MB"
            else -> "%.1f MB".format(mb)
        }
    }

    /** Stays per price band, a skewed bell shape that ends in a long tail. */
    val priceHistogram: List<Float> = List(36) { i ->
        val x = i / 35f
        val bell = kotlin.math.exp(-((x - 0.3f) * (x - 0.3f)) / 0.03f)
        val tail = 0.25f * kotlin.math.exp(-x * 2.5f)
        val wobble = 0.08f * kotlin.math.sin(i * 1.7f)
        (bell + tail + wobble).coerceAtLeast(0.04f)
    }

    fun plain(start: Float, end: Float) = "${start.roundToInt()} to ${end.roundToInt()}"

    fun duration(start: Float, end: Float): String {
        val minutes = (end - start).roundToInt()
        val hours = minutes / 60
        val rest = minutes % 60
        return if (rest == 0) "$hours h" else "$hours h $rest min"
    }

    /** Pins on the salary demo: where the market sits. */
    val salaryMarkers: List<SliderMarker> = listOf(
        SliderMarker(60000f, "Low"),
        SliderMarker(95000f, "Average"),
        SliderMarker(150000f, "Top 10%"),
    )

    val celsius: ValueFormatter = ValueFormatter.decimal("0.#").withSuffix("°")

    /** Pins on the thermostat dial. */
    val thermostatMarkers: List<SliderMarker> = listOf(
        SliderMarker(16f, "Away"),
        SliderMarker(19f, "Eco"),
        SliderMarker(22f, "Comfort"),
        SliderMarker(26f, "Warm"),
    )

    fun thermostat(value: Float): String {
        val mode = thermostatMarkers.lastOrNull { it.value <= value + 0.01f }?.label ?: "Frost guard"
        return "${celsius.format(value)}, $mode"
    }

    /** Already booked meeting slots, in minutes from midnight. */
    val bookedSlots: List<ClosedFloatingPointRange<Float>> = listOf(600f..690f, 780f..840f, 960f..1050f)

    fun booking(start: Float, end: Float) = "${hours(start, end)}, ${duration(start, end)}"

    val clipTime: ValueFormatter = ValueFormatter { seconds ->
        val total = seconds.roundToInt().coerceAtLeast(0)
        "%d:%02d".format(total / 60, total % 60)
    }

    fun trim(start: Float, end: Float, playhead: Float?): String {
        val length = "${(end - start).roundToInt()} s clip"
        val head = playhead?.let { ", at ${clipTime.format(it)}" } ?: ""
        return "${clipTime.format(start)} to ${clipTime.format(end)}, $length$head"
    }

    /** A made-up voice note: words, short pauses and a quiet gap in the middle. */
    val voiceWaveform: List<Float> = List(160) { i ->
        val speech = kotlin.math.abs(kotlin.math.sin(i * 0.9f) * 0.55f + kotlin.math.sin(i * 0.23f) * 0.45f)
        val pause = if (i % 37 in 30..36 || i in 76..86) 0.08f else 1f
        (speech * pause).coerceAtLeast(0.05f)
    }
}
