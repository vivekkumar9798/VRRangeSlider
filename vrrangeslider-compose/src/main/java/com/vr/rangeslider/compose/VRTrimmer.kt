package com.vr.rangeslider.compose

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import com.vr.rangeslider.compose.style.VRSliderDefaults
import com.vr.rangeslider.compose.style.VRTrimmerStyle
import com.vr.rangeslider.core.engine.DragSession
import com.vr.rangeslider.core.engine.ThumbPick
import com.vr.rangeslider.core.format.ValueFormatter
import com.vr.rangeslider.core.layout.TrimTarget
import com.vr.rangeslider.core.layout.TrimmerLayout
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderSpec
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * A video or audio trimmer: a strip of [frames] (or a [waveform]) with two handles that pick the part to keep.
 *
 * Drag a handle to trim, drag inside the selection to move the whole clip, and drag the playhead to seek.
 * A tap inside the selection seeks there. The playhead shows when [playhead] is not null and can be moved
 * when [onPlayheadChange] is set; it is kept inside the selection.
 *
 * [minDuration] and [maxDuration] limit how short and how long the clip can be (0 means no limit).
 */
@Composable
fun VRTrimmer(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    frames: List<ImageBitmap> = emptyList(),
    waveform: List<Float> = emptyList(),
    playhead: Float? = null,
    onPlayheadChange: ((Float) -> Unit)? = null,
    minDuration: Float = 0f,
    maxDuration: Float = 0f,
    stepSize: Float = 0f,
    enabled: Boolean = true,
    style: VRTrimmerStyle = VRSliderDefaults.trimmer(),
    formatter: ValueFormatter = ValueFormatter.Default,
    contentDescription: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val spec = remember(valueRange, stepSize, minDuration, maxDuration) {
        SliderSpec(
            valueFrom = valueRange.start,
            valueTo = valueRange.endInclusive,
            stepSize = stepSize,
            mode = SliderMode.Range,
            minSeparation = minDuration,
            maxSeparation = maxDuration,
            rangeDraggable = true,
        )
    }
    val values = remember(value, spec) { spec.normalize(listOf(value.start, value.endInclusive)) }
    val currentValues by rememberUpdatedState(values)
    val currentPlayhead by rememberUpdatedState(playhead)
    val currentOnChange by rememberUpdatedState(onValueChange)
    val currentOnPlayhead by rememberUpdatedState(onPlayheadChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val currentStyle by rememberUpdatedState(style)

    fun emit(next: List<Float>) {
        if (next == currentValues) return
        currentOnChange(next[0]..next[1])
        val head = currentPlayhead
        if (head != null && (head < next[0] || head > next[1])) currentOnPlayhead?.invoke(head.coerceIn(next[0], next[1]))
    }

    fun seek(target: Float) {
        val v = currentValues
        currentOnPlayhead?.invoke(target.coerceIn(v[0], v[1]))
    }

    fun moveHandle(index: Int, target: Float): Boolean {
        val next = spec.moveThumb(currentValues, index, target)
        if (next == currentValues) return false
        emit(next)
        currentOnFinished?.invoke()
        return true
    }

    val gestures = Modifier.pointerInput(enabled, spec) {
        if (!enabled) return@pointerInput
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val layout = trimmerLayout(currentStyle, size.width.toFloat(), this)
            if (layout.trackWidth <= 0f) return@awaitEachGesture
            val start = currentValues
            val startX = layout.xAt(spec.fractionOf(start[0]))
            val endX = layout.xAt(spec.fractionOf(start[1]))
            val canSeek = currentOnPlayhead != null && currentPlayhead != null
            val playX = if (canSeek) layout.xAt(spec.fractionOf(currentPlayhead!!.coerceIn(start[0], start[1]))) else null
            val slop = currentStyle.touchSlop.toPx()
            val x = down.position.x
            val target = layout.pick(x, startX, endX, playX, slop)
            val onHandle = layout.isOnHandle(target, x, startX, endX, slop)
            val offset = when {
                target == TrimTarget.Start && onHandle -> startX - x
                target == TrimTarget.End && onHandle -> endX - x
                target == TrimTarget.Playhead -> playX!! - x
                else -> 0f
            }
            fun valueAt(px: Float) = spec.valueAt(layout.fractionAt(px + offset))
            val session = when (target) {
                TrimTarget.Start -> DragSession(spec, start, ThumbPick(0, true, 0..0), valueAt(x))
                TrimTarget.End -> DragSession(spec, start, ThumbPick(1, true, 1..1), valueAt(x))
                TrimTarget.Clip -> DragSession(spec, start, ThumbPick(0, false, 0..0, rangeIndex = 0), valueAt(x))
                TrimTarget.Playhead -> null
            }
            fun dragTo(px: Float) {
                if (session == null) seek(valueAt(px)) else if (session.dragTo(valueAt(px))) emit(session.values)
            }
            // Wait for a sideways move before taking the gesture, so a vertical scroll that starts on the
            // trimmer still scrolls its parent.
            val slopChange = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
            if (slopChange == null) {
                val up = currentEvent.changes.firstOrNull { it.id == down.id }
                if (up == null || up.pressed || up.isConsumed) return@awaitEachGesture
                when (target) {
                    TrimTarget.Clip -> if (canSeek) seek(spec.valueAt(layout.fractionAt(x)))
                    TrimTarget.Start, TrimTarget.End -> if (!onHandle) {
                        dragTo(x)
                        currentOnFinished?.invoke()
                    }
                    TrimTarget.Playhead -> Unit
                }
                return@awaitEachGesture
            }
            dragTo(slopChange.position.x)
            horizontalDrag(down.id) { change ->
                dragTo(change.position.x)
                change.consume()
            }
            currentOnFinished?.invoke()
        }
    }

    Layout(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.38f)
            .then(gestures)
            .drawBehind {
                val layout = trimmerLayout(currentStyle, size.width, this)
                drawTrimmer(layout, spec, currentValues, currentPlayhead, frames, waveform, currentStyle)
            },
        content = {
            val labels = listOf("Trim start", "Trim end")
            for (index in 0..1) {
                Box(
                    Modifier.semantics {
                        this.contentDescription = listOfNotNull(contentDescription, labels[index]).joinToString(", ")
                        stateDescription = formatter.format(values[index])
                        progressBarRangeInfo = ProgressBarRangeInfo(values[index], spec.valueFrom..spec.valueTo)
                        if (!enabled) disabled()
                        setProgress { enabled && moveHandle(index, it) }
                    },
                )
            }
            if (playhead != null) {
                Box(
                    Modifier.semantics {
                        this.contentDescription = "Playhead"
                        stateDescription = formatter.format(playhead)
                        progressBarRangeInfo = ProgressBarRangeInfo(playhead.coerceIn(values[0], values[1]), values[0]..values[1])
                        if (!enabled || onPlayheadChange == null) disabled()
                        setProgress { target ->
                            if (!enabled || onPlayheadChange == null) return@setProgress false
                            seek(target)
                            true
                        }
                    },
                )
            }
        },
    ) { measurables, constraints ->
        val s = currentStyle
        val height = constraints.constrainHeight((s.stripHeight + s.playheadOverhang * 2).roundToPx())
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else 320.dp.roundToPx()
        val layout = trimmerLayout(s, width.toFloat(), this)
        val touch = 48.dp.roundToPx()
        val placeables = measurables.map { it.measure(Constraints.fixed(touch, touch)) }
        layout(width, height) {
            val v = currentValues
            val xs = listOf(
                layout.xAt(spec.fractionOf(v[0])) - layout.handleWidth / 2f,
                layout.xAt(spec.fractionOf(v[1])) + layout.handleWidth / 2f,
                layout.xAt(spec.fractionOf((currentPlayhead ?: v[0]).coerceIn(v[0], v[1]))),
            )
            placeables.forEachIndexed { index, placeable ->
                placeable.place((xs[index] - touch / 2f).roundToInt(), ((height - touch) / 2f).roundToInt())
            }
        }
    }
}

