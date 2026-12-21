package com.vr.rangeslider.views.internal.draw

import android.graphics.Canvas
import android.graphics.Path
import android.graphics.drawable.Drawable
import kotlin.math.max
import kotlin.math.roundToInt

internal fun drawCroppedImage(canvas: Canvas, image: Drawable, clip: Path, cx: Float, cy: Float, w: Float, h: Float, alpha: Float) {
    val sourceWidth = image.intrinsicWidth.takeIf { it > 0 }?.toFloat() ?: w
    val sourceHeight = image.intrinsicHeight.takeIf { it > 0 }?.toFloat() ?: h
    val scale = max(w / sourceWidth, h / sourceHeight)
    val drawWidth = sourceWidth * scale
    val drawHeight = sourceHeight * scale
    image.setBounds(
        (cx - drawWidth / 2f).roundToInt(),
        (cy - drawHeight / 2f).roundToInt(),
        (cx + drawWidth / 2f).roundToInt(),
        (cy + drawHeight / 2f).roundToInt(),
    )
    image.colorFilter = null
    image.alpha = (255 * alpha).roundToInt()
    canvas.save()
    canvas.clipPath(clip)
    image.draw(canvas)
    canvas.restore()
}
