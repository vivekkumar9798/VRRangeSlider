package com.vrrangeslider.ui.compose.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.vr.rangeslider.compose.style.smoothGradientOf
import com.vrrangeslider.ui.compose.theme.ShowcaseColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GradientHero(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val drift by rememberInfiniteTransition(label = "hero").animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(DRIFT_MILLIS, easing = LinearEasing), RepeatMode.Restart),
        label = "drift",
    )
    val heroColors = remember { smoothGradientOf(listOf(ShowcaseColors.HeroStart, ShowcaseColors.HeroMiddle, ShowcaseColors.HeroEnd)) }
    Box(
        modifier
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .drawBehind {
                val w = size.width
                val h = size.height
                val shift = Offset(w * 0.2f * cos(drift), h * 0.12f * sin(drift))
                drawRect(
                    Brush.linearGradient(
                        heroColors,
                        start = shift,
                        end = Offset(w, h) + shift,
                    ),
                )
                val light = Offset(w * (0.82f + 0.06f * sin(drift)), h * (0.18f + 0.05f * cos(drift)))
                drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.22f), Color.Transparent), light, w * 0.55f), w * 0.55f, light)
                val sky = Offset(w * (0.1f + 0.05f * cos(drift)), h * (0.85f + 0.04f * sin(drift)))
                drawCircle(Brush.radialGradient(listOf(Color(0xFF38BDF8).copy(alpha = 0.27f), Color.Transparent), sky, w * 0.5f), w * 0.5f, sky)
            },
        content = content,
    )
}

private const val DRIFT_MILLIS = 14_000
