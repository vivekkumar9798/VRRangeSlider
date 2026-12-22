package com.vr.rangeslider.views.input

import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import com.vr.rangeslider.core.format.ValueFormatter
import com.vr.rangeslider.core.format.ValueParser
import com.vr.rangeslider.views.VRRangeSlider
import com.vr.rangeslider.views.listener.OnValuesChangeListener

/**
 * Keeps two text boxes in step with a [VRRangeSlider]. Dragging updates the boxes, and a typed value is
 * applied when the user presses an IME action (Next, Done) or leaves the box. Typed values follow the
 * slider's rules: range, steps, separation and blocked zones. Call [unbind] to stop.
 *
 * The binding sets each box's editor action listener; a focus listener that was already set keeps working.
 */
class RangeInputBinding internal constructor(
    private val slider: VRRangeSlider,
    private val startInput: EditText,
    private val endInput: EditText,
    private val formatter: ValueFormatter,
    private val parser: ValueParser,
    private val rangeIndex: Int,
) {
    private val fields = listOf(Field(startInput, 0), Field(endInput, 1))

    private val sliderListener = OnValuesChangeListener { _, _, _ -> fields.forEach { if (!it.edited) it.show() } }

    init {
        slider.addOnValuesChangeListener(sliderListener)
        fields.forEach { it.attach() }
    }

    fun unbind() {
        slider.removeOnValuesChangeListener(sliderListener)
        fields.forEach { it.detach() }
    }

    private fun thumbIndex(slot: Int): Int {
        val first = if (slider.spec.isIndependent) 0 else rangeIndex * 2
        return (first + slot).coerceAtMost(slider.values.lastIndex)
    }

    private inner class Field(val input: EditText, val slot: Int) : TextWatcher {
        var edited = false
        private var updating = false
        private var previousFocus: View.OnFocusChangeListener? = null

        fun attach() {
            show()
            input.addTextChangedListener(this)
            previousFocus = input.onFocusChangeListener
            input.setOnFocusChangeListener { view, hasFocus ->
                if (!hasFocus) commit()
                previousFocus?.onFocusChange(view, hasFocus)
            }
            input.setOnEditorActionListener { _, _, _ ->
                commit()
                false
            }
        }

        fun detach() {
            input.removeTextChangedListener(this)
            input.onFocusChangeListener = previousFocus
            input.setOnEditorActionListener(null)
        }

        fun show() {
            updating = true
            input.setText(formatter.format(slider.values[thumbIndex(slot)]))
            updating = false
            edited = false
        }

        fun commit() {
            if (!edited) return
            val index = thumbIndex(slot)
            parser.parse(input.text.toString())?.let { slider.setThumbFromUser(index, it) }
            show()
        }

        override fun afterTextChanged(s: Editable?) {
            if (!updating) edited = true
        }

        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
    }
}

/**
 * Links [startInput] and [endInput] to the range [rangeIndex] of this slider (or to the two thumbs of a dual
 * slider). See [RangeInputBinding].
 */
fun VRRangeSlider.bindRangeInputs(
    startInput: EditText,
    endInput: EditText,
    formatter: ValueFormatter = ValueFormatter.Default,
    parser: ValueParser = ValueParser.Default,
    rangeIndex: Int = 0,
): RangeInputBinding = RangeInputBinding(this, startInput, endInput, formatter, parser, rangeIndex)
