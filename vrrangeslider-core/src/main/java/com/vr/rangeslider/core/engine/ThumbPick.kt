package com.vr.rangeslider.core.engine

data class ThumbPick(
    val thumbIndex: Int?,
    val isOnThumb: Boolean,
    val candidates: IntRange,
    /** Set when the touch landed inside a draggable range: a drag moves that whole range. */
    val rangeIndex: Int? = null,
)
