package com.vrrangeslider.ui.common

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import androidx.core.graphics.ColorUtils

/**
 * Stand-in video frames for the trimmer demos: a sunset over hills, a little later in each frame.
 * A real app would use VideoFrames.load(context, uri, count) instead.
 */
object DemoFrames {

    fun sunset(count: Int = 10, width: Int = 96, height: Int = 128): List<Bitmap> = List(count) { index ->
        val t = index / (count - 1f).coerceAtLeast(1f)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val skyTop = ColorUtils.blendARGB(0xFF3B6FD8.toInt(), 0xFF1B1446.toInt(), t)
        val skyBottom = ColorUtils.blendARGB(0xFFFFC37A.toInt(), 0xFFE0526B.toInt(), t)
        paint.shader = LinearGradient(0f, 0f, 0f, height.toFloat(), skyTop, skyBottom, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null
        paint.color = ColorUtils.blendARGB(0xFFFFF1B8.toInt(), 0xFFFF8A4C.toInt(), t)
        canvas.drawCircle(width * 0.5f, height * (0.3f + 0.4f * t), width * 0.16f, paint)
        val hills = Path().apply {
            moveTo(0f, height * 0.72f)
            quadTo(width * 0.3f, height * 0.58f, width * 0.6f, height * 0.7f)
            quadTo(width * 0.85f, height * 0.78f, width.toFloat(), height * 0.66f)
            lineTo(width.toFloat(), height.toFloat())
            lineTo(0f, height.toFloat())
            close()
        }
        paint.color = ColorUtils.blendARGB(0xFF2E7D5B.toInt(), 0xFF101828.toInt(), t)
        canvas.drawPath(hills, paint)
        paint.color = Color.argb(40, 255, 255, 255)
        canvas.drawRect(0f, 0f, 1f, height.toFloat(), paint)
        bitmap
    }
}
