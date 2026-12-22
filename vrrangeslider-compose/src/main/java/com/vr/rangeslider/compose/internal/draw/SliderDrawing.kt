package com.vr.rangeslider.compose.internal.draw

import android.os.Build
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import com.vr.rangeslider.compose.internal.layout.HIGHLIGHT_SCALE
import com.vr.rangeslider.compose.internal.layout.widestTickLabel
import com.vr.rangeslider.compose.style.VRSliderStyle
import com.vr.rangeslider.core.layout.Histogram
import com.vr.rangeslider.core.layout.SliderGeometry
import com.vr.rangeslider.core.model.GradientSpan
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.ThumbShape
import com.vr.rangeslider.core.model.TickLabelPosition
import com.vr.rangeslider.core.model.TooltipMode
import com.vr.rangeslider.core.model.TrackImageMode
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private const val DISABLED_ALPHA = 0.38f

internal fun DrawScope.drawSlider(
    geometry: SliderGeometry,
    spec: SliderSpec,
    values: List<Float>,
    visual: List<Float>,
    style: VRSliderStyle,
    enabled: Boolean,
    press: FloatArray,
    tooltip: FloatArray,
    rangeColors: List<Color>?,
    focused: List<Int>,
    textMeasurer: TextMeasurer,
) {
    val alpha = if (enabled) 1f else DISABLED_ALPHA
    val scene = Scene(geometry, spec, values, visual, style, enabled, alpha, press, tooltip, rangeColors, textMeasurer)
    drawHistogram(scene)
    drawInactiveTrack(scene)
    spec.activeSegments(visual).forEachIndexed { index, segment -> drawSegment(scene, index, segment) }
    drawBlockedZones(scene)
    drawTicks(scene)
    drawMarkers(scene)
    drawRangeLabels(scene)
    for (index in visual.indices) drawThumb(scene, index, index in focused)
    drawTooltips(scene)
}

private class Scene(
    val g: SliderGeometry,
    val spec: SliderSpec,
    val values: List<Float>,
    val visual: List<Float>,
    val style: VRSliderStyle,
    val enabled: Boolean,
    val alpha: Float,
    val press: FloatArray,
    val tooltip: FloatArray,
    val rangeColors: List<Color>?,
    val measurer: TextMeasurer,
) {
    fun thumbX(index: Int): Float = g.xAt(spec.fractionOf(visual[index]))

    fun accent(index: Int): Color? {
        if (!style.thumb.tintWithRangeColor && !spec.isIndependent) return null
        return rangeColors?.getOrNull(spec.rangeIndexOf(index))
    }

    fun rangePress(rangeIndex: Int): Float =
        if (spec.isSingleThumb) {
            press.getOrElse(0) { 0f }
        } else {
            max(press.getOrElse(rangeIndex * 2) { 0f }, press.getOrElse(rangeIndex * 2 + 1) { 0f })
        }
}

private fun DrawScope.drawHistogram(scene: Scene) {
    val histogram = scene.style.histogram ?: return
    val data = histogram.values
    if (data.isEmpty()) return
    val g = scene.g
    val count = data.size
    val max = data.maxOf { it }
    val spacing = histogram.barSpacing.toPx()
    val radius = histogram.cornerRadius.toPx()
    for (index in 0 until count) {
        val level = Histogram.level(data, index, max)
        if (level <= 0f) continue
        val a = g.xAt(Histogram.barStart(index, count))
        val b = g.xAt(Histogram.barEnd(index, count))
        val left = min(a, b) + spacing / 2f
        val width = max(a, b) - spacing / 2f - left
        if (width <= 0f) continue
        val height = g.histogramHeight * level
        val selected = Histogram.isSelected(scene.spec, scene.visual, index, count)
        drawRoundRect(
            color = if (selected) histogram.activeColor else histogram.color,
            topLeft = Offset(left, g.histogramBottom - height),
            size = Size(width, height),
            cornerRadius = CornerRadius(min(radius, width / 2f)),
            alpha = scene.alpha,
        )
    }
}

