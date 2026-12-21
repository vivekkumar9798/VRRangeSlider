package com.vr.rangeslider.views.listener

import com.vr.rangeslider.views.VRRangeSlider

fun interface OnValuesChangeListener {
    fun onValuesChanged(slider: VRRangeSlider, values: List<Float>, fromUser: Boolean)
}
