package com.vr.rangeslider.core.layout

import com.vr.rangeslider.core.model.CircularDirection
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class CircularGeometry(
    val centerX: Float,
    val centerY: Float,
    val radius: Float,
    val startAngle: Float,
    val sweepAngle: Float,
    val direction: CircularDirection = CircularDirection.Clockwise,
) {
    val directionSign: Float get() = if (direction == CircularDirection.Clockwise) 1f else -1f

    val signedSweep: Float get() = sweepAngle * directionSign

    val isFullCircle: Boolean get() = sweepAngle >= FULL_CIRCLE - 0.01f

    val arcLength: Float get() = radius * Math.toRadians(sweepAngle.toDouble()).toFloat()

    fun angleAt(fraction: Float): Float = startAngle + signedSweep * fraction.coerceIn(0f, 1f)

    fun xAt(fraction: Float): Float = centerX + radius * cos(Math.toRadians(angleAt(fraction).toDouble())).toFloat()

    fun yAt(fraction: Float): Float = centerY + radius * sin(Math.toRadians(angleAt(fraction).toDouble())).toFloat()

    fun distanceFromRing(x: Float, y: Float): Float = abs(hypot(x - centerX, y - centerY) - radius)

    fun fractionAt(x: Float, y: Float, previous: Float? = null): Float {
        val angle = Math.toDegrees(atan2((y - centerY).toDouble(), (x - centerX).toDouble())).toFloat()
        val relative = (((angle - startAngle) * directionSign) % FULL_CIRCLE + FULL_CIRCLE) % FULL_CIRCLE
        var fraction = if (relative <= sweepAngle) {
            relative / sweepAngle
        } else {
            val pastEnd = relative - sweepAngle
            val beforeStart = FULL_CIRCLE - relative
            if (pastEnd < beforeStart) 1f else 0f
        }
        if (isFullCircle && previous != null && abs(fraction - previous) > 0.5f) {
            fraction = if (previous > 0.5f) 1f else 0f
        }
        return fraction
    }

    companion object {
        const val FULL_CIRCLE = 360f

        fun compute(
            width: Float,
            height: Float,
            paddingLeft: Float,
            paddingTop: Float,
            paddingRight: Float,
            paddingBottom: Float,
            ringInset: Float,
            startAngle: Float,
            sweepAngle: Float,
            direction: CircularDirection = CircularDirection.Clockwise,
        ): CircularGeometry {
            val contentWidth = width - paddingLeft - paddingRight
            val contentHeight = height - paddingTop - paddingBottom
            val radius = max(0f, min(contentWidth, contentHeight) / 2f - ringInset)
            return CircularGeometry(
                centerX = paddingLeft + contentWidth / 2f,
                centerY = paddingTop + contentHeight / 2f,
                radius = radius,
                startAngle = startAngle,
                sweepAngle = sweepAngle.coerceIn(1f, FULL_CIRCLE),
                direction = direction,
            )
        }
    }
}
