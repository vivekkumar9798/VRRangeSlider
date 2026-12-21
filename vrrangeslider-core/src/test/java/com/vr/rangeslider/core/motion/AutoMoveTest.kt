package com.vr.rangeslider.core.motion

import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoMoveTest {

    @Test
    fun `moves linearly from start to target over the duration`() {
        val move = AutoMove(listOf(0f), listOf(100f), 10.seconds)
        assertEquals(0f, move.valuesAt(0)[0], 0.01f)
        assertEquals(50f, move.valuesAt(5_000)[0], 0.01f)
        assertEquals(100f, move.valuesAt(10_000)[0], 0.01f)
        assertEquals(100f, move.valuesAt(60_000)[0], 0.01f)
        assertTrue(move.isFinished(10_000))
    }

    @Test
    fun `minutes are supported`() {
        val move = AutoMove(listOf(540f), listOf(1080f), 2.minutes)
        assertEquals(810f, move.valuesAt(60_000)[0], 0.01f)
        assertFalse(move.isFinished(119_999))
    }

    @Test
    fun `reverse goes back and forth and never finishes`() {
        val move = AutoMove(listOf(0f, 10f), listOf(100f, 20f), 1.seconds, AutoMoveRepeat.Reverse)
        assertEquals(listOf(25f, 12.5f), move.valuesAt(1_750))
        assertFalse(move.isFinished(50_000))
    }

    @Test
    fun `restart jumps back to the start`() {
        val move = AutoMove(listOf(0f), listOf(100f), 1.seconds, AutoMoveRepeat.Restart)
        assertEquals(25f, move.valuesAt(1_250)[0], 0.01f)
    }

    @Test
    fun `rejects mismatched sizes and empty duration`() {
        assertThrows(IllegalArgumentException::class.java) { AutoMove(listOf(0f), listOf(1f, 2f), 1.seconds) }
        assertThrows(IllegalArgumentException::class.java) { AutoMove(listOf(0f), listOf(1f), 0.seconds) }
    }
}
