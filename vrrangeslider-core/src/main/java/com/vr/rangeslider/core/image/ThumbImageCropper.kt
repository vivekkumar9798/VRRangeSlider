package com.vr.rangeslider.core.image

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.Rect
import android.graphics.RectF
import android.media.FaceDetector
import android.os.Build
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object ThumbImageCropper {

    const val DEFAULT_OUTPUT_SIZE = 256
    const val DEFAULT_FACE_PADDING = 1f

    private const val MAX_DETECT_SIZE = 640
    private const val MAX_FACES = 4
    private const val MIN_CONFIDENCE = 0.3f
    private const val FACE_WIDTH_IN_EYES = 2.2f
    private const val CHIN_SHIFT_IN_EYES = 0.35f

    fun findFace(image: Bitmap): RectF? {
        val bitmap = image.software()
        val scale = min(1f, MAX_DETECT_SIZE.toFloat() / max(bitmap.width, bitmap.height))
        val width = ((bitmap.width * scale).roundToInt() / 2 * 2).coerceAtLeast(2)
        val height = (bitmap.height * scale).roundToInt().coerceAtLeast(1)
        val working = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        Canvas(working).drawBitmap(bitmap, null, Rect(0, 0, width, height), Paint(Paint.FILTER_BITMAP_FLAG))
        val faces = arrayOfNulls<FaceDetector.Face>(MAX_FACES)
        val found = FaceDetector(width, height, MAX_FACES).findFaces(working, faces)
        working.recycle()
        val face = faces.take(found).filterNotNull()
            .filter { it.confidence() >= MIN_CONFIDENCE }
            .maxByOrNull { it.eyesDistance() } ?: return null
        val mid = PointF().also(face::getMidPoint)
        val eyes = face.eyesDistance()
        val half = eyes * FACE_WIDTH_IN_EYES / 2f
        val centerX = mid.x / scale
        val centerY = (mid.y + eyes * CHIN_SHIFT_IN_EYES) / scale
        val halfSize = half / scale
        return RectF(centerX - halfSize, centerY - halfSize, centerX + halfSize, centerY + halfSize)
    }

    fun cropToFace(
        bitmap: Bitmap,
        padding: Float = DEFAULT_FACE_PADDING,
        outputSize: Int = DEFAULT_OUTPUT_SIZE,
    ): Bitmap {
        val source = bitmap.software()
        val face = findFace(source) ?: return cropSquare(source, outputSize = outputSize)
        val side = face.width() * (1f + padding.coerceAtLeast(0f))
        return cropRegion(source, face.centerX(), face.centerY(), side, outputSize)
    }

    fun cropSquare(
        bitmap: Bitmap,
        focusX: Float = 0.5f,
        focusY: Float = 0.5f,
        zoom: Float = 1f,
        outputSize: Int = DEFAULT_OUTPUT_SIZE,
    ): Bitmap {
        val side = min(bitmap.width, bitmap.height) / zoom.coerceAtLeast(1f)
        return cropRegion(bitmap, focusX.coerceIn(0f, 1f) * bitmap.width, focusY.coerceIn(0f, 1f) * bitmap.height, side, outputSize)
    }

    fun cropRegion(image: Bitmap, centerX: Float, centerY: Float, side: Float, outputSize: Int = DEFAULT_OUTPUT_SIZE): Bitmap {
        val bitmap = image.software()
        val size = side.coerceIn(1f, min(bitmap.width, bitmap.height).toFloat())
        val left = (centerX - size / 2f).coerceIn(0f, bitmap.width - size)
        val top = (centerY - size / 2f).coerceIn(0f, bitmap.height - size)
        val source = Rect(left.roundToInt(), top.roundToInt(), (left + size).roundToInt(), (top + size).roundToInt())
        val output = Bitmap.createBitmap(outputSize, outputSize, Bitmap.Config.ARGB_8888)
        Canvas(output).drawBitmap(bitmap, source, Rect(0, 0, outputSize, outputSize), Paint(Paint.FILTER_BITMAP_FLAG))
        return output
    }

    private fun Bitmap.software(): Bitmap =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && config == Bitmap.Config.HARDWARE) copy(Bitmap.Config.ARGB_8888, false) else this
}
