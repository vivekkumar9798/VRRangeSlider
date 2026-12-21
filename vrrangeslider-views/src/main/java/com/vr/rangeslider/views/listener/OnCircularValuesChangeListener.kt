package com.vr.rangeslider.views.listener

import com.vr.rangeslider.views.VRCircularRangeSlider

fun interface OnCircularValuesChangeListener {
    fun onValuesChanged(slider: VRCircularRangeSlider, values: List<Float>, fromUser: Boolean)
}
