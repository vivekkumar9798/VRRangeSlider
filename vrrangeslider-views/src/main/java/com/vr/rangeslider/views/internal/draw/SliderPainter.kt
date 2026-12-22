package com.vr.rangeslider.views.internal.draw

import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.os.Build
import com.vr.rangeslider.core.color.SmoothGradientCache
import com.vr.rangeslider.core.layout.Histogram
import com.vr.rangeslider.core.layout.SliderGeometry
import com.vr.rangeslider.core.layout.SliderMetrics
import com.vr.rangeslider.core.model.GradientSpan
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderOrientation
import com.vr.rangeslider.core.model.ThumbShape
import com.vr.rangeslider.core.model.TickLabelPosition
import com.vr.rangeslider.core.model.TooltipMode
import com.vr.rangeslider.core.model.TrackImageMode
import com.vr.rangeslider.views.VRRangeSlider
import kotlin.math.max
import kotlin.math.min

internal class SliderPainter(private val slider: VRRangeSlider) {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gradientCache = SmoothGradientCache()
    private val clipPath = Path()
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val rect = RectF()
    private val path = Path()

    fun metrics(): SliderMetrics = with(slider) {
        text.typeface = typeface
        val tooltipHeight = if (tooltipMode == TooltipMode.Never) {
            0f
        } else {
            text.textSize = tooltipTextSize
            if (isVertical) {
                widestTooltip() + tooltipArrowSize
            } else {
                textHeight() + tooltipPaddingVertical * 2f + tooltipArrowSize
            }
        }
        val labelHeight = if (showTickLabels && spec.tickValues().isNotEmpty()) {
            text.textSize = tickLabelTextSize
            if (isVertical) widestTickLabel() else textHeight()
        } else {
            0f
        }
        val markers = spec.trackMarkers
        val markerLabelHeight = if (markers.any { it.label != null }) {
            text.textSize = markerLabelTextSize
            if (isVertical) markers.maxOf { m -> m.label?.let(text::measureText) ?: 0f } else textHeight()
        } else {
            0f
        }
        val rangeLabelHeight = if (rangeLabelFormatter != null && spec.mode == SliderMode.Range) {
            text.textSize = rangeLabelTextSize
            if (isVertical) widestRangeLabel() else textHeight()
        } else {
            0f
        }
        val activeHeight = activeTrackHeight ?: trackHeight
        SliderMetrics(
            thumbWidth = thumbWidth,
            thumbHeight = thumbHeight,
            thumbPressedScale = thumbPressedScale,
            haloRadius = haloRadius,
            touchTargetSize = thumbTouchSize,
            trackHeight = max(trackHeight, activeHeight * if (highlightActiveRange) HIGHLIGHT_SCALE else 1f),
            tooltipHeight = tooltipHeight,
            tooltipMargin = tooltipMargin,
            tickLabelHeight = labelHeight,
            tickLabelMargin = tickLabelMargin,
            tickLabelPosition = tickLabelPosition,
            histogramHeight = if (histogram.isNotEmpty()) histogramHeight else 0f,
            histogramMargin = histogramMargin,
            tooltipOverHistogram = isTooltipOverHistogram,
            markerLabelHeight = markerLabelHeight,
            markerLabelMargin = if (markerLabelHeight > 0f) markerLabelMargin else 0f,
            markerReach = if (markers.isNotEmpty()) markerHeight / 2f else 0f,
            rangeLabelHeight = rangeLabelHeight,
            rangeLabelMargin = if (rangeLabelHeight > 0f) rangeLabelMargin else 0f,
        )
    }

    private fun VRRangeSlider.widestTooltip(): Float {
        val samples = buildList {
            add(spec.valueFrom)
            add(spec.valueTo)
            add((spec.valueFrom + spec.valueTo) / 2f)
            addAll(spec.tickValues())
        }
        return samples.maxOf { bubbleWidth(valueFormatter.format(it)) }
    }

    private fun VRRangeSlider.widestRangeLabel(): Float {
        val formatter = rangeLabelFormatter ?: return 0f
        return maxOf(text.measureText(formatter.format(spec.valueFrom, spec.valueTo)), text.measureText(formatter.format(0f, 0f)))
    }

