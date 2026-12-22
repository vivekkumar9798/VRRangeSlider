package com.vr.rangeslider.compose.internal

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import com.vr.rangeslider.compose.internal.draw.drawCircularSlider
import com.vr.rangeslider.compose.style.VRCircularStyle
import com.vr.rangeslider.core.engine.DragSession
import com.vr.rangeslider.core.engine.SliderJump
import com.vr.rangeslider.core.engine.jump
import com.vr.rangeslider.core.engine.ThumbPicker
import com.vr.rangeslider.core.layout.CircularGeometry
import com.vr.rangeslider.core.model.SliderSpec
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private const val HIGHLIGHT_SCALE = 1.35f

@Composable
internal fun CircularContent(
    values: List<Float>,
    onValuesChange: (List<Float>) -> Unit,
    spec: SliderSpec,
    modifier: Modifier,
    enabled: Boolean,
    style: VRCircularStyle,
    contentDescription: String?,
    onValueChangeFinished: (() -> Unit)?,
    onTrackingStart: ((Int) -> Unit)?,
    onTrackingStop: ((Int) -> Unit)?,
    centerContent: (@Composable (List<Float>) -> Unit)?,
) {
    val normalized = remember(values, spec) { spec.normalize(values) }
    val currentValues by rememberUpdatedState(normalized)
    val currentSpec by rememberUpdatedState(spec)
    val currentStyle by rememberUpdatedState(style)
    val currentOnChange by rememberUpdatedState(onValuesChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val currentOnStart by rememberUpdatedState(onTrackingStart)
    val currentOnStop by rememberUpdatedState(onTrackingStop)

    val haptics = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    val scope = rememberCoroutineScope()
    val thumbCount = spec.thumbCount
    val animation = style.animation
    val easing = remember(animation) { Easing { animation.transform(it) } }
    val duration = style.resolvedDurationMillis

    val positions = remember(thumbCount) { List(thumbCount) { Animatable(normalized[it]) } }
    val press = remember(thumbCount) { List(thumbCount) { Animatable(0f) } }
    val holder = remember { GeometryHolder() }
    var dragVisual by remember { mutableStateOf<List<Float>?>(null) }
    var activeThumb by remember { mutableStateOf<Int?>(null) }
    val focusedThumbs = remember { mutableStateListOf<Int>() }

    for (index in 0 until thumbCount) {
        key(index) {
            val target = normalized[index]
            val dragging = dragVisual != null
            LaunchedEffect(target, dragging) {
                if (!dragging) positions[index].animateTo(target, tween(duration, easing = easing))
            }
            val pressed = activeThumb == index
            LaunchedEffect(pressed) { press[index].animateTo(if (pressed) 1f else 0f, tween(duration, easing = easing)) }
        }
    }

    fun visualValues(): List<Float> = dragVisual ?: positions.map { it.value }

    fun startTracking(thumb: Int) {
        activeThumb = thumb
        currentOnStart?.invoke(thumb)
    }

    fun stopTracking() {
        val thumb = activeThumb ?: return
        activeThumb = null
        currentOnStop?.invoke(thumb)
        currentOnFinished?.invoke()
    }

    fun emit(next: List<Float>, tick: Boolean = true) {
        if (next == currentValues) return
        currentOnChange(next)
        if (tick && currentStyle.hapticFeedback && currentSpec.isDiscrete) haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
    }

    fun adjustTo(next: List<Float>): Boolean {
        if (next == currentValues) return false
        emit(next)
        currentOnFinished?.invoke()
        return true
    }

    fun adjust(thumb: Int, target: Float): Boolean = adjustTo(currentSpec.moveThumb(currentValues, thumb, target))

    val gestures = Modifier.pointerInput(enabled) {
        if (!enabled) return@pointerInput
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val g = holder.geometry ?: return@awaitEachGesture
            val touch = currentStyle.touchSize.toPx()
            if (g.radius <= 0f || g.distanceFromRing(down.position.x, down.position.y) > touch) return@awaitEachGesture
            val sliderSpec = currentSpec
            var lastFraction: Float? = g.fractionAt(down.position.x, down.position.y)
            fun valueAt(position: Offset): Float {
                val fraction = g.fractionAt(position.x, position.y, lastFraction)
                lastFraction = fraction
                return sliderSpec.valueAt(fraction)
            }
            val downValue = sliderSpec.valueAt(lastFraction ?: 0f)
            val hitRadius = touch / 2f / g.arcLength * sliderSpec.span
            val pick = ThumbPicker.pick(sliderSpec, currentValues, downValue, hitRadius)
            var session: DragSession? = null

            fun begin(start: Float) {
                session = DragSession(sliderSpec, currentValues, pick, start).also { s ->
                    dragVisual = currentValues
                    s.thumbIndex?.let(::startTracking)
                }
            }

            fun dragTo(position: Offset) {
                val s = session ?: return
                val hadThumb = s.thumbIndex != null
                val changed = s.dragTo(valueAt(position))
                val thumb = s.thumbIndex
                if (!hadThumb && thumb != null) startTracking(thumb)
                dragVisual = s.visual
                if (changed) emit(s.values, tick = false)
                val st = currentStyle
                when {
                    st.hapticFeedback && st.limitHaptic && s.hitLimit -> haptics.performHapticFeedback(HapticFeedbackType.Reject)
                    st.hapticFeedback && st.limitHaptic && s.hitMarker -> haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    changed && st.hapticFeedback && currentSpec.isDiscrete ->
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                }
            }

            if (pick.isOnThumb) {
                begin(currentValues[pick.thumbIndex ?: pick.candidates.first])
                down.consume()
            } else {
                down.consume()
                val slop = awaitTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                if (slop == null) {
                    val up = currentEvent.changes.firstOrNull { it.id == down.id }
                    if (up != null && !up.pressed) {
                        val grabbed = currentValues[pick.thumbIndex ?: pick.candidates.first]
                        val thumb = ThumbPicker.resolveByDirection(pick, downValue - grabbed)
                        startTracking(thumb)
                        emit(sliderSpec.moveThumb(currentValues, thumb, downValue))
                        stopTracking()
                    }
                    return@awaitEachGesture
                }
                begin(downValue)
                dragTo(slop.position)
            }
            drag(down.id) { change ->
                dragTo(change.position)
                change.consume()
            }
            val final = session?.finish()
            if (final != null) {
                val shown = dragVisual ?: final
                scope.launch {
                    shown.forEachIndexed { index, value -> positions.getOrNull(index)?.snapTo(value) }
                    dragVisual = null
                }
            }
            stopTracking()
        }
    }

    Layout(
        modifier = modifier
            .then(gestures)
            .drawBehind {
                val g = holder.geometry ?: return@drawBehind
                drawCircularSlider(
                    geometry = g,
                    spec = currentSpec,
                    values = currentValues,
                    visual = visualValues(),
                    style = currentStyle,
                    enabled = enabled,
                    press = FloatArray(press.size) { press[it].value },
                    focused = focusedThumbs,
                    textMeasurer = textMeasurer,
                    drawCenterLabel = centerContent == null,
                )
            },
        content = {
            for (index in 0 until thumbCount) {
                val thumbValue = normalized[index]
                val label = buildString {
                    contentDescription?.let { append(it).append(", ") }
                    append(
                        when {
                            spec.isSingleThumb -> "Value"
                            spec.isIndependent -> if (index == 0) "First value" else "Second value"
                            spec.rangeCount == 1 -> if (index == 0) "Range start" else "Range end"
                            index % 2 == 0 -> "Range ${index / 2 + 1} start"
                            else -> "Range ${index / 2 + 1} end"
                        },
                    )
                }
                Box(
                    Modifier
                        .semantics {
                            this.contentDescription = label
                            progressBarRangeInfo = ProgressBarRangeInfo(thumbValue, spec.valueFrom..spec.valueTo)
                            if (!enabled) disabled()
                            setProgress { target -> enabled && adjust(index, target) }
                        }
                        .onFocusChanged { if (it.isFocused) focusedThumbs += index else focusedThumbs -= index }
                        .onKeyEvent { event ->
                            if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                            val jump = when (event.key) {
                                Key.MoveHome -> SliderJump.Home
                                Key.MoveEnd -> SliderJump.End
                                Key.PageUp -> SliderJump.PageUp
                                Key.PageDown -> SliderJump.PageDown
                                else -> null
                            }
                            if (jump != null) {
                                adjustTo(currentSpec.jump(currentValues, index, jump))
                                return@onKeyEvent true
                            }
                            val direction = when (event.key) {
                                Key.DirectionRight, Key.DirectionUp, Key.Plus, Key.Equals -> 1
                                Key.DirectionLeft, Key.DirectionDown, Key.Minus -> -1
                                else -> 0
                            }
                            if (direction == 0) return@onKeyEvent false
                            adjust(index, currentSpec.stepFrom(currentValues[index], direction))
                            true
                        }
                        .focusable(enabled),
                )
            }
            if (centerContent != null) Box { centerContent(normalized) }
        },
    ) { measurables, constraints ->
        val desired = 240.dp.roundToPx()
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else desired.coerceAtLeast(constraints.minWidth)
        val height = constraints.constrainHeight(width)
        val s = currentStyle
        val inset = maxOf(s.thumbSize.toPx() * s.thumbPressedScale / 2f, s.trackWidth.toPx() * HIGHLIGHT_SCALE / 2f, s.touchSize.toPx() / 2f)
        val g = CircularGeometry.compute(width.toFloat(), height.toFloat(), 0f, 0f, 0f, 0f, inset, s.startAngle, s.sweepAngle, s.direction)
        holder.geometry = g
        val touch = s.touchSize.roundToPx()
        val thumbs = measurables.take(thumbCount).map { it.measure(Constraints.fixed(touch, touch)) }
        val innerSize = (g.radius * 1.4f).roundToInt().coerceAtLeast(0)
        val center = measurables.drop(thumbCount).firstOrNull()?.measure(Constraints(maxWidth = innerSize, maxHeight = innerSize))
        layout(width, height) {
            val shown = visualValues()
            thumbs.forEachIndexed { index, placeable ->
                val fraction = currentSpec.fractionOf(shown.getOrElse(index) { currentSpec.valueFrom })
                placeable.place((g.xAt(fraction) - touch / 2f).roundToInt(), (g.yAt(fraction) - touch / 2f).roundToInt())
            }
            center?.place((g.centerX - center.width / 2f).roundToInt(), (g.centerY - center.height / 2f).roundToInt())
        }
    }
}

private class GeometryHolder {
    var geometry: CircularGeometry? = null
}
