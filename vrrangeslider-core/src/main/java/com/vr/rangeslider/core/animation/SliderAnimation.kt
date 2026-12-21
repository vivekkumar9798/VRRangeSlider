package com.vr.rangeslider.core.animation

enum class SliderAnimation(val durationMillis: Int, private val curve: AnimationCurve) {
    None(0, AnimationCurve.Instant),
    Smooth(220, AnimationCurve.Cubic(0.4f, 0f, 0.2f, 1f)),
    Snappy(140, AnimationCurve.Cubic(0.2f, 0f, 0f, 1f)),
    Gentle(480, AnimationCurve.Cubic(0.25f, 0.1f, 0.25f, 1f)),
    Linear(250, AnimationCurve.Linear),
    Bouncy(520, AnimationCurve.Overshoot(2.2f)),
    Elastic(750, AnimationCurve.Elastic),
    Bounce(650, AnimationCurve.Bounce),
    ;

    fun transform(fraction: Float): Float = curve.transform(fraction.coerceIn(0f, 1f))
}