    private fun VRRangeSlider.widestTickLabel(): Float {
        val formatter = tickLabelFormatter ?: valueFormatter
        val ticks = spec.tickValues()
        return ticks.indices
            .filter { it % tickLabelEvery == 0 }
            .maxOfOrNull { text.measureText(tickLabels?.getOrNull(it) ?: formatter.format(ticks[it])) } ?: 0f
    }

    private val VRRangeSlider.isVertical: Boolean get() = orientation == SliderOrientation.Vertical

    private inline fun upright(canvas: Canvas, g: SliderGeometry, px: Float, py: Float, block: () -> Unit) {
        if (!g.isVertical) {
            block()
            return
        }
        canvas.save()
        canvas.rotate(90f, px, py)
        block()
        canvas.restore()
    }

    fun draw(canvas: Canvas, g: SliderGeometry) = with(slider) {
        text.typeface = typeface
        val alpha = if (isEnabled) 1f else DISABLED_ALPHA
        drawHistogram(canvas, g, alpha)
        drawInactiveTrack(canvas, g, alpha)
        val segments = spec.activeSegments(visual)
        segments.forEachIndexed { index, segment -> drawSegment(canvas, g, index, segment, alpha) }
        drawBlockedZones(canvas, g, alpha)
        drawTicks(canvas, g, alpha)
        drawMarkers(canvas, g, alpha)
        drawRangeLabels(canvas, g, alpha)
        for (thumb in thumbIndices) drawThumb(canvas, thumb, g, alpha)
        drawTooltips(canvas, g, alpha)
    }

    private fun VRRangeSlider.drawHistogram(canvas: Canvas, g: SliderGeometry, alpha: Float) {
        val data = histogram
        if (data.isEmpty()) return
        val count = data.size
        val max = data.max()
        fill.shader = null
        for (index in 0 until count) {
            val level = Histogram.level(data, index, max)
            if (level <= 0f) continue
            val a = g.xAt(Histogram.barStart(index, count))
            val b = g.xAt(Histogram.barEnd(index, count))
            val left = min(a, b) + histogramBarSpacing / 2f
            val right = max(a, b) - histogramBarSpacing / 2f
            if (right <= left) continue
            val selected = Histogram.isSelected(spec, visual, index, count)
            fill.color = fade(if (selected) histogramActiveColor else histogramColor, alpha)
            rect.set(left, g.histogramBottom - g.histogramHeight * level, right, g.histogramBottom)
            val radius = min(histogramCornerRadius, (right - left) / 2f)
            canvas.drawRoundRect(rect, radius, radius, fill)
        }
    }

    /** Blocked zones: a tinted band with diagonal stripes, so they read as "not available" without color alone. */
    private fun VRRangeSlider.drawBlockedZones(canvas: Canvas, g: SliderGeometry, alpha: Float) {
        val zones = spec.blockedZones
        if (zones.isEmpty()) return
        val height = max(trackHeight, activeTrackHeight ?: trackHeight)
        val radius = if (trackCornerRadius >= 0f) trackCornerRadius else height / 2f
        val top = g.centerY - height / 2f
        val gap = max(height * 0.9f, 4f)
        fill.shader = null
        stroke.shader = null
        stroke.strokeWidth = max(height * 0.25f, 1.5f)
        stroke.strokeCap = Paint.Cap.BUTT
        stroke.color = fade(blockedStripeColor, alpha)
        fill.color = fade(blockedColor, alpha)
        for (zone in zones) {
            val a = g.xAt(spec.fractionOf(zone.start))
            val b = g.xAt(spec.fractionOf(zone.endInclusive))
            val left = min(a, b)
            val width = max(max(a, b) - left, height)
            rect.set(left, top, left + width, top + height)
            val r = min(radius, width / 2f)
            canvas.drawRoundRect(rect, r, r, fill)
            path.reset()
            path.addRoundRect(rect, r, r, Path.Direction.CW)
            canvas.save()
            canvas.clipPath(path)
            var x = left - height
            while (x < left + width + height) {
                canvas.drawLine(x, top + height, x + height, top, stroke)
                x += gap
            }
            canvas.restore()
        }
    }

