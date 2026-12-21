package com.vr.rangeslider.views.listener

import com.vr.rangeslider.views.VRCircularRangeSlider

interface OnCircularTouchListener {
    fun onStartTracking(slider: VRCircularRangeSlider, thumbIndex: Int) {}

    fun onStopTracking(slider: VRCircularRangeSlider, thumbIndex: Int) {}
}
