package com.vr.rangeslider.compose.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameMillis
import com.vr.rangeslider.core.animation.SliderAnimation
import com.vr.rangeslider.core.model.SliderScale
import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.motion.AutoMove
import com.vr.rangeslider.core.motion.AutoMoveRepeat
import kotlin.time.Duration

@Composable
fun AutoMoveEffect(
    running: Boolean,
    from: List<Float>,
    to: List<Float>,
    duration: Duration,
    onValuesChange: (List<Float>) -> Unit,
    repeat: AutoMoveRepeat = AutoMoveRepeat.Once,
    animation: SliderAnimation = SliderAnimation.Linear,
    onFinished: (() -> Unit)? = null,
    valueRange: ClosedFloatingPointRange<Float>? = null,
    scale: SliderScale = SliderScale.Linear,
) {
    val currentOnChange by rememberUpdatedState(onValuesChange)
    val currentOnFinished by rememberUpdatedState(onFinished)
    LaunchedEffect(running, from, to, duration, repeat, animation, valueRange, scale) {
        if (!running) return@LaunchedEffect
        val spec = valueRange?.takeIf { scale != SliderScale.Linear }?.let {
            SliderSpec(valueFrom = it.start, valueTo = it.endInclusive, scale = scale)
        }
        val move = AutoMove(from, to, duration, repeat, animation, spec)
        val start = withFrameMillis { it }
        while (true) {
            val elapsed = withFrameMillis { it } - start
            currentOnChange(move.valuesAt(elapsed))
            if (move.isFinished(elapsed)) break
        }
        currentOnFinished?.invoke()
    }
}

@Composable
fun AutoMoveEffect(
    running: Boolean,
    from: Float,
    to: Float,
    duration: Duration,
    onValueChange: (Float) -> Unit,
    repeat: AutoMoveRepeat = AutoMoveRepeat.Once,
    animation: SliderAnimation = SliderAnimation.Linear,
    onFinished: (() -> Unit)? = null,
    valueRange: ClosedFloatingPointRange<Float>? = null,
    scale: SliderScale = SliderScale.Linear,
) = AutoMoveEffect(
    running, listOf(from), listOf(to), duration, { onValueChange(it.first()) }, repeat, animation, onFinished, valueRange, scale,
)
