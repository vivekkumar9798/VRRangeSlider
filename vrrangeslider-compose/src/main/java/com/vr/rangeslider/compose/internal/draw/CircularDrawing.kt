package com.vr.rangeslider.compose.internal.draw

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import com.vr.rangeslider.compose.style.VRCircularStyle
import com.vr.rangeslider.core.layout.CircularGeometry
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderSpec
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private const val DISABLED_ALPHA = 0.38f
private const val HIGHLIGHT_SCALE = 1.35f

internal fun DrawScope.drawCircularSlider(
    geometry: CircularGeometry,
    spec: SliderSpec,
    values: List<Float>,
    visual: List<Float>,
    style: VRCircularStyle,
    enabled: Boolean,
    press: FloatArray,
    focused: List<Int>,
    textMeasurer: TextMeasurer,
    drawCenterLabel: Boolean,
) {
    val g = geometry
    val alpha = if (enabled) 1f else DISABLED_ALPHA
    val topLeft = Offset(g.centerX - g.radius, g.centerY - g.radius)
    val arcSize = Size(g.radius * 2f, g.radius * 2f)
    val trackWidth = style.trackWidth.toPx()
    drawArc(style.trackColor, g.startAngle, g.signedSweep, false, topLeft, arcSize, alpha, Stroke(trackWidth, cap = StrokeCap.Round))

    val segments = spec.activeSegments(visual)
    fun accent(rangeIndex: Int): Color? {
        val provider = style.rangeColors ?: return null
        val segment = segments.getOrNull(rangeIndex) ?: return null
        return Color(provider.colorFor(rangeIndex, spec.fractionOf(segment.start), spec.fractionOf(segment.endInclusive)))
    }
    fun thumbAccent(index: Int): Color? {
        if (!style.tintThumbsWithRangeColor && !spec.isIndependent) return null
        val provider = style.rangeColors ?: return null
        val span = spec.accentSpan(index, visual) ?: return null
        return Color(provider.colorFor(spec.rangeIndexOf(index), spec.fractionOf(span.start), spec.fractionOf(span.endInclusive)))
    }
    fun rangePress(rangeIndex: Int): Float =
        if (spec.isSingleThumb) press.getOrElse(0) { 0f } else max(press.getOrElse(rangeIndex * 2) { 0f }, press.getOrElse(rangeIndex * 2 + 1) { 0f })

    segments.forEachIndexed { index, segment ->
        val from = if (spec.mode == SliderMode.Single) 0f else spec.fractionOf(segment.start)
        val to = spec.fractionOf(segment.endInclusive)
        val sweep = (to - from) * g.sweepAngle
        if (sweep <= 0f) return@forEachIndexed
        val highlight = if (style.highlightActiveRange) rangePress(index) else 0f
        val stroke = Stroke(trackWidth * (1f + (HIGHLIGHT_SCALE - 1f) * highlight), cap = StrokeCap.Round)
        val rangeColor = accent(index)
        val gradient = style.activeGradient
        when {
            rangeColor != null -> drawArc(rangeColor, g.angleAt(from), sweep * g.directionSign, false, topLeft, arcSize, alpha, stroke)
            gradient != null && gradient.size >= 2 -> {
                val span = g.sweepAngle / CircularGeometry.FULL_CIRCLE
                val smooth = smoothGradient(gradient)
                val stops = smooth.mapIndexed { i, color -> (i / (smooth.size - 1f) * span) to color }.toTypedArray()
                val center = Offset(g.centerX, g.centerY)
                withTransform({
                    rotate(g.startAngle, center)
                    scale(1f, g.directionSign, center)
                }) {
                    drawArc(Brush.sweepGradient(*stops, center = center), from * g.sweepAngle, sweep, false, topLeft, arcSize, alpha, stroke)
                }
            }
            else -> drawArc(style.activeColor, g.angleAt(from), sweep * g.directionSign, false, topLeft, arcSize, alpha, stroke)
        }
    }

    if (style.showTicks) {
        for (tick in spec.tickValues()) {
            val fraction = spec.fractionOf(tick)
            val color = if (spec.isInSelection(tick, values)) style.activeTickColor else style.tickColor
            drawCircle(color, style.tickSize.toPx() / 2f, Offset(g.xAt(fraction), g.yAt(fraction)), alpha)
        }
    }

    val markerStyle = style.markers
    for (marker in spec.trackMarkers) {
        val angle = Math.toRadians(g.angleAt(spec.fractionOf(marker.value)).toDouble())
        val cos = kotlin.math.cos(angle).toFloat()
        val sin = kotlin.math.sin(angle).toFloat()
        val length = markerStyle.height.toPx()
        val inner = g.radius - length / 2f
        val outer = g.radius + length / 2f
        drawLine(
            color = marker.color?.let { Color(it) } ?: markerStyle.color,
            start = Offset(g.centerX + inner * cos, g.centerY + inner * sin),
            end = Offset(g.centerX + outer * cos, g.centerY + outer * sin),
            strokeWidth = markerStyle.width.toPx(),
            cap = StrokeCap.Round,
            alpha = alpha,
        )
        val label = marker.label ?: continue
        val layout = textMeasurer.measure(label, markerStyle.labelTextStyle)
        // The label sits just inside the ring, pushed in by half its own size so it never touches the track.
        val reach = inner - markerStyle.labelMargin.toPx() - abs(cos) * layout.size.width / 2f - abs(sin) * layout.size.height / 2f
        val cx = g.centerX + reach * cos
        val cy = g.centerY + reach * sin
        drawText(layout, topLeft = Offset(cx - layout.size.width / 2f, cy - layout.size.height / 2f), alpha = alpha)
    }

    for (index in visual.indices) {
        val fraction = spec.fractionOf(visual[index])
        val center = Offset(g.xAt(fraction), g.yAt(fraction))
        val pressed = press.getOrElse(index) { 0f }
        val thumbAccent = thumbAccent(index)
        val halo = max(pressed, if (index in focused) 1f else 0f)
        val thumbSize = style.thumbSize.toPx()
        if (halo > 0f && enabled) {
            drawCircle(thumbAccent?.copy(alpha = 0.18f) ?: style.haloColor, thumbSize * (0.6f + 0.4f * halo), center, min(halo, 1f))
        }
        val radius = thumbSize / 2f * (1f + (style.thumbPressedScale - 1f) * pressed)
        val elevation = style.thumbElevation.toPx()
        if (elevation > 0f && enabled) drawCircle(Color.Black.copy(alpha = 0.14f), radius + elevation / 2f, center + Offset(0f, elevation / 2f))
        drawCircle(style.thumbColor, radius, center)
        val strokeWidth = style.thumbStrokeWidth.toPx()
        val image = style.imageFor(index)
        if (image != null) {
            val clip = Path().apply { addOval(Rect(center, radius)) }
            drawCroppedPainter(image, clip, center.x, center.y, radius * 2f, radius * 2f, alpha)
        }
        val strokeColor = thumbAccent ?: style.thumbStrokeColor
        if (strokeWidth > 0f) drawCircle(strokeColor, radius - strokeWidth / 2f, center, alpha, Stroke(strokeWidth))
        if (image == null) style.iconFor(index)?.let { icon ->
            val size = style.iconSize.toPx() * (1f + (style.thumbPressedScale - 1f) * pressed)
            val tint = thumbAccent ?: style.iconTint
            translate(center.x - size / 2f, center.y - size / 2f) {
                with(icon) { draw(Size(size, size), alpha = alpha, colorFilter = tint?.let { ColorFilter.tint(it) }) }
            }
        }
    }

    if (drawCenterLabel) {
        val text = if (spec.isSingleThumb) {
            style.valueFormatter.format(values.first())
        } else {
            values.chunked(2).joinToString("\n") { style.valueFormatter.format(it[0]) + style.rangeSeparator + style.valueFormatter.format(it[1]) }
        }
        val maxWidth = g.radius * 1.5f
        var label = textMeasurer.measure(text, style.centerTextStyle)
        if (label.size.width > maxWidth) {
            val scale = maxWidth / label.size.width
            label = textMeasurer.measure(text, style.centerTextStyle.copy(fontSize = style.centerTextStyle.fontSize * scale))
        }
        val caption = style.caption?.let { textMeasurer.measure(it, style.captionTextStyle) }
        val total = label.size.height + (caption?.size?.height ?: 0)
        var top = g.centerY - total / 2f
        drawText(label, topLeft = Offset(g.centerX - label.size.width / 2f, top), alpha = alpha)
        top += label.size.height
        caption?.let { drawText(it, topLeft = Offset(g.centerX - it.size.width / 2f, top), alpha = alpha) }
    }
}
