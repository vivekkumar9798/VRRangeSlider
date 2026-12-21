package com.vr.rangeslider.core.color

enum class SliderGradient(vararg stops: Long) {
    Ocean(0xFF1D4ED8, 0xFF0EA5E9, 0xFF2DD4BF),
    Sunset(0xFFF59E0B, 0xFFF97316, 0xFFE11D48),
    Aurora(0xFF22C55E, 0xFF14B8A6, 0xFF6366F1),
    Twilight(0xFF4338CA, 0xFF7C3AED, 0xFFDB2777),
    Mint(0xFF10B981, 0xFF34D399, 0xFFA3E635),
    Ember(0xFFFACC15, 0xFFF97316, 0xFFDC2626),
    Berry(0xFF9333EA, 0xFFC026D3, 0xFFF43F5E),
    Lagoon(0xFF0891B2, 0xFF06B6D4, 0xFF67E8F9),
    Heat(0xFF16A34A, 0xFFEAB308, 0xFFDC2626),
    Graphite(0xFF334155, 0xFF64748B, 0xFF94A3B8),
    ;

    val colors: IntArray = IntArray(stops.size) { stops[it].toInt() }

    val smoothColors: IntArray get() = GradientColors.smooth(colors)

    fun colorAt(fraction: Float): Int = GradientColors.sample(colors, fraction)
}