private fun DrawScope.drawInactiveTrack(scene: Scene) {
    val track = scene.style.track
    val height = track.height.toPx()
    val radius = track.cornerRadius?.toPx() ?: (height / 2f)
    drawRoundRect(
        color = track.color,
        topLeft = Offset(scene.g.trackStart, scene.g.centerY - height / 2f),
        size = Size(scene.g.trackWidth, height),
        cornerRadius = CornerRadius(radius),
        alpha = scene.alpha,
    )
}

/** Blocked zones: a tinted band with diagonal stripes, so they read as "not available" without color alone. */
private fun DrawScope.drawBlockedZones(scene: Scene) {
    val zones = scene.spec.blockedZones
    if (zones.isEmpty()) return
    val track = scene.style.track
    val g = scene.g
    val height = max(track.height.toPx(), (track.activeHeight ?: track.height).toPx())
    val radius = track.cornerRadius?.toPx() ?: (height / 2f)
    val top = g.centerY - height / 2f
    val stripeGap = max(height * 0.9f, 4f)
    val stripeWidth = max(height * 0.25f, 1.5f)
    for (zone in zones) {
        val a = g.xAt(scene.spec.fractionOf(zone.start))
        val b = g.xAt(scene.spec.fractionOf(zone.endInclusive))
        val left = min(a, b)
        val width = max(abs(b - a), height)
        val rect = RoundRect(left, top, left + width, top + height, CornerRadius(min(radius, width / 2f)))
        drawPath(Path().apply { addRoundRect(rect) }, track.blockedColor, alpha = scene.alpha)
        clipPath(Path().apply { addRoundRect(rect) }) {
            var x = left - height
            while (x < left + width + height) {
                drawLine(
                    color = track.blockedStripeColor,
                    start = Offset(x, top + height),
                    end = Offset(x + height, top),
                    strokeWidth = stripeWidth,
                    alpha = scene.alpha,
                )
                x += stripeGap
            }
        }
    }
}

private fun DrawScope.drawSegment(scene: Scene, rangeIndex: Int, segment: ClosedFloatingPointRange<Float>) {
    val g = scene.g
    val track = scene.style.track
    val startFraction = scene.spec.fractionOf(segment.start)
    val endFraction = scene.spec.fractionOf(segment.endInclusive)
    var left = min(g.xAt(startFraction), g.xAt(endFraction))
    var right = max(g.xAt(startFraction), g.xAt(endFraction))
    if (scene.spec.mode == SliderMode.Single) {
        if (g.isRtl) right = g.trackEnd else left = g.trackStart
    }
    if (right - left <= 0f) return
    val highlight = if (track.highlightActiveRange) scene.rangePress(rangeIndex) else 0f
    val height = (track.activeHeight ?: track.height).toPx() * (1f + (HIGHLIGHT_SCALE - 1f) * highlight)
    val radius = track.cornerRadius?.toPx() ?: (height / 2f)
    val topLeft = Offset(left, g.centerY - height / 2f)
    val size = Size(right - left, height)
    val rangeColor = scene.rangeColors?.getOrNull(rangeIndex)
    val gradient = track.activeGradient
    when {
        rangeColor != null -> drawRoundRect(rangeColor, topLeft, size, CornerRadius(radius), alpha = scene.alpha)
        gradient != null && gradient.size >= 2 -> {
            val (x0, x1) = when (track.gradientSpan) {
                GradientSpan.Track -> g.xAt(0f) to g.xAt(1f)
                GradientSpan.ActiveRange -> g.xAt(startFraction) to g.xAt(endFraction)
            }
            val brush = Brush.horizontalGradient(smoothGradient(gradient), startX = x0, endX = if (x1 == x0) x0 + 1f else x1)
            drawRoundRect(brush, topLeft, size, CornerRadius(radius), alpha = scene.alpha)
        }
        else -> drawRoundRect(track.activeColor, topLeft, size, CornerRadius(radius), alpha = scene.alpha)
    }
    track.activeImage?.let { drawRangeImage(scene, it, topLeft, size, radius) }
}

