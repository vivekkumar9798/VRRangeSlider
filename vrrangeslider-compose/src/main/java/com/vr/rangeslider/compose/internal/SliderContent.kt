package com.vr.rangeslider.compose.internal

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.awaitVerticalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import com.vr.rangeslider.compose.internal.draw.drawSlider
import com.vr.rangeslider.compose.internal.layout.sliderMetrics
import com.vr.rangeslider.compose.internal.state.SliderDrawState
import com.vr.rangeslider.compose.style.VRSliderStyle
import com.vr.rangeslider.core.engine.DragSession
import com.vr.rangeslider.core.engine.SliderJump
import com.vr.rangeslider.core.engine.jump
import com.vr.rangeslider.core.engine.ThumbPicker
import com.vr.rangeslider.core.layout.SliderGeometry
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderOrientation
import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.TooltipMode
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
internal fun SliderContent(
    values: List<Float>,
    onValuesChange: (List<Float>) -> Unit,
    spec: SliderSpec,
    modifier: Modifier,
    enabled: Boolean,
    style: VRSliderStyle,
    contentDescription: String?,
    onValueChangeFinished: (() -> Unit)?,
    onTrackingStart: ((Int) -> Unit)?,
    onTrackingStop: ((Int) -> Unit)?,
    orientation: SliderOrientation = SliderOrientation.Horizontal,
) {
    val normalized = remember(values, spec) { spec.normalize(values) }
    val currentValues by rememberUpdatedState(normalized)
    val currentSpec by rememberUpdatedState(spec)
    val currentOnChange by rememberUpdatedState(onValuesChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val currentOnStart by rememberUpdatedState(onTrackingStart)
    val currentOnStop by rememberUpdatedState(onTrackingStop)
    val currentStyle by rememberUpdatedState(style)

    val haptics = LocalHapticFeedback.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val textMeasurer = rememberTextMeasurer()
    val scope = rememberCoroutineScope()
    val thumbCount = spec.thumbCount

    val animation = style.animation
    val easing = remember(animation) { Easing { animation.transform(it) } }
    val colorEasing = remember { CubicBezierEasing(0.4f, 0f, 0.2f, 1f) }
    val duration = style.resolvedDurationMillis
    // Thumb positions animate as track fractions, so they move at an even speed on any scale.
    val positions = remember(thumbCount) { List(thumbCount) { Animatable(spec.fractionOf(normalized[it])) } }
    val press = remember(thumbCount) { List(thumbCount) { Animatable(0f) } }
    val tooltip = remember(thumbCount) { List(thumbCount) { Animatable(0f) } }

    val state = remember { SliderDrawState() }
    var dragVisual by remember { mutableStateOf<List<Float>?>(null) }
    var activeThumb by remember { mutableStateOf<Int?>(null) }
    var activeRange by remember { mutableStateOf<Int?>(null) }
    var hasBeenTouched by rememberSaveable { mutableStateOf(false) }
    val focusedThumbs = remember { mutableStateListOf<Int>() }

    for (index in 0 until thumbCount) {
        key(index) {
            val target = spec.fractionOf(normalized[index])
            val dragging = dragVisual != null
            LaunchedEffect(target, dragging) {
                if (!dragging) positions[index].animateTo(target, tween(duration, easing = easing))
            }
            val pressed = activeThumb == index || (activeRange != null && activeRange == index / 2)
            LaunchedEffect(pressed) { press[index].animateTo(if (pressed) 1f else 0f, tween(duration, easing = easing)) }
            val showTooltip = when (style.tooltip.mode) {
                TooltipMode.Never -> false
                TooltipMode.Always -> true
                TooltipMode.AfterFirstTouch -> hasBeenTouched
                TooltipMode.WhileDragging -> pressed
            }
            LaunchedEffect(showTooltip) {
                tooltip[index].animateTo(if (showTooltip) 1f else 0f, tween(duration, easing = easing))
            }
        }
    }

    val provider = style.track.rangeColors
    val segments = spec.activeSegments(normalized)
    val rangeColors: List<State<Color>>? = provider?.let {
        segments.mapIndexed { index, segment ->
            key("range-color-$index") {
                val target = Color(it.colorFor(index, spec.fractionOf(segment.start), spec.fractionOf(segment.endInclusive)))
                animateColorAsState(target, tween(duration, easing = colorEasing), label = "rangeColor")
            }
        }
    }

    fun visualValues(): List<Float> = dragVisual ?: positions.map { currentSpec.valueAt(it.value) }

    fun startTracking(thumb: Int) {
        activeThumb = thumb
        hasBeenTouched = true
        currentOnStart?.invoke(thumb)
    }

    fun stopTracking() {
        val thumb = activeThumb ?: return
        activeThumb = null
        activeRange = null
        currentOnStop?.invoke(thumb)
        currentOnFinished?.invoke()
    }

    fun emit(next: List<Float>, tick: Boolean = true) {
        if (next == currentValues) return
        currentOnChange(next)
        if (tick && currentStyle.hapticFeedback && currentSpec.isDiscrete) {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
        }
    }

    fun adjustTo(next: List<Float>): Boolean {
        if (next == currentValues) return false
        hasBeenTouched = true
        emit(next)
        currentOnFinished?.invoke()
        return true
    }

    fun adjust(thumb: Int, target: Float): Boolean = adjustTo(currentSpec.moveThumb(currentValues, thumb, target))

    fun stepRange(thumb: Int, direction: Int): Boolean {
        val s = currentSpec
        if (!s.rangeDraggable) return false
        return adjustTo(s.stepRange(currentValues, s.rangeIndexOf(thumb), direction))
    }

    val vertical = orientation == SliderOrientation.Vertical
    val gestures = Modifier.pointerInput(enabled, vertical) {
        if (!enabled) return@pointerInput
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val g = state.geometry ?: return@awaitEachGesture
            if (g.trackWidth <= 0f) return@awaitEachGesture
            val sliderSpec = currentSpec
            fun fractionAt(position: Offset) = g.fractionAt(g.alongAxis(position.x, position.y))
            val downFraction = fractionAt(down.position)
            val downValue = sliderSpec.valueAt(downFraction)
            val hitFraction = state.touchSizePx / 2f / g.trackWidth
            val grabFraction = state.thumbWidthPx / 2f / g.trackWidth
            val pick = ThumbPicker.pickAt(sliderSpec, currentValues, downFraction, hitFraction, grabFraction)
            val grabbed = currentValues[pick.thumbIndex ?: pick.candidates.first]
            var offset = if (pick.isOnThumb) sliderSpec.fractionOf(grabbed) - downFraction else 0f
            fun valueAt(position: Offset) = sliderSpec.valueAt(fractionAt(position) + offset)
            var session: DragSession? = null

            fun begin(startValue: Float) {
                session = DragSession(sliderSpec, currentValues, pick, startValue).also { s ->
                    dragVisual = currentValues
                    activeRange = s.rangeIndex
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
                begin(sliderSpec.valueAt(downFraction + offset))
                down.consume()
            } else {
                val slop = if (vertical) {
                    awaitVerticalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                } else {
                    awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                }
                if (slop == null) {
                    val up = currentEvent.changes.firstOrNull { it.id == down.id }
                    if (up != null && !up.pressed && !up.isConsumed) {
                        val thumb = ThumbPicker.resolveByDirection(pick, downValue - grabbed)
                        startTracking(thumb)
                        emit(sliderSpec.moveThumb(currentValues, thumb, downValue))
                        stopTracking()
                    }
                    return@awaitEachGesture
                }
                offset = 0f
                begin(downValue)
                dragTo(slop.position)
            }

            val onDrag: (PointerInputChange) -> Unit = { change ->
                dragTo(change.position)
                change.consume()
            }
            if (vertical) verticalDrag(down.id, onDrag) else horizontalDrag(down.id, onDrag)
            val final = session?.finish()
            if (final != null) {
                val shown = dragVisual ?: final
                scope.launch {
                    shown.forEachIndexed { index, value -> positions.getOrNull(index)?.snapTo(sliderSpec.fractionOf(value)) }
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
                val g = state.geometry ?: return@drawBehind
                val paint: DrawScope.() -> Unit = {
                    drawSlider(
                        geometry = g,
                        spec = currentSpec,
                        values = currentValues,
                        visual = visualValues(),
                        style = currentStyle,
                        enabled = enabled,
                        press = FloatArray(press.size) { press[it].value },
                        tooltip = FloatArray(tooltip.size) { tooltip[it].value },
                        rangeColors = rangeColors?.map { it.value },
                        focused = focusedThumbs,
                        textMeasurer = textMeasurer,
                    )
                }
                if (g.isVertical) {
                    translate(top = size.height) { rotate(-90f, pivot = Offset.Zero) { paint() } }
                } else {
                    paint()
                }
            },
        content = {
            for (index in 0 until thumbCount) {
                val thumbValue = normalized[index]
                val label = buildString {
                    contentDescription?.let { append(it).append(", ") }
                    append(thumbLabel(spec, index))
                }
                Box(
                    Modifier
                        .semantics {
                            this.contentDescription = label
                            progressBarRangeInfo = ProgressBarRangeInfo(
                                current = thumbValue,
                                range = spec.valueFrom..spec.valueTo,
                                steps = stepsForSemantics(spec),
                            )
                            if (!enabled) disabled()
                            setProgress { target -> enabled && adjust(index, target) }
                            if (enabled && spec.rangeDraggable && spec.mode == SliderMode.Range) {
                                customActions = listOf(
                                    CustomAccessibilityAction("Move range forward") { stepRange(index, +1) },
                                    CustomAccessibilityAction("Move range back") { stepRange(index, -1) },
                                )
                            }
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
                                adjustTo(currentSpec.jump(currentValues, index, jump, wholeRange = event.isShiftPressed))
                                return@onKeyEvent true
                            }
                            val direction = when (event.key) {
                                Key.DirectionRight -> if (isRtl) -1 else 1
                                Key.DirectionLeft -> if (isRtl) 1 else -1
                                Key.DirectionUp, Key.Plus, Key.Equals -> 1
                                Key.DirectionDown, Key.Minus -> -1
                                else -> 0
                            }
                            if (direction == 0) return@onKeyEvent false
                            if (!(event.isShiftPressed && stepRange(index, direction))) {
                                adjust(index, currentSpec.stepFrom(currentValues[index], direction))
                            }
                            true
                        }
                        .focusable(enabled),
                )
            }
        },
    ) { measurables, constraints ->
        val metrics = sliderMetrics(currentStyle, currentSpec, textMeasurer, this, vertical)
        val desiredLength = 200.dp.roundToPx()
        val thickness = metrics.contentHeight.roundToInt()
        val width: Int
        val height: Int
        if (vertical) {
            width = constraints.constrainWidth(thickness)
            height = if (constraints.hasBoundedHeight) constraints.maxHeight else desiredLength.coerceAtLeast(constraints.minHeight)
        } else {
            width = if (constraints.hasBoundedWidth) constraints.maxWidth else desiredLength.coerceAtLeast(constraints.minWidth)
            height = constraints.constrainHeight(thickness)
        }
        val geometry = SliderGeometry.compute(
            metrics, width.toFloat(), height.toFloat(), 0f, 0f, 0f, 0f, isRtl, orientation,
        )
        state.geometry = geometry
        state.touchSizePx = metrics.touchTargetSize
        state.thumbWidthPx = metrics.thumbWidth
        val touch = metrics.touchTargetSize.roundToInt()
        val placeables = measurables.map { it.measure(Constraints.fixed(touch, touch)) }
        layout(width, height) {
            val shown = visualValues()
            placeables.forEachIndexed { index, placeable ->
                val value = shown.getOrNull(index) ?: return@forEachIndexed
                val along = geometry.xAt(currentSpec.fractionOf(value))
                val x = geometry.screenX(along, geometry.centerY)
                val y = geometry.screenY(along, geometry.centerY)
                placeable.place((x - touch / 2f).roundToInt(), (y - touch / 2f).roundToInt())
            }
        }
    }
}

private fun thumbLabel(spec: SliderSpec, index: Int): String = when {
    spec.isSingleThumb -> "Value"
    spec.isIndependent -> if (index == 0) "First value" else "Second value"
    spec.rangeCount == 1 -> if (index == 0) "Range start" else "Range end"
    index % 2 == 0 -> "Range ${index / 2 + 1} start"
    else -> "Range ${index / 2 + 1} end"
}

private fun stepsForSemantics(spec: SliderSpec): Int = when {
    spec.discreteValues.isNotEmpty() -> (spec.tickValues().size - 2).coerceAtLeast(0)
    spec.stepSize > 0f -> ((spec.span / spec.stepSize).toInt() - 1).coerceIn(0, Int.MAX_VALUE)
    else -> 0
}