private fun trimmerLayout(style: VRTrimmerStyle, width: Float, density: Density): TrimmerLayout = with(density) {
    val top = style.playheadOverhang.toPx()
    TrimmerLayout(0f, width, top, top + style.stripHeight.toPx(), style.handleWidth.toPx())
}

private fun DrawScope.drawTrimmer(
    layout: TrimmerLayout,
    spec: SliderSpec,
    values: List<Float>,
    playhead: Float?,
    frames: List<ImageBitmap>,
    waveform: List<Float>,
    style: VRTrimmerStyle,
) {
    if (layout.trackWidth <= 0f) return
    val top = layout.top
    val bottom = layout.bottom
    val height = layout.height
    val radius = style.cornerRadius.toPx()
    val startX = layout.xAt(spec.fractionOf(values[0]))
    val endX = layout.xAt(spec.fractionOf(values[1]))
    val strip = Path().apply {
        addRoundRect(RoundRect(layout.trackStart, top, layout.trackEnd, bottom, CornerRadius(radius)))
    }
    clipPath(strip) {
        drawRect(style.stripColor, Offset(layout.trackStart, top), Size(layout.trackWidth, height))
        if (frames.isNotEmpty()) {
            drawFrames(layout, frames)
        } else if (waveform.isNotEmpty()) {
            drawWaveform(layout, waveform, startX, endX, style)
        }
        drawRect(style.dimColor, Offset(layout.trackStart, top), Size(startX - layout.trackStart, height))
        drawRect(style.dimColor, Offset(endX, top), Size(layout.trackEnd - endX, height))
    }

    val border = style.borderWidth.toPx()
    drawRect(style.handleColor, Offset(startX, top), Size(endX - startX, border))
    drawRect(style.handleColor, Offset(startX, bottom - border), Size(endX - startX, border))
    val handle = layout.handleWidth
    val corner = CornerRadius(radius)
    val leftHandle = RoundRect(
        startX - handle, top, startX, bottom,
        topLeftCornerRadius = corner, bottomLeftCornerRadius = corner,
    )
    val rightHandle = RoundRect(
        endX, top, endX + handle, bottom,
        topRightCornerRadius = corner, bottomRightCornerRadius = corner,
    )
    drawPath(Path().apply { addRoundRect(leftHandle) }, style.handleColor)
    drawPath(Path().apply { addRoundRect(rightHandle) }, style.handleColor)
    val grip = height * 0.32f
    val gripWidth = max(2.dp.toPx(), handle * 0.16f)
    for (cx in listOf(startX - handle / 2f, endX + handle / 2f)) {
        drawLine(style.gripColor, Offset(cx, layout.centerY - grip / 2f), Offset(cx, layout.centerY + grip / 2f), gripWidth, StrokeCap.Round)
    }

    if (playhead != null) {
        val x = layout.xAt(spec.fractionOf(playhead.coerceIn(values[0], values[1])))
        val overhang = style.playheadOverhang.toPx()
        val width = style.playheadWidth.toPx()
        drawLine(Color.Black.copy(alpha = 0.25f), Offset(x, top - overhang + width), Offset(x, bottom + overhang - width), width * 2.2f, StrokeCap.Round)
        drawLine(style.playheadColor, Offset(x, top - overhang + width / 2f), Offset(x, bottom + overhang - width / 2f), width, StrokeCap.Round)
    }
}

