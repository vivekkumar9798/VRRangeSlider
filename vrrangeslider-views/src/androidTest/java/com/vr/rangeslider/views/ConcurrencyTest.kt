package com.vr.rangeslider.views

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vr.rangeslider.core.image.ThumbImageCropper
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ConcurrencyTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    private fun main(block: () -> Unit) = instrumentation.runOnMainSync(block)

    @Test
    fun nestedSetValuesKeepsLaterListenersCurrent() {
        main {
            val slider = VRRangeSlider(instrumentation.targetContext)
            val seen = mutableListOf<List<Float>>()
            slider.addOnValuesChangeListener { source, values, _ ->
                if (values[1] > 60f) source.setValues(values[0], 60f)
            }
            slider.addOnValuesChangeListener { _, values, _ -> seen += values }
            slider.setValues(10f, 90f)
            assertEquals(listOf(10f, 60f), slider.values)
            assertEquals(listOf(listOf(10f, 60f)), seen)
        }
    }

    @Test
    fun nestedSetValuesOnCircularKeepsLaterListenersCurrent() {
        main {
            val dial = VRCircularRangeSlider(instrumentation.targetContext)
            val seen = mutableListOf<List<Float>>()
            dial.addOnValuesChangeListener { source, values, _ ->
                if (values[1] > 60f) source.setValues(listOf(values[0], 60f))
            }
            dial.addOnValuesChangeListener { _, values, _ -> seen += values }
            dial.setValues(listOf(10f, 90f))
            assertEquals(listOf(10f, 60f), dial.values)
            assertEquals(listOf(listOf(10f, 60f)), seen)
        }
    }

    @Test
    fun restartingAutoMoveOnItsLastFrameKeepsTheNewMoveRunning() {
        lateinit var slider: VRRangeSlider
        val ends = mutableListOf<Boolean>()
        main {
            slider = VRRangeSlider(instrumentation.targetContext)
            slider.setValues(0f, 100f)
            var restarted = false
            slider.onAutoMoveEnd = { ends += it }
            slider.addOnValuesChangeListener { source, values, _ ->
                if (!restarted && values == listOf(10f, 50f)) {
                    restarted = true
                    source.startAutoMove(listOf(0f, 100f), 5.seconds)
                }
            }
            slider.startAutoMove(listOf(10f, 50f), 150.milliseconds)
        }
        Thread.sleep(800)
        main {
            assertTrue(slider.isAutoMoving)
            assertEquals(listOf(false), ends)
            slider.stopAutoMove()
        }
    }

    @Test
    fun faceCropRunsSafelyOnManyThreadsWithHardwareBitmaps() {
        val source = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.rgb(200, 150, 120)) }
        val inputs = buildList {
            add(source)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) add(source.copy(Bitmap.Config.HARDWARE, false))
        }
        val pool = Executors.newFixedThreadPool(8)
        val results = (0 until 32)
            .map { index -> pool.submit<Bitmap> { ThumbImageCropper.cropToFace(inputs[index % inputs.size], outputSize = 128) } }
            .map { it.get(60, TimeUnit.SECONDS) }
        pool.shutdown()
        results.forEach {
            assertEquals(128, it.width)
            assertEquals(128, it.height)
            assertEquals(source.getPixel(320, 240), it.getPixel(64, 64))
        }
    }
}
