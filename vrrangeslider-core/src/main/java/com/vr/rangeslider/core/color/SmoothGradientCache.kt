package com.vr.rangeslider.core.color

class SmoothGradientCache {
    private var source: IntArray? = null
    private var smoothed: IntArray = IntArray(0)

    fun of(colors: IntArray): IntArray {
        if (source?.contentEquals(colors) != true) {
            source = colors.copyOf()
            smoothed = GradientColors.smooth(colors)
        }
        return smoothed
    }
}