private fun DrawScope.drawRangeImage(scene: Scene, image: Painter, topLeft: Offset, segment: Size, radius: Float) {
    val g = scene.g
    val clip = Path().apply {
        addRoundRect(RoundRect(Rect(topLeft, segment), CornerRadius(radius)))
    }
    clipPath(clip) {
        when (scene.style.track.activeImageMode) {
            TrackImageMode.Stretch -> translate(topLeft.x, topLeft.y) {
                with(image) { draw(segment, alpha = scene.alpha) }
            }
            TrackImageMode.Fill -> translate(g.trackStart, topLeft.y) {
                with(image) { draw(Size(g.trackWidth, segment.height), alpha = scene.alpha) }
            }
            TrackImageMode.Tile -> {
                val intrinsic = image.intrinsicSize
                val ratio = if (intrinsic.isSpecified && intrinsic.height > 0f) intrinsic.width / intrinsic.height else 1f
                val tile = (segment.height * ratio).coerceAtLeast(1f)
                var x = g.trackStart + ((topLeft.x - g.trackStart) / tile).toInt() * tile
                while (x < topLeft.x + segment.width) {
                    translate(x, topLeft.y) {
                        with(image) { draw(Size(tile, segment.height), alpha = scene.alpha) }
                    }
                    x += tile
                }
            }
        }
    }
}

private fun DrawScope.drawTicks(scene: Scene) {
    val ticks = scene.style.ticks
    if (!ticks.showTicks && !ticks.showLabels) return
    val tickValues = scene.spec.tickValues()
    if (tickValues.isEmpty()) return
    val formatter = ticks.labelFormatter ?: scene.style.valueFormatter
    tickValues.forEachIndexed { index, tick ->
        val x = scene.g.xAt(scene.spec.fractionOf(tick))
        val selected = scene.spec.isInSelection(tick, scene.values)
        if (ticks.showTicks) {
            val color = if (selected) ticks.activeColor else ticks.color
            drawCircle(color, ticks.size.toPx() / 2f, Offset(x, scene.g.centerY), scene.alpha)
        }
        if (ticks.showLabels && index % ticks.labelEvery == 0) {
            val text = ticks.labels?.getOrNull(index) ?: formatter.format(tick)
            val activeColor = ticks.activeLabelColor
            val textStyle = if (selected && activeColor != null) {
                ticks.labelTextStyle.copy(color = activeColor)
            } else {
                ticks.labelTextStyle
            }
            val layout = scene.measurer.measure(text, textStyle)
            if (scene.g.isVertical) {
                drawVerticalTickLabel(scene, x, layout)
            } else {
                val half = layout.size.width / 2f
                val cx = x.coerceIn(scene.g.contentStart + half, scene.g.contentEnd - half)
                drawText(layout, topLeft = Offset(cx - half, scene.g.tickLabelTop), alpha = scene.alpha)
            }
        }
    }
}

private fun DrawScope.drawMarkers(scene: Scene) {
    val markers = scene.spec.trackMarkers
    if (markers.isEmpty()) return
    val style = scene.style.markers
    val g = scene.g
    val width = style.width.toPx()
    val height = style.height.toPx()
    for (marker in markers) {
        val x = g.xAt(scene.spec.fractionOf(marker.value))
        drawRoundRect(
            color = marker.color?.let { Color(it) } ?: style.color,
            topLeft = Offset(x - width / 2f, g.centerY - height / 2f),
            size = Size(width, height),
            cornerRadius = CornerRadius(width / 2f),
            alpha = scene.alpha,
        )
    }
    var lastEnd = Float.NEGATIVE_INFINITY
    val ordered = if (g.isRtl) markers.asReversed() else markers
    for (marker in ordered) {
        val label = marker.label ?: continue
        val layout = scene.measurer.measure(label, style.labelTextStyle)
        val x = g.xAt(scene.spec.fractionOf(marker.value))
        if (g.isVertical) {
            val half = layout.size.height / 2f
            val along = x.coerceIn(g.contentStart + half, g.contentEnd - half)
            val pivot = Offset(along, g.markerLabelTop)
            upright(g, pivot) { drawText(layout, topLeft = Offset(pivot.x, pivot.y - half), alpha = scene.alpha) }
            continue
        }
        val half = layout.size.width / 2f
        val cx = x.coerceIn(g.contentStart + half, g.contentEnd - half)
        // Labels that would overlap the previous one are left out; the pin still shows.
        if (cx - half < lastEnd) continue
        drawText(layout, topLeft = Offset(cx - half, g.markerLabelTop), alpha = scene.alpha)
        lastEnd = cx + half + style.labelMargin.toPx()
    }
}

