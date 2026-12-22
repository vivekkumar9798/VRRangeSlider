package com.vr.rangeslider.core.engine

import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderSpec

/** The jump keys a slider understands besides the arrows. */
enum class SliderJump { Home, End, PageUp, PageDown }

/**
 * Values after pressing [jump] on thumb [thumb]. Home and End go to the track ends, Page Up and Page Down
 * move a tenth of the track. With [wholeRange] (Shift held) on a draggable range the whole range moves
 * and keeps its width. Thumbs still respect separation, blocked zones and the other thumbs.
 */
fun SliderSpec.jump(values: List<Float>, thumb: Int, jump: SliderJump, wholeRange: Boolean = false): List<Float> {
    if (thumb !in values.indices) return values
    if (wholeRange && rangeDraggable && mode == SliderMode.Range) {
        val range = rangeIndexOf(thumb)
        val start = values.getOrNull(range * 2) ?: return values
        val end = values.getOrNull(range * 2 + 1) ?: return values
        val target = when (jump) {
            SliderJump.Home -> valueFrom
            SliderJump.End -> valueTo - (end - start)
            SliderJump.PageUp -> pageFrom(start, +1)
            SliderJump.PageDown -> pageFrom(start, -1)
        }
        return moveRange(values, range, target)
    }
    val target = when (jump) {
        SliderJump.Home -> valueFrom
        SliderJump.End -> valueTo
        SliderJump.PageUp -> pageFrom(values[thumb], +1)
        SliderJump.PageDown -> pageFrom(values[thumb], -1)
    }
    return moveThumb(values, thumb, target)
}
