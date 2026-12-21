package com.vrrangeslider.ui.compose.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.vrrangeslider.ui.common.Accent
import com.vrrangeslider.ui.compose.theme.ShowcaseColors
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun SliderSection(
    accent: Accent,
    @DrawableRes icon: Int,
    title: String,
    tag: String,
    description: String,
    readout: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(DragSignal) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var dragging by remember { mutableStateOf(false) }
    val signal = remember { DragSignal(onStart = { dragging = true }, onStop = { dragging = false }) }
    val start = colorResource(accent.start)
    val end = colorResource(accent.end)
    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, shape, ambientColor = ShowcaseColors.CardShadow, spotColor = ShowcaseColors.CardShadow),
        shape = shape,
        color = colors.surface,
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(start, end))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(icon), contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface, modifier = Modifier.weight(1f))
                Text(
                    tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = start,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(start.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(description, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            AnimatedContent(
                targetState = readout,
                transitionSpec = {
                    if (dragging) return@AnimatedContent EnterTransition.None.togetherWith(ExitTransition.None)
                    (slideInVertically(tween(260)) { it / 2 } + fadeIn(tween(260)))
                        .togetherWith(slideOutVertically(tween(200)) { -it / 2 } + fadeOut(tween(200)))
                },
                label = "readout",
            ) { text ->
                Text(text, style = MaterialTheme.typography.labelLarge, color = start)
            }
            Spacer(Modifier.height(4.dp))
            content(signal)
        }
    }
}

class DragSignal(val onStart: () -> Unit, val onStop: () -> Unit) {
    val onThumbStart: (Int) -> Unit = { onStart() }
    val onThumbStop: (Int) -> Unit = { onStop() }
}
