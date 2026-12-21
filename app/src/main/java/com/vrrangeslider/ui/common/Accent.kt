package com.vrrangeslider.ui.common

import androidx.annotation.ColorRes
import com.vrrangeslider.R

enum class Accent(@param:ColorRes val start: Int, @param:ColorRes val end: Int) {
    Cobalt(R.color.cobalt, R.color.sky),
    Violet(R.color.violet, R.color.pink),
    Coral(R.color.coral, R.color.marigold),
    Marigold(R.color.marigold, R.color.coral),
    Teal(R.color.teal, R.color.sky),
    Pink(R.color.pink, R.color.violet),
    Sky(R.color.sky, R.color.cobalt),
}