    private fun VRRangeSlider.drawInactiveTrack(canvas: Canvas, g: SliderGeometry, alpha: Float) {
        val radius = if (trackCornerRadius < 0f) trackHeight / 2f else trackCornerRadius
        fill.shader = null
        fill.color = fade(trackColor, alpha)
        rect.set(g.trackStart, g.centerY - trackHeight / 2f, g.trackEnd, g.centerY + trackHeight / 2f)
        canvas.drawRoundRect(rect, radius, radius, fill)
    }

    private fun VRRangeSlider.drawSegment(
        canvas: Canvas,
        g: SliderGeometry,
        rangeIndex: Int,
        segment: ClosedFloatingPointRange<Float>,
        alpha: Float,
    ) {
        val startFraction = spec.fractionOf(segment.start)
        val endFraction = spec.fractionOf(segment.endInclusive)
        var left = min(g.xAt(startFraction), g.xAt(endFraction))
        var right = max(g.xAt(startFraction), g.xAt(endFraction))
        if (spec.mode == SliderMode.Single) {
            if (g.isRtl) right = g.trackEnd else left = g.trackStart
        }
        if (right - left <= 0f) return
        val press = rangePress(rangeIndex)
        val baseHeight = activeTrackHeight ?: trackHeight
        val height = baseHeight * (1f + (HIGHLIGHT_SCALE - 1f) * press * if (highlightActiveRange) 1f else 0f)
        val radius = if (trackCornerRadius < 0f) height / 2f else trackCornerRadius
        val gradient = activeTrackGradient
        val rangeColor = rangeColor(rangeIndex, segment.start, segment.endInclusive)
        fill.shader = null
        when {
            rangeColor != null -> fill.color = fade(rangeColor, alpha)
            gradient != null && gradient.size >= 2 -> {
                val (x0, x1) = when (gradientSpan) {
                    GradientSpan.Track -> g.xAt(0f) to g.xAt(1f)
                    GradientSpan.ActiveRange -> g.xAt(startFraction) to g.xAt(endFraction)
                }
                val smooth = gradientCache.of(gradient)
                val colors = IntArray(smooth.size) { fade(smooth[it], alpha) }
                fill.color = Color.BLACK
                val end = if (x1 == x0) x0 + 1f else x1
                fill.shader = LinearGradient(x0, 0f, end, 0f, colors, null, Shader.TileMode.CLAMP)
            }
            else -> fill.color = fade(activeTrackColor, alpha)
        }
        rect.set(left, g.centerY - height / 2f, right, g.centerY + height / 2f)
        canvas.drawRoundRect(rect, radius, radius, fill)
        fill.shader = null
        activeTrackImage?.let { drawRangeImage(canvas, g, it, radius, alpha) }
    }

    private fun VRRangeSlider.drawRangeImage(canvas: Canvas, g: SliderGeometry, image: Drawable, radius: Float, alpha: Float) {
        val top = rect.top
        val bottom = rect.bottom
        val height = bottom - top
        canvas.save()
        path.reset()
        path.addRoundRect(rect, radius, radius, Path.Direction.CW)
        canvas.clipPath(path)
        image.alpha = (255 * alpha).toInt()
        when (activeTrackImageMode) {
            TrackImageMode.Stretch -> {
                image.setBounds(rect.left.toInt(), top.toInt(), rect.right.toInt(), bottom.toInt())
                image.draw(canvas)
            }
            TrackImageMode.Fill -> {
                image.setBounds(g.trackStart.toInt(), top.toInt(), g.trackEnd.toInt(), bottom.toInt())
                image.draw(canvas)
            }
            TrackImageMode.Tile -> {
                val ratio = if (image.intrinsicWidth > 0 && image.intrinsicHeight > 0) {
                    image.intrinsicWidth.toFloat() / image.intrinsicHeight
                } else {
                    1f
                }
                val tile = (height * ratio).coerceAtLeast(1f)
                var x = g.trackStart + ((rect.left - g.trackStart) / tile).toInt() * tile
                while (x < rect.right) {
                    image.setBounds(x.toInt(), top.toInt(), (x + tile).toInt(), bottom.toInt())
                    image.draw(canvas)
                    x += tile
                }
            }
        }
        canvas.restore()
    }

