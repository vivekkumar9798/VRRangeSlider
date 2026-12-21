package com.vr.rangeslider.views.listener

import com.vr.rangeslider.views.VRRangeSlider

interface OnSliderTouchListener {
    fun onStartTracking(slider: VRRangeSlider, thumbIndex: Int) {}
    fun onStopTracking(slider: VRRangeSlider, thumbIndex: Int) {}
}
