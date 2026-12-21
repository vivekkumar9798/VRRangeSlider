package com.vr.rangeslider.core.engine

data class ThumbPick(
    val thumbIndex: Int?,
    val isOnThumb: Boolean,
    val candidates: IntRange,
)