    private fun VRRangeSlider.rangePress(rangeIndex: Int): Float {
        if (spec.isSingleThumb) return pressProgress.getOrElse(0) { 0f }
        return max(pressProgress.getOrElse(rangeIndex * 2) { 0f }, pressProgress.getOrElse(rangeIndex * 2 + 1) { 0f })
    }

    private fun VRRangeSlider.drawTicks(canvas: Canvas, g: SliderGeometry, alpha: Float) {
        if (!showTicks && !showTickLabels) return
        val ticks = spec.tickValues()
        if (ticks.isEmpty()) return
        val labels = tickLabels
        val formatter = tickLabelFormatter ?: valueFormatter
        text.textSize = tickLabelTextSize
        val baselineOffset = -text.fontMetrics.ascent
        ticks.forEachIndexed { index, tick ->
            val x = g.xAt(spec.fractionOf(tick))
            val selected = spec.isInSelection(tick, values)
            if (showTicks) {
                fill.color = fade(if (selected) activeTickColor else tickColor, alpha)
                canvas.drawCircle(x, g.centerY, tickSize / 2f, fill)
            }
            if (showTickLabels && index % tickLabelEvery == 0) {
                val label = labels?.getOrNull(index) ?: formatter.format(tick)
                text.color = fade(if (selected) activeTickLabelColor else tickLabelColor, alpha)
                if (g.isVertical) {
                    drawVerticalTickLabel(canvas, g, x, label)
                } else {
                    val half = text.measureText(label) / 2f
                    val cx = x.coerceIn(g.contentStart + half, g.contentEnd - half)
                    canvas.drawText(label, cx, g.tickLabelTop + baselineOffset, text)
                }
            }
        }
    }

    private fun VRRangeSlider.drawMarkers(canvas: Canvas, g: SliderGeometry, alpha: Float) {
        val markers = spec.trackMarkers
        if (markers.isEmpty()) return
        val half = markerWidth / 2f
        for (marker in markers) {
            val x = g.xAt(spec.fractionOf(marker.value))
            fill.color = fade(marker.color ?: markerColor, alpha)
            rect.set(x - half, g.centerY - markerHeight / 2f, x + half, g.centerY + markerHeight / 2f)
            canvas.drawRoundRect(rect, half, half, fill)
        }
        text.textSize = markerLabelTextSize
        text.color = fade(markerLabelColor, alpha)
        val baselineOffset = -text.fontMetrics.ascent
        val fm = text.fontMetrics
        var lastEnd = Float.NEGATIVE_INFINITY
        val ordered = if (g.isRtl) markers.asReversed() else markers
        for (marker in ordered) {
            val label = marker.label ?: continue
            val x = g.xAt(spec.fractionOf(marker.value))
            if (g.isVertical) {
                val along = x.coerceIn(g.contentStart + textHeight() / 2f, g.contentEnd - textHeight() / 2f)
                text.textAlign = Paint.Align.LEFT
                upright(canvas, g, along, g.markerLabelTop) {
                    canvas.drawText(label, along, g.markerLabelTop - (fm.ascent + fm.descent) / 2f, text)
                }
                text.textAlign = Paint.Align.CENTER
                continue
            }
            val width = text.measureText(label)
            val cx = x.coerceIn(g.contentStart + width / 2f, g.contentEnd - width / 2f)
            // Labels that would overlap the previous one are left out; the pin still shows.
            if (cx - width / 2f < lastEnd) continue
            canvas.drawText(label, cx, g.markerLabelTop + baselineOffset, text)
            lastEnd = cx + width / 2f + markerLabelMargin
        }
    }

