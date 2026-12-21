package com.vr.rangeslider.core.layout

import com.vr.rangeslider.core.model.CircularDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CircularGeometryTest {

    private val gauge = CircularGeometry.compute(200f, 200f, 0f, 0f, 0f, 0f, 20f, 135f, 270f)
    private val full = CircularGeometry.compute(200f, 200f, 0f, 0f, 0f, 0f, 20f, -90f, 360f)

    @Test
    fun `ring is centered and inset`() {
        assertEquals(100f, gauge.centerX, 1e-4f)
        assertEquals(100f, gauge.centerY, 1e-4f)
        assertEquals(80f, gauge.radius, 1e-4f)
    }

    @Test
    fun `fractions map to points on the arc`() {
        assertEquals(100f, full.xAt(0f), 1e-3f)
        assertEquals(20f, full.yAt(0f), 1e-3f)
        assertEquals(180f, full.xAt(0.25f), 1e-3f)
        assertEquals(100f, full.yAt(0.25f), 1e-3f)
        assertEquals(0.5f, gauge.fractionAt(100f, 0f), 1e-3f)
    }

    @Test
    fun `points in the gauge gap snap to the closer end`() {
        assertEquals(0f, gauge.fractionAt(80f, 190f), 0f)
        assertEquals(1f, gauge.fractionAt(120f, 190f), 0f)
    }

    @Test
    fun `full circle does not jump across the seam while dragging`() {
        assertEquals(1f, full.fractionAt(110f, 10f, previous = 0.97f), 0f)
        assertEquals(0f, full.fractionAt(90f, 10f, previous = 0.03f), 0f)
        assertTrue(full.fractionAt(110f, 10f) < 0.1f)
    }

    @Test
    fun `distance from ring is measured radially`() {
        assertEquals(0f, full.distanceFromRing(100f, 20f), 1e-3f)
        assertEquals(80f, full.distanceFromRing(100f, 100f), 1e-3f)
    }

    @Test
    fun `anticlockwise runs the other way round`() {
        val g = CircularGeometry(100f, 100f, 50f, -90f, 360f, CircularDirection.Anticlockwise)
        assertEquals(50f, g.xAt(0.25f), 0.01f)
        assertEquals(100f, g.yAt(0.25f), 0.01f)
        assertEquals(0.25f, g.fractionAt(50f, 100f), 0.001f)
        assertEquals(0.75f, g.fractionAt(150f, 100f), 0.001f)
    }
}
