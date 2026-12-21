package com.vr.rangeslider.compose.style

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vr.rangeslider.core.model.ThumbShape

@Immutable
data class VRThumbStyle(
    val shape: ThumbShape = ThumbShape.Circle,
    val width: Dp = 22.dp,
    val height: Dp = 22.dp,
    val cornerRadius: Dp = 6.dp,
    val color: Color = Color.White,
    val strokeColor: Color,
    val strokeWidth: Dp = 2.dp,
    val elevation: Dp = 2.dp,
    val pressedScale: Float = 1.15f,
    val haloRadius: Dp = 20.dp,
    val haloColor: Color,
    val touchSize: Dp = 48.dp,
    val painter: Painter? = null,
    val icon: Painter? = null,
    val image: Painter? = null,
    val images: List<Painter?> = emptyList(),
    val icons: List<Painter?> = emptyList(),
    val iconTint: Color? = null,
    val iconSize: Dp = 14.dp,
    val tintWithRangeColor: Boolean = true,
) {
    fun iconFor(index: Int): Painter? = icons.getOrNull(index) ?: icon

    fun imageFor(index: Int): Painter? = images.getOrNull(index) ?: image
}