private fun DrawScope.drawRangeLabels(scene: Scene) {
    val style = scene.style.rangeLabel ?: return
    if (scene.spec.mode != SliderMode.Range) return
    val g = scene.g
    scene.visual.chunked(2).forEachIndexed { index, pair ->
        if (pair.size < 2) return@forEachIndexed
        val start = scene.values.getOrElse(index * 2) { pair[0] }
        val end = scene.values.getOrElse(index * 2 + 1) { pair[1] }
        val color = if (style.textStyle.color.isSpecified) style.textStyle.color else scene.rangeColors?.getOrNull(index) ?: scene.style.track.activeColor
        val layout = scene.measurer.measure(style.formatter.format(start, end), style.textStyle.copy(color = color))
        val x = (g.xAt(scene.spec.fractionOf(pair[0])) + g.xAt(scene.spec.fractionOf(pair[1]))) / 2f
        if (g.isVertical) {
            val half = layout.size.height / 2f
            val along = x.coerceIn(g.contentStart + half, g.contentEnd - half)
            val pivot = Offset(along, g.rangeLabelTop)
            upright(g, pivot) { drawText(layout, topLeft = Offset(pivot.x, pivot.y - half), alpha = scene.alpha) }
        } else {
            val half = layout.size.width / 2f
            val cx = x.coerceIn(g.contentStart + half, g.contentEnd - half)
            drawText(layout, topLeft = Offset(cx - half, g.rangeLabelTop), alpha = scene.alpha)
        }
    }
}

private inline fun DrawScope.upright(g: SliderGeometry, pivot: Offset, block: DrawScope.() -> Unit) {
    if (g.isVertical) rotate(90f, pivot) { block() } else block()
}

private fun DrawScope.drawVerticalTickLabel(scene: Scene, x: Float, layout: TextLayoutResult) {
    val g = scene.g
    val half = layout.size.height / 2f
    val along = x.coerceIn(g.contentStart + half, g.contentEnd - half)
    val above = scene.style.ticks.labelPosition == TickLabelPosition.Above
    val band = widestTickLabel(scene.style, scene.spec, scene.measurer)
    val pivot = Offset(along, if (above) g.tickLabelTop + band else g.tickLabelTop)
    upright(g, pivot) {
        val left = if (above) pivot.x - layout.size.width else pivot.x
        drawText(layout, topLeft = Offset(left, pivot.y - half), alpha = scene.alpha)
    }
}

