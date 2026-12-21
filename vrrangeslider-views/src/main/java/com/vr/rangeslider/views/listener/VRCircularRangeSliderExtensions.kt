package com.vr.rangeslider.views.listener

import com.vr.rangeslider.views.VRCircularRangeSlider

inline fun VRCircularRangeSlider.doOnValuesChanged(
    crossinline action: (values: List<Float>, fromUser: Boolean) -> Unit,
): OnCircularValuesChangeListener = OnCircularValuesChangeListener { _, values, fromUser -> action(values, fromUser) }
    .also(::addOnValuesChangeListener)

inline fun VRCircularRangeSlider.doOnRangeChanged(
    crossinline action: (start: Float, end: Float, fromUser: Boolean) -> Unit,
): OnCircularValuesChangeListener = OnCircularValuesChangeListener { slider, _, fromUser ->
    action(slider.startValue, slider.endValue, fromUser)
}.also(::addOnValuesChangeListener)

inline fun VRCircularRangeSlider.doOnTracking(
    crossinline onStart: (thumbIndex: Int) -> Unit = {},
    crossinline onStop: (thumbIndex: Int) -> Unit = {},
): OnCircularTouchListener = object : OnCircularTouchListener {
    override fun onStartTracking(slider: VRCircularRangeSlider, thumbIndex: Int) = onStart(thumbIndex)

    override fun onStopTracking(slider: VRCircularRangeSlider, thumbIndex: Int) = onStop(thumbIndex)
}.also(::addOnSliderTouchListener)