    private fun VRRangeSlider.drawRangeLabels(canvas: Canvas, g: SliderGeometry, alpha: Float) {
        val formatter = rangeLabelFormatter ?: return
        if (spec.mode != SliderMode.Range) return
        text.textSize = rangeLabelTextSize
        val fm = text.fontMetrics
        val shownValues = values
        visual.chunked(2).forEachIndexed { index, pair ->
            if (pair.size < 2) return@forEachIndexed
            val label = formatter.format(shownValues.getOrElse(index * 2) { pair[0] }, shownValues.getOrElse(index * 2 + 1) { pair[1] })
            val x = (g.xAt(spec.fractionOf(pair[0])) + g.xAt(spec.fractionOf(pair[1]))) / 2f
            text.color = fade(if (rangeLabelColor != 0) rangeLabelColor else rangeColor(index, pair[0], pair[1]) ?: activeTrackColor, alpha)
            if (g.isVertical) {
                val along = x.coerceIn(g.contentStart + textHeight() / 2f, g.contentEnd - textHeight() / 2f)
                text.textAlign = Paint.Align.LEFT
                upright(canvas, g, along, g.rangeLabelTop) {
                    canvas.drawText(label, along, g.rangeLabelTop - (fm.ascent + fm.descent) / 2f, text)
                }
                text.textAlign = Paint.Align.CENTER
            } else {
                val half = text.measureText(label) / 2f
                val cx = x.coerceIn(g.contentStart + half, g.contentEnd - half)
                canvas.drawText(label, cx, g.rangeLabelTop - fm.ascent, text)
            }
        }
    }

    private fun VRRangeSlider.drawVerticalTickLabel(canvas: Canvas, g: SliderGeometry, x: Float, label: String) {
        val half = textHeight() / 2f
        val along = x.coerceIn(g.contentStart + half, g.contentEnd - half)
        val above = tickLabelPosition == TickLabelPosition.Above
        val pivot = if (above) g.tickLabelTop + widestTickLabel() else g.tickLabelTop
        val fm = text.fontMetrics
        text.textAlign = if (above) Paint.Align.RIGHT else Paint.Align.LEFT
        upright(canvas, g, along, pivot) {
            canvas.drawText(label, along, pivot - (fm.ascent + fm.descent) / 2f, text)
        }
        text.textAlign = Paint.Align.CENTER
    }

    private fun VRRangeSlider.thumbAccent(index: Int): Int? {
        if ((!tintThumbsWithRangeColor && !spec.isIndependent) || rangeColors == null) return null
        val span = spec.accentSpan(index, visual) ?: return null
        return rangeColor(spec.rangeIndexOf(index), span.start, span.endInclusive)
    }

