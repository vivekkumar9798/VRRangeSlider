package com.vr.rangeslider.core.image

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlin.math.roundToInt

/** Reads evenly spaced frames from a video, to show on a trimmer. */
object VideoFrames {

    /**
     * Returns up to [count] frames spread over the video at [uri], each about [frameHeight] pixels tall.
     * This decodes video: call it off the main thread. Frames that cannot be read are skipped.
     */
    fun load(context: Context, uri: Uri, count: Int, frameHeight: Int = 160): List<Bitmap> {
        require(count > 0) { "count must be positive, was $count" }
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val durationUs = (retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L) * 1000L
            if (durationUs <= 0L) return emptyList()
            (0 until count).mapNotNull { index ->
                val timeUs = durationUs * (2 * index + 1) / (2 * count)
                frameAt(retriever, timeUs, frameHeight)
            }
        } catch (_: RuntimeException) {
            emptyList()
        } finally {
            retriever.release()
        }
    }

    private fun frameAt(retriever: MediaMetadataRetriever, timeUs: Long, height: Int): Bitmap? {
        val option = MediaMetadataRetriever.OPTION_CLOSEST_SYNC
        val frame = retriever.getFrameAtTime(timeUs, option) ?: return null
        if (frame.height <= height) return frame
        val width = (frame.width * height.toFloat() / frame.height).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(frame, width, height, true).also { if (it !== frame) frame.recycle() }
    }
}
