package com.vr.rangeslider.views.listener

import com.vr.rangeslider.views.VRRangeSlider

fun interface OnThumbTrackingListener {
    fun onTracking(slider: VRRangeSlider, thumbIndex: Int)
}