private fun DrawScope.drawThumb(scene: Scene, index: Int, focused: Boolean) {
    val thumb = scene.style.thumb
    val cx = scene.thumbX(index)
    val cy = scene.g.centerY
    val press = scene.press.getOrElse(index) { 0f }
    val accent = scene.accent(index)
    val halo = max(press, if (focused) 1f else 0f)
    val haloRadius = thumb.haloRadius.toPx()
    if (halo > 0f && haloRadius > 0f && scene.enabled) {
        val haloColor = accent?.copy(alpha = 0.18f) ?: thumb.haloColor
        drawCircle(haloColor, haloRadius * (0.6f + 0.4f * halo), Offset(cx, cy), alpha = halo)
    }
    val scale = 1f + (thumb.pressedScale - 1f) * press
    val w = thumb.width.toPx() * scale
    val h = thumb.height.toPx() * scale

    val painter = thumb.painter
    if (painter != null) {
        upright(scene.g, Offset(cx, cy)) {
            translate(cx - w / 2f, cy - h / 2f) {
                with(painter) { draw(Size(w, h), alpha = scene.alpha) }
            }
        }
    } else {
        val elevation = thumb.elevation.toPx()
        val corner = thumb.cornerRadius.toPx() * scale
        val dropX = if (scene.g.isVertical) -elevation / 2f else 0f
        val dropY = if (scene.g.isVertical) 0f else elevation / 2f
        if (elevation > 0f && scene.enabled) {
            if (Build.VERSION.SDK_INT >= 28) {
                drawIntoCanvas { canvas ->
                    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = thumb.color.copy(alpha = scene.alpha).toArgb()
                        setShadowLayer(elevation, dropX, dropY, Color.Black.copy(alpha = 0.27f).toArgb())
                    }
                    canvas.nativeCanvas.drawPath(thumbPath(thumb.shape, cx, cy, w, h, corner).asAndroidPath(), paint)
                }
            } else {
                drawPath(thumbPath(thumb.shape, cx + dropX, cy + dropY, w, h, corner), Color.Black.copy(alpha = 0.16f * scene.alpha))
            }
        }
        drawThumbShape(thumb.shape, cx, cy, w, h, corner, thumb.color, 1f, Fill)
        thumb.imageFor(index)?.let { image ->
            upright(scene.g, Offset(cx, cy)) { drawCroppedPainter(image, thumbPath(thumb.shape, cx, cy, w, h, corner), cx, cy, w, h, scene.alpha) }
        }
        val strokeWidth = thumb.strokeWidth.toPx()
        val strokeColor = accent ?: thumb.strokeColor
        if (strokeWidth > 0f && strokeColor.alpha > 0f) {
            drawThumbShape(thumb.shape, cx, cy, w - strokeWidth, h - strokeWidth, corner, strokeColor, scene.alpha, Stroke(strokeWidth))
        }
    }
    if (thumb.imageFor(index) == null) thumb.iconFor(index)?.let { icon ->
        upright(scene.g, Offset(cx, cy)) {
            drawIcon(icon, cx, cy, thumb.iconSize.toPx() * scale, accent ?: thumb.iconTint, scene.alpha)
        }
    }
}

private fun DrawScope.drawIcon(icon: Painter, cx: Float, cy: Float, size: Float, tint: Color?, alpha: Float) {
    translate(cx - size / 2f, cy - size / 2f) {
        with(icon) { draw(Size(size, size), alpha = alpha, colorFilter = tint?.let { ColorFilter.tint(it) }) }
    }
}

private fun DrawScope.drawThumbShape(
    shape: ThumbShape,
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    corner: Float,
    color: Color,
    alpha: Float,
    drawStyle: DrawStyle,
) {
    when (shape) {
        ThumbShape.Circle -> drawCircle(color, min(w, h) / 2f, Offset(cx, cy), alpha, drawStyle)
        ThumbShape.RoundedRect -> drawRoundRect(
            color,
            Offset(cx - w / 2f, cy - h / 2f),
            Size(w, h),
            CornerRadius(min(corner, min(w, h) / 2f)),
            drawStyle,
            alpha,
        )
        ThumbShape.Diamond -> drawPath(thumbPath(shape, cx, cy, w, h, corner), color, alpha, drawStyle)
    }
}

private fun thumbPath(shape: ThumbShape, cx: Float, cy: Float, w: Float, h: Float, corner: Float): Path = Path().apply {
    when (shape) {
        ThumbShape.Circle -> addOval(Rect(Offset(cx, cy), min(w, h) / 2f))
        ThumbShape.RoundedRect -> addRoundRect(
            RoundRect(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f, CornerRadius(min(corner, min(w, h) / 2f))),
        )
        ThumbShape.Diamond -> {
            moveTo(cx, cy - h / 2f)
            lineTo(cx + w / 2f, cy)
            lineTo(cx, cy + h / 2f)
            lineTo(cx - w / 2f, cy)
            close()
        }
    }
}

