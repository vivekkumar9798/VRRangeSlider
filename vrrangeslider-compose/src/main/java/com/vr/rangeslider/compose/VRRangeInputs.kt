package com.vr.rangeslider.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vr.rangeslider.compose.style.VRInputStyle
import com.vr.rangeslider.compose.style.VRSliderDefaults
import com.vr.rangeslider.core.format.ValueFormatter
import com.vr.rangeslider.core.format.ValueParser
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderSpec

/**
 * Two text boxes for the start and end of a range. Share [value] with a [VRRangeSlider] to keep both in step:
 * dragging updates the boxes, and a typed value is applied when the user presses Next or Done or leaves the box.
 *
 * Typed values follow the same rules as the slider: they are kept inside [valueRange], snapped to [stepSize],
 * kept in order with [minSeparation] and [maxSeparation], and kept out of [blockedRanges]. Pass the same values
 * you pass to the slider.
 */
@Composable
fun VRRangeInputs(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    stepSize: Float = 0f,
    minSeparation: Float = 0f,
    maxSeparation: Float = 0f,
    blockedRanges: List<ClosedFloatingPointRange<Float>> = emptyList(),
    enabled: Boolean = true,
    startLabel: String = "Min",
    endLabel: String = "Max",
    prefix: String = "",
    suffix: String = "",
    formatter: ValueFormatter = ValueFormatter.Default,
    parser: ValueParser = ValueParser.Default,
    style: VRInputStyle = VRSliderDefaults.inputs(),
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val spec = remember(valueRange, stepSize, minSeparation, maxSeparation, blockedRanges) {
        SliderSpec(
            valueFrom = valueRange.start,
            valueTo = valueRange.endInclusive,
            stepSize = stepSize,
            mode = SliderMode.Range,
            minSeparation = minSeparation,
            maxSeparation = maxSeparation,
            blockedRanges = blockedRanges,
        )
    }
    val values = remember(value, spec) { spec.normalize(listOf(value.start, value.endInclusive)) }
    val currentValues by rememberUpdatedState(values)
    val currentOnChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)

    fun commit(index: Int, text: String): Float {
        val now = currentValues
        val typed = parser.parse(text) ?: return now[index]
        val next = spec.moveThumb(now, index, typed)
        if (next != now) {
            currentOnChange(next[0]..next[1])
            currentOnFinished?.invoke()
        }
        return next[index]
    }

    Row(
        modifier = modifier.alpha(if (enabled) 1f else 0.38f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RangeInputField(
            label = startLabel,
            value = values[0],
            formatter = formatter,
            prefix = prefix,
            suffix = suffix,
            enabled = enabled,
            style = style,
            imeAction = ImeAction.Next,
            onCommit = { commit(0, it) },
            modifier = Modifier.weight(1f),
        )
        BasicText(style.separator, Modifier.padding(horizontal = style.spacing), style = style.labelStyle)
        RangeInputField(
            label = endLabel,
            value = values[1],
            formatter = formatter,
            prefix = prefix,
            suffix = suffix,
            enabled = enabled,
            style = style,
            imeAction = ImeAction.Done,
            onCommit = { commit(1, it) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun RangeInputField(
    label: String,
    value: Float,
    formatter: ValueFormatter,
    prefix: String,
    suffix: String,
    enabled: Boolean,
    style: VRInputStyle,
    imeAction: ImeAction,
    onCommit: (String) -> Float,
    modifier: Modifier,
) {
    var text by remember { mutableStateOf(formatter.format(value)) }
    var edited by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    // Follow the slider until the user starts typing in this box.
    LaunchedEffect(value, formatter) { if (!edited) text = formatter.format(value) }

    fun commit() {
        if (!edited) return
        val applied = onCommit(text)
        text = formatter.format(applied)
        edited = false
    }

    val shape = RoundedCornerShape(style.cornerRadius)
    BasicTextField(
        value = text,
        onValueChange = {
            text = it
            edited = true
        },
        modifier = modifier
            .onFocusChanged {
                val wasFocused = focused
                focused = it.isFocused
                if (wasFocused && !it.isFocused) commit()
            }
            .semantics { contentDescription = label },
        enabled = enabled,
        singleLine = true,
        textStyle = style.textStyle,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onNext = {
                commit()
                focusManager.moveFocus(FocusDirection.Next)
            },
            onDone = {
                commit()
                focusManager.clearFocus()
            },
        ),
        cursorBrush = SolidColor(style.cursorColor),
        decorationBox = { inner ->
            Column(
                Modifier
                    .background(style.containerColor, shape)
                    .border(
                        width = if (focused) style.focusedBorderWidth else style.borderWidth,
                        color = if (focused) style.focusedBorderColor else style.borderColor,
                        shape = shape,
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                BasicText(label, style = style.labelStyle)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (prefix.isNotEmpty()) BasicText(prefix, style = style.textStyle)
                    Box(Modifier.weight(1f)) { inner() }
                    if (suffix.isNotEmpty()) BasicText(suffix, style = style.textStyle)
                }
            }
        },
    )
}
