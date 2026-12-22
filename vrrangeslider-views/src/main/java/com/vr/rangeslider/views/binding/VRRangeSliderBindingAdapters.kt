package com.vr.rangeslider.views.binding

import androidx.databinding.BindingAdapter
import androidx.databinding.InverseBindingAdapter
import androidx.databinding.InverseBindingListener
import androidx.databinding.adapters.ListenerUtil
import com.vr.rangeslider.core.format.ValueFormatter
import com.vr.rangeslider.core.model.RangeColorProvider
import com.vr.rangeslider.core.model.SliderMarker
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.TooltipMode
import com.vr.rangeslider.views.R
import com.vr.rangeslider.views.VRRangeSlider
import com.vr.rangeslider.views.listener.OnValuesChangeListener
import com.vr.rangeslider.views.listener.OnSliderTouchListener
import com.vr.rangeslider.views.listener.OnThumbTrackingListener

@BindingAdapter(
    value = [
        "vrs_valueFrom",
        "vrs_valueTo",
        "vrs_stepSize",
        "vrs_minSeparation",
        "vrs_maxSeparation",
        "vrs_startValue",
        "vrs_endValue",
        "vrs_value",
    ],
    requireAll = false,
)
fun setSliderValues(
    slider: VRRangeSlider,
    valueFrom: Float?,
    valueTo: Float?,
    stepSize: Float?,
    minSeparation: Float?,
    maxSeparation: Float?,
    startValue: Float?,
    endValue: Float?,
    value: Float?,
) {
    val spec = slider.spec.copy(
        valueFrom = valueFrom ?: slider.valueFrom,
        valueTo = valueTo ?: slider.valueTo,
        stepSize = stepSize ?: slider.stepSize,
        minSeparation = minSeparation ?: slider.minSeparation,
        maxSeparation = maxSeparation ?: slider.maxSeparation,
    )
    if (spec != slider.spec) slider.spec = spec
    val start = startValue ?: slider.startValue
    val end = value ?: endValue ?: slider.endValue
    if (start == slider.startValue && end == slider.endValue) return
    if (slider.spec.isSingleThumb) slider.value = end else slider.setValues(start, end)
}

@InverseBindingAdapter(attribute = "vrs_startValue")
fun getStartValue(slider: VRRangeSlider): Float = slider.startValue

@InverseBindingAdapter(attribute = "vrs_endValue")
fun getEndValue(slider: VRRangeSlider): Float = slider.endValue

@InverseBindingAdapter(attribute = "vrs_value")
fun getValue(slider: VRRangeSlider): Float = slider.value

@BindingAdapter("vrs_values")
fun setValuesList(slider: VRRangeSlider, values: List<Float>?) {
    if (values != null && values != slider.values) slider.setValues(values)
}

@InverseBindingAdapter(attribute = "vrs_values")
fun getValuesList(slider: VRRangeSlider): List<Float> = slider.values

@BindingAdapter("vrs_histogramValues")
fun setHistogramValues(slider: VRRangeSlider, values: List<Float>?) {
    val data = values.orEmpty()
    if (data != slider.histogram) slider.histogram = data
}

@BindingAdapter("vrs_blockedRangeList")
fun setBlockedRanges(slider: VRRangeSlider, ranges: List<ClosedFloatingPointRange<Float>>?) {
    val data = ranges.orEmpty()
    if (data != slider.blockedRanges) slider.blockedRanges = data
}

@BindingAdapter("vrs_markerList")
fun setMarkers(slider: VRRangeSlider, markers: List<SliderMarker>?) {
    val data = markers.orEmpty()
    if (data != slider.markers) slider.markers = data
}

@BindingAdapter("vrs_rangeColorProvider")
fun setRangeColorProvider(slider: VRRangeSlider, provider: RangeColorProvider?) {
    slider.rangeColors = provider
}

@BindingAdapter(
    value = [
        "vrs_startValueAttrChanged",
        "vrs_endValueAttrChanged",
        "vrs_valueAttrChanged",
        "vrs_valuesAttrChanged",
        "vrs_onValuesChange",
    ],
    requireAll = false,
)
fun setRangeListeners(
    slider: VRRangeSlider,
    startChanged: InverseBindingListener?,
    endChanged: InverseBindingListener?,
    valueChanged: InverseBindingListener?,
    valuesChanged: InverseBindingListener?,
    onValuesChange: OnValuesChangeListener?,
) {
    val inverse = listOfNotNull(startChanged, endChanged, valueChanged, valuesChanged)
    val listener = if (inverse.isNotEmpty() || onValuesChange != null) {
        OnValuesChangeListener { view, values, fromUser ->
            onValuesChange?.onValuesChanged(view, values, fromUser)
            inverse.forEach { it.onChange() }
        }
    } else {
        null
    }
    val previous = ListenerUtil.trackListener(slider, listener, R.id.vrs_binding_range_listener)
    previous?.let(slider::removeOnValuesChangeListener)
    listener?.let(slider::addOnValuesChangeListener)
}

@BindingAdapter("vrs_sliderMode")
fun setMode(slider: VRRangeSlider, mode: SliderMode) {
    if (slider.mode != mode) slider.mode = mode
}

@BindingAdapter("vrs_tooltipVisibility")
fun setTooltipMode(slider: VRRangeSlider, mode: TooltipMode) {
    slider.tooltipMode = mode
}

@BindingAdapter("vrs_valueFormatter")
fun setValueFormatter(slider: VRRangeSlider, formatter: ValueFormatter?) {
    slider.valueFormatter = formatter ?: ValueFormatter.Default
}

@BindingAdapter(value = ["vrs_onTrackingStart", "vrs_onTrackingStop"], requireAll = false)
fun setTrackingListeners(
    slider: VRRangeSlider,
    onStart: OnThumbTrackingListener?,
    onStop: OnThumbTrackingListener?,
) {
    val listener = if (onStart != null || onStop != null) {
        object : OnSliderTouchListener {
            override fun onStartTracking(slider: VRRangeSlider, thumbIndex: Int) {
                onStart?.onTracking(slider, thumbIndex)
            }

            override fun onStopTracking(slider: VRRangeSlider, thumbIndex: Int) {
                onStop?.onTracking(slider, thumbIndex)
            }
        }
    } else {
        null
    }
    val previous = ListenerUtil.trackListener<OnSliderTouchListener>(slider, listener, R.id.vrs_binding_touch_listener)
    previous?.let(slider::removeOnSliderTouchListener)
    listener?.let(slider::addOnSliderTouchListener)
}
