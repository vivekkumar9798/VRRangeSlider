package com.vr.rangeslider.compose.internal.draw

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import kotlin.math.max

internal fun DrawScope.drawCroppedPainter(image: Painter, clip: Path, cx: Float, cy: Float, w: Float, h: Float, alpha: Float) {
    val source = image.intrinsicSize
    val sourceWidth = if (source.isSpecified && source.width > 0f) source.width else w
    val sourceHeight = if (source.isSpecified && source.height > 0f) source.height else h
    val scale = max(w / sourceWidth, h / sourceHeight)
    val drawWidth = sourceWidth * scale
    val drawHeight = sourceHeight * scale
    clipPath(clip) {
        translate(cx - drawWidth / 2f, cy - drawHeight / 2f) {
            with(image) { draw(Size(drawWidth, drawHeight), alpha = alpha) }
        }
    }
}
