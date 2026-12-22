package com.vr.rangeslider.views.internal.draw

import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.SweepGradient
import android.os.Build
import com.vr.rangeslider.core.color.SmoothGradientCache
import com.vr.rangeslider.core.layout.CircularGeometry
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.views.VRCircularRangeSlider
import kotlin.math.max

internal class CircularPainter(private val slider: VRCircularRangeSlider) {

    private val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val oval = RectF()
    private val gradientMatrix = Matrix()
    private val gradientCache = SmoothGradientCache()
    private val clipPath = Path()

    fun draw(canvas: Canvas, g: CircularGeometry) = with(slider) {
        val alpha = if (isEnabled) 1f else DISABLED_ALPHA
        oval.set(g.centerX - g.radius, g.centerY - g.radius, g.centerX + g.radius, g.centerY + g.radius)
        arc.shader = null
        arc.strokeWidth = trackWidth
        arc.color = fade(trackColor, alpha)
        canvas.drawArc(oval, g.startAngle, g.signedSweep, false, arc)
        spec.activeSegments(visual).forEachIndexed { index, segment -> drawSegment(canvas, g, index, segment, alpha) }
        drawTicks(canvas, g, alpha)
        drawMarkers(canvas, g, alpha)
        for (index in thumbIndices) drawThumb(canvas, g, index, alpha)
        if (showCenterLabel) drawCenter(canvas, g, alpha)
    }

    private fun VRCircularRangeSlider.rangeAccent(rangeIndex: Int): Int? {
        val provider = rangeColors ?: return null
        val segment = spec.activeSegments(visual).getOrNull(rangeIndex) ?: return null
        return provider.colorFor(rangeIndex, spec.fractionOf(segment.start), spec.fractionOf(segment.endInclusive))
    }

    private fun VRCircularRangeSlider.thumbAccent(index: Int): Int? {
        if (!tintThumbsWithRangeColor && !spec.isIndependent) return null
        val provider = rangeColors ?: return null
        val span = spec.accentSpan(index, visual) ?: return null
        return provider.colorFor(spec.rangeIndexOf(index), spec.fractionOf(span.start), spec.fractionOf(span.endInclusive))
    }

    private fun VRCircularRangeSlider.rangePress(rangeIndex: Int): Float =
        if (spec.isSingleThumb) {
            pressProgress.getOrElse(0) { 0f }
        } else {
            max(pressProgress.getOrElse(rangeIndex * 2) { 0f }, pressProgress.getOrElse(rangeIndex * 2 + 1) { 0f })
        }

    private fun VRCircularRangeSlider.drawSegment(
        canvas: Canvas,
        g: CircularGeometry,
        rangeIndex: Int,
        segment: ClosedFloatingPointRange<Float>,
        alpha: Float,
    ) {
        var from = spec.fractionOf(segment.start)
        val to = spec.fractionOf(segment.endInclusive)
        if (spec.mode == SliderMode.Single) from = 0f
        val sweep = (to - from) * g.sweepAngle
        if (sweep <= 0f) return
        val press = if (highlightActiveRange) rangePress(rangeIndex) else 0f
        arc.strokeWidth = trackWidth * (1f + (VRCircularRangeSlider.HIGHLIGHT_SCALE - 1f) * press)
        val accent = rangeAccent(rangeIndex)
        val gradient = activeTrackGradient
        arc.shader = null
        when {
            accent != null -> arc.color = fade(accent, alpha)
            gradient != null && gradient.size >= 2 -> {
                val span = g.sweepAngle / CircularGeometry.FULL_CIRCLE
                val smooth = gradientCache.of(gradient)
                val positions = FloatArray(smooth.size) { it / (smooth.size - 1f) * span }
                val colors = IntArray(smooth.size) { fade(smooth[it], alpha) }
                arc.color = Color.BLACK
                arc.shader = SweepGradient(g.centerX, g.centerY, colors, positions).also {
                    gradientMatrix.setScale(1f, g.directionSign, g.centerX, g.centerY)
                    gradientMatrix.postRotate(g.startAngle, g.centerX, g.centerY)
                    it.setLocalMatrix(gradientMatrix)
                }
            }
            else -> arc.color = fade(activeTrackColor, alpha)
        }
        canvas.drawArc(oval, g.angleAt(from), sweep * g.directionSign, false, arc)
        arc.shader = null
    }

    private fun VRCircularRangeSlider.drawTicks(canvas: Canvas, g: CircularGeometry, alpha: Float) {
        if (!showTicks) return
        for (tick in spec.tickValues()) {
            val fraction = spec.fractionOf(tick)
            val selected = spec.isInSelection(tick, values)
            fill.color = fade(if (selected) activeTickColor else tickColor, alpha)
            canvas.drawCircle(g.xAt(fraction), g.yAt(fraction), tickSize / 2f, fill)
        }
    }