private fun DrawScope.drawTooltips(scene: Scene) {
    val tooltip = scene.style.tooltip
    if (tooltip.mode == TooltipMode.Never) return
    if (scene.g.isVertical) {
        drawVerticalTooltips(scene)
        return
    }
    val indices = scene.visual.indices.toList()
    val groups = if (scene.spec.mode == SliderMode.Range || scene.spec.isIndependent) indices.chunked(2) else indices.map { listOf(it) }
    for (group in groups) {
        if (group.size == 2 && tooltip.merge && drawMergedIfOverlapping(scene, group[0], group[1])) continue
        for (index in group) {
            val progress = scene.tooltip.getOrElse(index) { 0f }
            if (progress <= 0f) continue
            val layout = scene.measurer.measure(scene.style.valueFormatter.format(scene.values[index]), tooltip.textStyle)
            drawBubble(scene, scene.thumbX(index), layout, scene.accent(index), progress)
        }
    }
}

private fun DrawScope.drawMergedIfOverlapping(scene: Scene, first: Int, second: Int): Boolean {
    val tooltip = scene.style.tooltip
    val format = scene.style.valueFormatter
    val padding = tooltip.paddingHorizontal.toPx()
    val minWidth = tooltip.minWidth.toPx()
    val firstText = format.format(scene.values[first])
    val secondText = format.format(scene.values[second])
    val firstWidth = max(scene.measurer.measure(firstText, tooltip.textStyle).size.width + padding * 2f, minWidth)
    val secondWidth = max(scene.measurer.measure(secondText, tooltip.textStyle).size.width + padding * 2f, minWidth)
    val firstX = scene.thumbX(first)
    val secondX = scene.thumbX(second)
    val firstLeft = SliderGeometry.placeBubble(firstX, firstWidth, scene.g.contentStart, scene.g.contentEnd)
    val secondLeft = SliderGeometry.placeBubble(secondX, secondWidth, scene.g.contentStart, scene.g.contentEnd)
    val overlap = if (firstX <= secondX) {
        firstLeft + firstWidth + tooltip.arrowSize.toPx() > secondLeft
    } else {
        secondLeft + secondWidth + tooltip.arrowSize.toPx() > firstLeft
    }
    if (!overlap) return false
    val progress = max(scene.tooltip.getOrElse(first) { 0f }, scene.tooltip.getOrElse(second) { 0f })
    val text = if (firstText == secondText) firstText else firstText + tooltip.rangeSeparator + secondText
    drawBubble(scene, (firstX + secondX) / 2f, scene.measurer.measure(text, tooltip.textStyle), scene.accent(first), progress)
    return true
}

private fun DrawScope.drawBubble(scene: Scene, anchorX: Float, layout: TextLayoutResult, accent: Color?, progress: Float) {
    if (progress <= 0f) return
    val tooltip = scene.style.tooltip
    val padH = tooltip.paddingHorizontal.toPx()
    val padV = tooltip.paddingVertical.toPx()
    val arrow = tooltip.arrowSize.toPx()
    val radius = tooltip.cornerRadius.toPx()
    val width = max(layout.size.width + padH * 2f, tooltip.minWidth.toPx())
    val bodyHeight = layout.size.height + padV * 2f
    val left = SliderGeometry.placeBubble(anchorX, width, scene.g.contentStart, scene.g.contentEnd)
    val bottom = scene.g.tooltipBottom
    val bodyBottom = bottom - arrow
    val fade = progress * scene.alpha
    val background = accent ?: tooltip.backgroundColor

    scale(0.6f + 0.4f * progress, pivot = Offset(anchorX, bottom)) {
        translate(top = (1f - progress) * arrow * 2f) {
            drawRoundRect(background, Offset(left, bodyBottom - bodyHeight), Size(width, bodyHeight), CornerRadius(radius), alpha = fade)
            if (arrow > 0f) {
                val arrowMin = left + radius + arrow
                val arrowMax = left + width - radius - arrow
                val arrowX = if (arrowMin < arrowMax) anchorX.coerceIn(arrowMin, arrowMax) else left + width / 2f
                val path = Path().apply {
                    moveTo(arrowX - arrow, bodyBottom - 0.5f)
                    lineTo(arrowX + arrow, bodyBottom - 0.5f)
                    lineTo(arrowX, bottom)
                    close()
                }
                drawPath(path, background, alpha = fade)
            }
            drawText(layout, topLeft = Offset(left + (width - layout.size.width) / 2f, bodyBottom - bodyHeight + padV), alpha = fade)
        }
    }
}

