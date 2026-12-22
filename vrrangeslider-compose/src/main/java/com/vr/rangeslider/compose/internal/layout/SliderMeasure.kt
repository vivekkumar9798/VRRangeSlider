package com.vr.rangeslider.compose.internal.layout

import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import com.vr.rangeslider.compose.style.VRSliderStyle
import com.vr.rangeslider.core.layout.SliderMetrics
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.TooltipMode
import kotlin.math.max

internal const val HIGHLIGHT_SCALE = 1.35f

internal fun sliderMetrics(
    style: VRSliderStyle,
    spec: SliderSpec,
    measurer: TextMeasurer,
    density: Density,
    vertical: Boolean = false,
): SliderMetrics = with(density) {
    val tooltip = style.tooltip
    val tooltipHeight = when {
        tooltip.mode == TooltipMode.Never -> 0f
        vertical -> widestTooltip(style, spec, measurer, density) + tooltip.arrowSize.toPx()
        else -> measurer.measure("0", tooltip.textStyle).size.height + tooltip.paddingVertical.toPx() * 2f + tooltip.arrowSize.toPx()
    }
    val ticks = style.ticks
    val labelHeight = when {
        !ticks.showLabels || spec.tickValues().isEmpty() -> 0f
        vertical -> widestTickLabel(style, spec, measurer)
        else -> measurer.measure("0", ticks.labelTextStyle).size.height.toFloat()
    }
    val markerStyle = style.markers
    val markers = spec.trackMarkers
    val markerLabelHeight = when {
        markers.none { it.label != null } -> 0f
        vertical -> markers.maxOf { m -> m.label?.let { measurer.measure(it, markerStyle.labelTextStyle).size.width.toFloat() } ?: 0f }
        else -> measurer.measure("0", markerStyle.labelTextStyle).size.height.toFloat()
    }
    val rangeLabel = style.rangeLabel?.takeIf { spec.mode == SliderMode.Range }
    val rangeLabelHeight = when {
        rangeLabel == null -> 0f
        vertical -> listOf(rangeLabel.formatter.format(spec.valueFrom, spec.valueTo), rangeLabel.formatter.format(0f, 0f))
            .maxOf { measurer.measure(it, rangeLabel.textStyle).size.width.toFloat() }
        else -> measurer.measure("0", rangeLabel.textStyle).size.height.toFloat()
    }
    val track = style.track
    val thumb = style.thumb
    val activeHeight = (track.activeHeight ?: track.height).toPx() * if (track.highlightActiveRange) HIGHLIGHT_SCALE else 1f
    SliderMetrics(
        thumbWidth = thumb.width.toPx(),
        thumbHeight = thumb.height.toPx(),
        thumbPressedScale = thumb.pressedScale,
        haloRadius = thumb.haloRadius.toPx(),
        touchTargetSize = thumb.touchSize.toPx(),
        trackHeight = max(track.height.toPx(), activeHeight),
        tooltipHeight = tooltipHeight,
        tooltipMargin = tooltip.margin.toPx(),
        tickLabelHeight = labelHeight,
        tickLabelMargin = ticks.labelMargin.toPx(),
        tickLabelPosition = ticks.labelPosition,
        histogramHeight = style.histogram?.takeIf { it.values.isNotEmpty() }?.height?.toPx() ?: 0f,
        histogramMargin = style.histogram?.margin?.toPx() ?: 0f,
        tooltipOverHistogram = style.histogram?.tooltipOverlap ?: true,
        markerLabelHeight = markerLabelHeight,
        markerLabelMargin = if (markerLabelHeight > 0f) markerStyle.labelMargin.toPx() else 0f,
        markerReach = if (markers.isNotEmpty()) markerStyle.height.toPx() / 2f else 0f,
        rangeLabelHeight = rangeLabelHeight,
        rangeLabelMargin = if (rangeLabel != null) rangeLabel.margin.toPx() else 0f,
    )
}

internal fun bubbleWidth(style: VRSliderStyle, measurer: TextMeasurer, density: Density, label: String): Float =
    with(density) {
        val tooltip = style.tooltip
        max(measurer.measure(label, tooltip.textStyle).size.width + tooltip.paddingHorizontal.toPx() * 2f, tooltip.minWidth.toPx())
    }

internal fun widestTickLabel(style: VRSliderStyle, spec: SliderSpec, measurer: TextMeasurer): Float {
    val ticks = style.ticks
    val formatter = ticks.labelFormatter ?: style.valueFormatter
    val values = spec.tickValues()
    return values.indices
        .filter { it % ticks.labelEvery == 0 }
        .maxOfOrNull { index ->
            val label = ticks.labels?.getOrNull(index) ?: formatter.format(values[index])
            measurer.measure(label, ticks.labelTextStyle).size.width.toFloat()
        } ?: 0f
}

private fun widestTooltip(style: VRSliderStyle, spec: SliderSpec, measurer: TextMeasurer, density: Density): Float {
    val samples = buildList {
        add(spec.valueFrom)
        add(spec.valueTo)
        add((spec.valueFrom + spec.valueTo) / 2f)
        addAll(spec.tickValues())
    }
    return samples.maxOf { bubbleWidth(style, measurer, density, style.valueFormatter.format(it)) }
}