private fun DrawScope.drawFrames(layout: TrimmerLayout, frames: List<ImageBitmap>) {
    val count = frames.size
    val slot = layout.trackWidth / count
    val height = layout.height
    for ((index, image) in frames.withIndex()) {
        val left = layout.trackStart + slot * index
        val dstLeft = left.roundToInt()
        val dstRight = (left + slot).roundToInt()
        if (dstRight <= dstLeft) continue
        val dst = IntSize(dstRight - dstLeft, height.roundToInt())
        val (srcOffset, srcSize) = centerCrop(image.width, image.height, dst.width, dst.height)
        drawImage(image, srcOffset, srcSize, IntOffset(dstLeft, layout.top.roundToInt()), dst)
    }
}

private fun centerCrop(srcW: Int, srcH: Int, dstW: Int, dstH: Int): Pair<IntOffset, IntSize> {
    val scale = max(dstW.toFloat() / srcW, dstH.toFloat() / srcH)
    val w = min(srcW, (dstW / scale).roundToInt().coerceAtLeast(1))
    val h = min(srcH, (dstH / scale).roundToInt().coerceAtLeast(1))
    return IntOffset((srcW - w) / 2, (srcH - h) / 2) to IntSize(w, h)
}

private fun DrawScope.drawWaveform(layout: TrimmerLayout, data: List<Float>, startX: Float, endX: Float, style: VRTrimmerStyle) {
    val barWidth = style.waveformBarWidth.toPx()
    val pitch = barWidth + style.waveformBarSpacing.toPx()
    val inset = layout.handleWidth * 0.5f
    val usable = layout.trackWidth - inset * 2f
    val bars = floor((usable + style.waveformBarSpacing.toPx()) / pitch).toInt()
    if (bars <= 0) return
    val peak = data.maxOf { it }.takeIf { it > 0f } ?: return
    val maxHeight = layout.height * 0.72f
    for (bar in 0 until bars) {
        val sample = data[((bar + 0.5f) / bars * data.size).toInt().coerceIn(0, data.lastIndex)].coerceAtLeast(0f)
        val h = max(barWidth, maxHeight * sample / peak)
        val cx = layout.trackStart + inset + bar * pitch + barWidth / 2f
        val color = if (cx in startX..endX) style.waveformActiveColor else style.waveformColor
        drawRoundRect(color, Offset(cx - barWidth / 2f, layout.centerY - h / 2f), Size(barWidth, h), CornerRadius(barWidth / 2f))
    }
}