    private fun VRRangeSlider.drawThumb(canvas: Canvas, index: Int, g: SliderGeometry, alpha: Float) {
        val cx = thumbX(index)
        val cy = g.centerY
        val press = pressProgress.getOrElse(index) { 0f }
        val focused = isFocused && keyboardFocusedThumb() == index
        val accent = thumbAccent(index)
        val haloAmount = max(press, if (focused) 1f else 0f)
        if (haloAmount > 0f && haloRadius > 0f && isEnabled) {
            val halo = accent?.let { withAlpha(it, 0.18f) } ?: haloColor
            fill.color = fade(halo, haloAmount)
            canvas.drawCircle(cx, cy, haloRadius * (0.6f + 0.4f * haloAmount), fill)
        }

        val scale = 1f + (thumbPressedScale - 1f) * press
        val w = thumbWidth * scale
        val h = thumbHeight * scale

        val drawable = thumbDrawable
        if (drawable != null) {
            val pressedState = if (press > 0.5f) android.R.attr.state_pressed else -android.R.attr.state_pressed
            val enabledState = if (isEnabled) android.R.attr.state_enabled else -android.R.attr.state_enabled
            val focusedState = if (focused) android.R.attr.state_focused else -android.R.attr.state_focused
            drawable.state = intArrayOf(pressedState, enabledState, focusedState)
            drawable.setBounds((cx - w / 2f).toInt(), (cy - h / 2f).toInt(), (cx + w / 2f).toInt(), (cy + h / 2f).toInt())
            drawable.alpha = (255 * alpha).toInt()
            upright(canvas, g, cx, cy) { drawable.draw(canvas) }
        } else {
            if (thumbElevation > 0f && isEnabled) {
                if (Build.VERSION.SDK_INT >= 28) {
                    val dx = if (g.isVertical) -thumbElevation / 2f else 0f
                    val dy = if (g.isVertical) 0f else thumbElevation / 2f
                    fill.setShadowLayer(thumbElevation, dx, dy, Color.argb(70, 0, 0, 0))
                    fill.color = fade(thumbColor, alpha)
                    drawShape(canvas, cx, cy, w, h, scale, fill)
                    fill.clearShadowLayer()
                } else {
                    fill.color = Color.argb(40, 0, 0, 0)
                    val drop = thumbElevation / 2f
                    drawShape(canvas, if (g.isVertical) cx - drop else cx, if (g.isVertical) cy else cy + drop, w, h, scale, fill)
                }
            }
            fill.color = thumbColor
            drawShape(canvas, cx, cy, w, h, scale, fill)
            imageFor(index)?.let { image ->
                upright(canvas, g, cx, cy) { drawCroppedImage(canvas, image, shapePath(cx, cy, w, h, scale), cx, cy, w, h, alpha) }
            }
            val strokeColor = accent ?: thumbStrokeColor
            if (thumbStrokeWidth > 0f && Color.alpha(strokeColor) > 0) {
                stroke.color = fade(strokeColor, alpha)
                stroke.strokeWidth = thumbStrokeWidth
                val inset = thumbStrokeWidth / 2f
                drawShape(canvas, cx, cy, w - inset * 2f, h - inset * 2f, scale, stroke)
            }
        }
        if (imageFor(index) == null) iconFor(index)?.let { icon ->
            upright(canvas, g, cx, cy) { drawIcon(canvas, icon, cx, cy, thumbIconSize * scale, accent ?: thumbIconTint, alpha) }
        }
    }

    private fun VRRangeSlider.shapePath(cx: Float, cy: Float, w: Float, h: Float, scale: Float): Path = clipPath.apply {
        reset()
        when (thumbShape) {
            ThumbShape.Circle -> addCircle(cx, cy, min(w, h) / 2f, Path.Direction.CW)
            ThumbShape.RoundedRect -> {
                val r = min(thumbCornerRadius * scale, min(w, h) / 2f)
                addRoundRect(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f, r, r, Path.Direction.CW)
            }
            ThumbShape.Diamond -> {
                moveTo(cx, cy - h / 2f)
                lineTo(cx + w / 2f, cy)
                lineTo(cx, cy + h / 2f)
                lineTo(cx - w / 2f, cy)
                close()
            }
        }
    }

    private fun drawIcon(canvas: Canvas, icon: Drawable, cx: Float, cy: Float, size: Float, tint: Int?, alpha: Float) {
        val half = size / 2f
        icon.setBounds((cx - half).toInt(), (cy - half).toInt(), (cx + half).toInt(), (cy + half).toInt())
        icon.colorFilter = tint?.let {
            if (Build.VERSION.SDK_INT >= 29) {
                BlendModeColorFilter(it, BlendMode.SRC_IN)
            } else {
                PorterDuffColorFilter(it, PorterDuff.Mode.SRC_IN)
            }
        }
        icon.alpha = (255 * alpha).toInt()
        icon.draw(canvas)
    }

