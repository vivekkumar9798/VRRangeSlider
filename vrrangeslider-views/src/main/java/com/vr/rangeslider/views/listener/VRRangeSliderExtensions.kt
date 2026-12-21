package com.vr.rangeslider.views.listener

import com.vr.rangeslider.views.VRRangeSlider

inline fun VRRangeSlider.doOnValuesChanged(
    crossinline action: (values: List<Float>, fromUser: Boolean) -> Unit,
): OnValuesChangeListener = OnValuesChangeListener { _, values, fromUser -> action(values, fromUser) }
    .also(::addOnValuesChangeListener)

inline fun VRRangeSlider.doOnValueChanged(
    crossinline action: (value: Float, fromUser: Boolean) -> Unit,
): OnValuesChangeListener = OnValuesChangeListener { _, values, fromUser -> action(values.first(), fromUser) }
    .also(::addOnValuesChangeListener)

inline fun VRRangeSlider.doOnRangeChanged(
    crossinline action: (start: Float, end: Float, fromUser: Boolean) -> Unit,
): OnValuesChangeListener = OnValuesChangeListener { slider, _, fromUser ->
    action(slider.startValue, slider.endValue, fromUser)
}.also(::addOnValuesChangeListener)

inline fun VRRangeSlider.doOnRangesChanged(
    crossinline action: (ranges: List<ClosedFloatingPointRange<Float>>, fromUser: Boolean) -> Unit,
): OnValuesChangeListener = OnValuesChangeListener { slider, _, fromUser -> action(slider.ranges, fromUser) }
    .also(::addOnValuesChangeListener)

inline fun VRRangeSlider.doOnTracking(
    crossinline onStart: (thumbIndex: Int) -> Unit = {},
    crossinline onStop: (thumbIndex: Int) -> Unit = {},
): OnSliderTouchListener = object : OnSliderTouchListener {
    override fun onStartTracking(slider: VRRangeSlider, thumbIndex: Int) = onStart(thumbIndex)
    override fun onStopTracking(slider: VRRangeSlider, thumbIndex: Int) = onStop(thumbIndex)
}.also(::addOnSliderTouchListener)