private fun DrawScope.drawVerticalTooltips(scene: Scene) {
    val tooltip = scene.style.tooltip
    val g = scene.g
    val bodyHeight = scene.measurer.measure("0", tooltip.textStyle).size.height + tooltip.paddingVertical.toPx() * 2f
    val slot = bodyHeight + tooltip.arrowSize.toPx()
    val centers = scene.visual.indices.map { scene.thumbX(it) }.toMutableList()
    if (scene.spec.mode == SliderMode.Range || scene.spec.isIndependent) {
        for (pair in scene.visual.indices.chunked(2)) {
            if (pair.size < 2) continue
            val (a, b) = SliderGeometry.separate(centers[pair[0]], centers[pair[1]], slot, g.contentStart, g.contentEnd)
            centers[pair[0]] = a
            centers[pair[1]] = b
        }
    }
    for (index in scene.visual.indices) {
        val progress = scene.tooltip.getOrElse(index) { 0f }
        if (progress <= 0f) continue
        val layout = scene.measurer.measure(scene.style.valueFormatter.format(scene.values[index]), tooltip.textStyle)
        val half = bodyHeight / 2f
        val center = centers[index].coerceIn(g.contentStart + half, g.contentEnd - half)
        drawSideBubble(scene, scene.thumbX(index), center, layout, bodyHeight, scene.accent(index), progress)
    }
}

private fun DrawScope.drawSideBubble(
    scene: Scene,
    anchor: Float,
    center: Float,
    layout: TextLayoutResult,
    bodyHeight: Float,
    accent: Color?,
    progress: Float,
) {
    val tooltip = scene.style.tooltip
    val arrow = tooltip.arrowSize.toPx()
    val radius = tooltip.cornerRadius.toPx()
    val width = max(layout.size.width + tooltip.paddingHorizontal.toPx() * 2f, tooltip.minWidth.toPx())
    val tip = Offset(anchor, scene.g.tooltipBottom)
    val fade = progress * scene.alpha
    val background = accent ?: tooltip.backgroundColor
    rotate(90f, tip) {
        scale(0.6f + 0.4f * progress, pivot = tip) {
            translate(left = (1f - progress) * arrow * 2f) {
                val right = tip.x - arrow
                val centerY = tip.y + (anchor - center)
                val top = centerY - bodyHeight / 2f
                drawRoundRect(background, Offset(right - width, top), Size(width, bodyHeight), CornerRadius(radius), alpha = fade)
                if (arrow > 0f) {
                    val arrowMin = top + radius + arrow
                    val arrowMax = top + bodyHeight - radius - arrow
                    val arrowY = if (arrowMin < arrowMax) tip.y.coerceIn(arrowMin, arrowMax) else centerY
                    val path = Path().apply {
                        moveTo(right - 0.5f, arrowY - arrow)
                        lineTo(right - 0.5f, arrowY + arrow)
                        lineTo(tip.x, tip.y)
                        close()
                    }
                    drawPath(path, background, alpha = fade)
                }
                drawText(
                    layout,
                    topLeft = Offset(right - width + (width - layout.size.width) / 2f, centerY - layout.size.height / 2f),
                    alpha = fade,
                )
            }
        }
    }
}