    private fun VRRangeSlider.drawShape(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
        scale: Float,
        paint: Paint,
    ) {
        when (thumbShape) {
            ThumbShape.Circle -> canvas.drawCircle(cx, cy, min(w, h) / 2f, paint)
            ThumbShape.RoundedRect -> {
                rect.set(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
                val r = min(thumbCornerRadius * scale, min(w, h) / 2f)
                canvas.drawRoundRect(rect, r, r, paint)
            }
            ThumbShape.Diamond -> {
                path.reset()
                path.moveTo(cx, cy - h / 2f)
                path.lineTo(cx + w / 2f, cy)
                path.lineTo(cx, cy + h / 2f)
                path.lineTo(cx - w / 2f, cy)
                path.close()
                canvas.drawPath(path, paint)
            }
        }
    }

    private fun VRRangeSlider.drawTooltips(canvas: Canvas, g: SliderGeometry, alpha: Float) {
        if (tooltipMode == TooltipMode.Never) return
        text.textSize = tooltipTextSize
        val minX = g.contentStart
        val maxX = g.contentEnd
        if (g.isVertical) {
            drawVerticalTooltips(canvas, g, alpha, minX, maxX)
            return
        }
        val groups = if (spec.mode == SliderMode.Range || spec.isIndependent) thumbIndices.chunked(2) else thumbIndices.map { listOf(it) }
        for (group in groups) {
            if (group.size == 2 && mergeTooltips && drawMergedIfOverlapping(canvas, g, group[0], group[1], alpha, minX, maxX)) {
                continue
            }
            for (thumb in group) {
                val progress = tooltipProgress.getOrElse(thumb) { 0f }
                if (progress <= 0f) continue
                val label = valueFormatter.format(values[thumb])
                drawBubble(canvas, g, thumbX(thumb), label, thumbAccent(thumb), progress * alpha, progress, minX, maxX)
            }
        }
    }

    private fun VRRangeSlider.drawMergedIfOverlapping(
        canvas: Canvas,
        g: SliderGeometry,
        first: Int,
        second: Int,
        alpha: Float,
        minX: Float,
        maxX: Float,
    ): Boolean {
        val firstText = valueFormatter.format(values[first])
        val secondText = valueFormatter.format(values[second])
        val firstX = thumbX(first)
        val secondX = thumbX(second)
        val firstWidth = bubbleWidth(firstText)
        val secondWidth = bubbleWidth(secondText)
        val firstLeft = SliderGeometry.placeBubble(firstX, firstWidth, minX, maxX)
        val secondLeft = SliderGeometry.placeBubble(secondX, secondWidth, minX, maxX)
        val overlap = if (firstX <= secondX) {
            firstLeft + firstWidth + tooltipArrowSize > secondLeft
        } else {
            secondLeft + secondWidth + tooltipArrowSize > firstLeft
        }
        if (!overlap) return false
        val progress = max(tooltipProgress.getOrElse(first) { 0f }, tooltipProgress.getOrElse(second) { 0f })
        val merged = if (firstText == secondText) firstText else firstText + rangeSeparator + secondText
        drawBubble(canvas, g, (firstX + secondX) / 2f, merged, thumbAccent(first), progress * alpha, progress, minX, maxX)
        return true
    }

    private fun VRRangeSlider.drawVerticalTooltips(canvas: Canvas, g: SliderGeometry, alpha: Float, minX: Float, maxX: Float) {
        val bodyHeight = textHeight() + tooltipPaddingVertical * 2f
        val slot = bodyHeight + tooltipArrowSize
        val centers = thumbIndices.map { thumbX(it) }.toMutableList()
        if (spec.mode == SliderMode.Range || spec.isIndependent) {
            for (pair in thumbIndices.chunked(2)) {
                if (pair.size < 2) continue
                val (a, b) = SliderGeometry.separate(centers[pair[0]], centers[pair[1]], slot, minX, maxX)
                centers[pair[0]] = a
                centers[pair[1]] = b
            }
        }
        for (thumb in thumbIndices) {
            val progress = tooltipProgress.getOrElse(thumb) { 0f }
            if (progress <= 0f) continue
            val label = valueFormatter.format(values[thumb])
            val half = bodyHeight / 2f
            val center = centers[thumb].coerceIn(minX + half, maxX - half)
            drawSideBubble(canvas, g, thumbX(thumb), center, label, thumbAccent(thumb), progress * alpha, progress)
        }
    }

    private fun VRRangeSlider.drawSideBubble(
        canvas: Canvas,
        g: SliderGeometry,
        anchor: Float,
        center: Float,
        label: String,
        accent: Int?,
        alpha: Float,
        progress: Float,
    ) {
        val bubbleWidth = bubbleWidth(label)
        val bodyHeight = textHeight() + tooltipPaddingVertical * 2f
        val px = anchor
        val py = g.tooltipBottom
        canvas.save()
        canvas.rotate(90f, px, py)
        val scale = 0.6f + 0.4f * progress
        canvas.scale(scale, scale, px, py)
        canvas.translate((1f - progress) * tooltipArrowSize * 2f, 0f)
        val right = px - tooltipArrowSize
        val centerY = py + (anchor - center)
        fill.color = fade(accent ?: tooltipBackgroundColor, alpha)
        rect.set(right - bubbleWidth, centerY - bodyHeight / 2f, right, centerY + bodyHeight / 2f)
        canvas.drawRoundRect(rect, tooltipCornerRadius, tooltipCornerRadius, fill)
        if (tooltipArrowSize > 0f) {
            val arrowMin = rect.top + tooltipCornerRadius + tooltipArrowSize
            val arrowMax = rect.bottom - tooltipCornerRadius - tooltipArrowSize
            val arrowY = if (arrowMin < arrowMax) py.coerceIn(arrowMin, arrowMax) else rect.centerY()
            path.reset()
            path.moveTo(right - 0.5f, arrowY - tooltipArrowSize)
            path.lineTo(right - 0.5f, arrowY + tooltipArrowSize)
            path.lineTo(px, py)
            path.close()
            canvas.drawPath(path, fill)
        }
        text.color = fade(tooltipTextColor, alpha)
        val fm = text.fontMetrics
        canvas.drawText(label, rect.centerX(), rect.centerY() - (fm.ascent + fm.descent) / 2f, text)
        canvas.restore()
    }

    private fun VRRangeSlider.bubbleWidth(label: String): Float =
        max(text.measureText(label) + tooltipPaddingHorizontal * 2f, tooltipMinWidth)

    private fun VRRangeSlider.drawBubble(
        canvas: Canvas,
        g: SliderGeometry,
        anchorX: Float,
        label: String,
        accent: Int?,
        alpha: Float,
        progress: Float,
        minX: Float,
        maxX: Float,
    ) {
        if (progress <= 0f) return
        val bubbleWidth = bubbleWidth(label)
        val bodyHeight = textHeight() + tooltipPaddingVertical * 2f
        val left = SliderGeometry.placeBubble(anchorX, bubbleWidth, minX, maxX)
        val bottom = g.tooltipBottom
        val bodyBottom = bottom - tooltipArrowSize

        canvas.save()
        val scale = 0.6f + 0.4f * progress
        canvas.scale(scale, scale, anchorX, bottom)
        canvas.translate(0f, (1f - progress) * tooltipArrowSize * 2f)
        fill.color = fade(accent ?: tooltipBackgroundColor, alpha)
        rect.set(left, bodyBottom - bodyHeight, left + bubbleWidth, bodyBottom)
        canvas.drawRoundRect(rect, tooltipCornerRadius, tooltipCornerRadius, fill)
        if (tooltipArrowSize > 0f) {
            val arrowMin = left + tooltipCornerRadius + tooltipArrowSize
            val arrowMax = left + bubbleWidth - tooltipCornerRadius - tooltipArrowSize
            val arrowX = if (arrowMin < arrowMax) anchorX.coerceIn(arrowMin, arrowMax) else rect.centerX()
            path.reset()
            path.moveTo(arrowX - tooltipArrowSize, bodyBottom - 0.5f)
            path.lineTo(arrowX + tooltipArrowSize, bodyBottom - 0.5f)
            path.lineTo(arrowX, bottom)
            path.close()
            canvas.drawPath(path, fill)
        }
        text.color = fade(tooltipTextColor, alpha)
        val fm = text.fontMetrics
        val baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f
        canvas.drawText(label, rect.centerX(), baseline, text)
        canvas.restore()
    }

    private fun textHeight(): Float = text.fontMetrics.let { it.descent - it.ascent }

    private fun withAlpha(color: Int, alpha: Float): Int =
        Color.argb((Color.alpha(color) * alpha).toInt(), Color.red(color), Color.green(color), Color.blue(color))

    private fun fade(color: Int, alpha: Float): Int = if (alpha >= 1f) color else withAlpha(color, alpha)

    private companion object {
        const val DISABLED_ALPHA = 0.38f
        const val HIGHLIGHT_SCALE = 1.35f
    }
}
