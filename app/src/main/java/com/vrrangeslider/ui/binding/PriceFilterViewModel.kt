package com.vrrangeslider.ui.binding

import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.vr.rangeslider.core.format.ValueFormatter
import com.vrrangeslider.ui.common.SliderReadouts

class PriceFilterViewModel : ViewModel() {

    val maxBound = 2000f
    val minPrice = MutableLiveData(DEFAULT_MIN)
    val maxPrice = MutableLiveData(DEFAULT_MAX)
    val lastEvent = MutableLiveData("")
    val priceFormatter: ValueFormatter = SliderReadouts.money

    val summary = MediatorLiveData<String>().apply {
        fun update() {
            value = SliderReadouts.budget(minPrice.value ?: 0f, maxPrice.value ?: 0f)
        }
        addSource(minPrice) { update() }
        addSource(maxPrice) { update() }
    }

    fun selectBasic() = select(0f, 500f)

    fun selectPremium() = select(1200f, 2000f)

    fun reset() = select(DEFAULT_MIN, DEFAULT_MAX)

    fun onTrackingStopped(thumbIndex: Int) {
        lastEvent.value = if (thumbIndex == 0) RELEASED_START else RELEASED_END
    }

    private fun select(min: Float, max: Float) {
        minPrice.value = min
        maxPrice.value = max
        lastEvent.value = SET_FROM_VIEW_MODEL
    }

    private companion object {
        const val DEFAULT_MIN = 300f
        const val DEFAULT_MAX = 1500f
        const val SET_FROM_VIEW_MODEL = "Set from the ViewModel"
        const val RELEASED_START = "You released the start thumb"
        const val RELEASED_END = "You released the end thumb"
    }
}