    private fun VRCircularRangeSlider.drawMarkers(canvas: Canvas, g: CircularGeometry, alpha: Float) {
        val markers = spec.trackMarkers
        if (markers.isEmpty()) return
        stroke.strokeWidth = markerWidth
        stroke.strokeCap = Paint.Cap.ROUND
        text.typeface = typeface
        text.textSize = markerLabelTextSize
        text.color = fade(markerLabelColor, alpha)
        val fm = text.fontMetrics
        val inner = g.radius - markerHeight / 2f
        val outer = g.radius + markerHeight / 2f
        for (marker in markers) {
            val angle = Math.toRadians(g.angleAt(spec.fractionOf(marker.value)).toDouble())
            val cos = kotlin.math.cos(angle).toFloat()
            val sin = kotlin.math.sin(angle).toFloat()
            stroke.color = fade(marker.color ?: markerColor, alpha)
            canvas.drawLine(g.centerX + inner * cos, g.centerY + inner * sin, g.centerX + outer * cos, g.centerY + outer * sin, stroke)
            val label = marker.label ?: continue
            // The label sits just inside the ring, pushed in by half its own size so it never touches the track.
            val halfW = text.measureText(label) / 2f
            val halfH = (fm.descent - fm.ascent) / 2f
            val reach = inner - markerLabelMargin - kotlin.math.abs(cos) * halfW - kotlin.math.abs(sin) * halfH
            val cx = g.centerX + reach * cos
            val cy = g.centerY + reach * sin
            canvas.drawText(label, cx, cy - (fm.ascent + fm.descent) / 2f, text)
        }
        stroke.strokeCap = Paint.Cap.BUTT
    }

    private fun VRCircularRangeSlider.drawThumb(canvas: Canvas, g: CircularGeometry, index: Int, alpha: Float) {
        val fraction = spec.fractionOf(visual[index])
        val cx = g.xAt(fraction)
        val cy = g.yAt(fraction)
        val press = pressProgress.getOrElse(index) { 0f }
        val focused = isFocused && keyboardFocusedThumb() == index
        val accent = thumbAccent(index)
        val halo = max(press, if (focused) 1f else 0f)
        if (halo > 0f && isEnabled) {
            fill.color = fade(accent?.let { VRCircularRangeSlider.withAlpha(it, 0.18f) } ?: haloColor, halo.coerceAtMost(1f))
            canvas.drawCircle(cx, cy, thumbSize * (0.6f + 0.4f * halo), fill)
        }
        val radius = thumbSize / 2f * (1f + (thumbPressedScale - 1f) * press)
        if (thumbElevation > 0f && isEnabled && Build.VERSION.SDK_INT >= 28) {
            fill.setShadowLayer(thumbElevation, 0f, thumbElevation / 2f, Color.argb(70, 0, 0, 0))
        }
        fill.color = thumbColor
        canvas.drawCircle(cx, cy, radius, fill)
        fill.clearShadowLayer()
        val image = imageFor(index)
        if (image != null) {
            clipPath.reset()
            clipPath.addCircle(cx, cy, radius, Path.Direction.CW)
            drawCroppedImage(canvas, image, clipPath, cx, cy, radius * 2f, radius * 2f, alpha)
        }
        val strokeColor = accent ?: thumbStrokeColor
        if (thumbStrokeWidth > 0f && Color.alpha(strokeColor) > 0) {
            stroke.strokeWidth = thumbStrokeWidth
            stroke.color = fade(strokeColor, alpha)
            canvas.drawCircle(cx, cy, radius - thumbStrokeWidth / 2f, stroke)
        }
        if (image == null) iconFor(index)?.let { icon ->
            val half = thumbIconSize / 2f * (1f + (thumbPressedScale - 1f) * press)
            icon.setBounds((cx - half).toInt(), (cy - half).toInt(), (cx + half).toInt(), (cy + half).toInt())
            val tint = accent ?: thumbIconTint
            icon.colorFilter = tint?.let {
                if (Build.VERSION.SDK_INT >= 29) BlendModeColorFilter(it, BlendMode.SRC_IN) else PorterDuffColorFilter(it, PorterDuff.Mode.SRC_IN)
            }
            icon.alpha = (255 * alpha).toInt()
            icon.draw(canvas)
        }
    }

    private fun VRCircularRangeSlider.drawCenter(canvas: Canvas, g: CircularGeometry, alpha: Float) {
        text.typeface = typeface
        val lines = centerLabel().toString().split("\n")
        text.textSize = centerTextSize
        val lineHeight = text.fontMetrics.let { it.descent - it.ascent }
        val caption = centerCaption?.toString()
        val captionHeight = if (caption != null) {
            text.textSize = centerCaptionSize
            text.fontMetrics.let { it.descent - it.ascent } * 1.2f
        } else {
            0f
        }
        val maxWidth = g.radius * 1.5f
        text.textSize = centerTextSize
        val widest = lines.maxOf { text.measureText(it) }
        val scale = if (widest > maxWidth) maxWidth / widest else 1f
        val size = centerTextSize * scale
        text.textSize = size
        val scaledLine = lineHeight * scale
        val total = scaledLine * lines.size + captionHeight
        var top = g.centerY - total / 2f
        text.color = fade(centerTextColor, alpha)
        val fm = text.fontMetrics
        for (line in lines) {
            canvas.drawText(line, g.centerX, top - fm.ascent, text)
            top += scaledLine
        }
        if (caption != null) {
            text.textSize = centerCaptionSize
            text.color = fade(centerCaptionColor, alpha)
            canvas.drawText(caption, g.centerX, top + captionHeight * 0.1f - text.fontMetrics.ascent, text)
        }
    }

    private fun fade(color: Int, alpha: Float): Int = if (alpha >= 1f) color else VRCircularRangeSlider.withAlpha(color, alpha)

    private companion object {
        const val DISABLED_ALPHA = 0.38f
    }
}
