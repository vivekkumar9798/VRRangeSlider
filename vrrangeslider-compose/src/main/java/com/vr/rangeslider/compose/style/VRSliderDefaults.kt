package com.vr.rangeslider.compose.style

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vr.rangeslider.core.animation.SliderAnimation
import com.vr.rangeslider.core.format.RangeLabelFormatter
import com.vr.rangeslider.core.format.ValueFormatter
import com.vr.rangeslider.core.model.GradientSpan
import com.vr.rangeslider.core.model.CircularDirection
import com.vr.rangeslider.core.model.RangeColorProvider
import com.vr.rangeslider.core.model.ThumbShape
import com.vr.rangeslider.core.model.TickLabelPosition
import com.vr.rangeslider.core.model.TooltipMode
import com.vr.rangeslider.core.model.TrackImageMode

object VRSliderDefaults {

    val Primary: Color = Color(0xFF2747E8)

    fun track(
        primary: Color = Primary,
        height: Dp = 6.dp,
        activeHeight: Dp? = null,
        cornerRadius: Dp? = null,
        color: Color = primary.copy(alpha = 0.18f),
        activeColor: Color = primary,
        activeGradient: List<Color>? = null,
        gradientSpan: GradientSpan = GradientSpan.Track,
        rangeColors: RangeColorProvider? = null,
        highlightActiveRange: Boolean = true,
        activeImage: Painter? = null,
        activeImageMode: TrackImageMode = TrackImageMode.Stretch,
        blockedColor: Color = Color(0x33E5484D),
        blockedStripeColor: Color = Color(0x8CE5484D),
    ) = VRTrackStyle(
        height = height,
        activeHeight = activeHeight,
        cornerRadius = cornerRadius,
        color = color,
        activeColor = activeColor,
        activeGradient = activeGradient,
        gradientSpan = gradientSpan,
        rangeColors = rangeColors,
        highlightActiveRange = highlightActiveRange,
        activeImage = activeImage,
        activeImageMode = activeImageMode,
        blockedColor = blockedColor,
        blockedStripeColor = blockedStripeColor,
    )

    fun thumb(
        primary: Color = Primary,
        shape: ThumbShape = ThumbShape.Circle,
        width: Dp = 22.dp,
        height: Dp = width,
        cornerRadius: Dp = 6.dp,
        color: Color = Color.White,
        strokeColor: Color = primary,
        strokeWidth: Dp = 2.dp,
        elevation: Dp = 2.dp,
        pressedScale: Float = 1.15f,
        haloRadius: Dp = 20.dp,
        haloColor: Color = primary.copy(alpha = 0.18f),
        touchSize: Dp = 48.dp,
        painter: Painter? = null,
        icon: Painter? = null,
        image: Painter? = null,
        images: List<Painter?> = emptyList(),
        icons: List<Painter?> = emptyList(),
        iconTint: Color? = null,
        iconSize: Dp = 14.dp,
        tintWithRangeColor: Boolean = true,
    ) = VRThumbStyle(
        shape = shape,
        width = width,
        height = height,
        cornerRadius = cornerRadius,
        color = color,
        strokeColor = strokeColor,
        strokeWidth = strokeWidth,
        elevation = elevation,
        pressedScale = pressedScale,
        haloRadius = haloRadius,
        haloColor = haloColor,
        touchSize = touchSize,
        painter = painter,
        icon = icon,
        image = image,
        images = images,
        icons = icons,
        iconTint = iconTint,
        iconSize = iconSize,
        tintWithRangeColor = tintWithRangeColor,
    )

    fun tooltip(
        primary: Color = Primary,
        mode: TooltipMode = TooltipMode.WhileDragging,
        backgroundColor: Color = primary,
        textStyle: TextStyle = TextStyle(color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium),
        cornerRadius: Dp = 8.dp,
        paddingHorizontal: Dp = 10.dp,
        paddingVertical: Dp = 5.dp,
        arrowSize: Dp = 6.dp,
        margin: Dp = 4.dp,
        minWidth: Dp = 32.dp,
        merge: Boolean = true,
        rangeSeparator: String = " - ",
    ) = VRTooltipStyle(
        mode = mode,
        backgroundColor = backgroundColor,
        textStyle = textStyle,
        cornerRadius = cornerRadius,
        paddingHorizontal = paddingHorizontal,
        paddingVertical = paddingVertical,
        arrowSize = arrowSize,
        margin = margin,
        minWidth = minWidth,
        merge = merge,
        rangeSeparator = rangeSeparator,
    )

    fun ticks(
        primary: Color = Primary,
        showTicks: Boolean = false,
        size: Dp = 4.dp,
        color: Color = primary.copy(alpha = 0.5f),
        activeColor: Color = Color.White.copy(alpha = 0.7f),
        showLabels: Boolean = false,
        labels: List<String>? = null,
        labelEvery: Int = 1,
        labelTextStyle: TextStyle = TextStyle(color = Color(0xFF66708A), fontSize = 12.sp),
        activeLabelColor: Color? = null,
        labelMargin: Dp = 6.dp,
        labelPosition: TickLabelPosition = TickLabelPosition.Below,
        labelFormatter: ValueFormatter? = null,
    ) = VRTickStyle(
        showTicks = showTicks,
        size = size,
        color = color,
        activeColor = activeColor,
        showLabels = showLabels,
        labels = labels,
        labelEvery = labelEvery.coerceAtLeast(1),
        labelTextStyle = labelTextStyle,
        activeLabelColor = activeLabelColor,
        labelMargin = labelMargin,
        labelPosition = labelPosition,
        labelFormatter = labelFormatter,
    )

    fun style(
        primary: Color = Primary,
        track: VRTrackStyle = track(primary),
        thumb: VRThumbStyle = thumb(primary),
        tooltip: VRTooltipStyle = tooltip(primary),
        ticks: VRTickStyle = ticks(primary),
        valueFormatter: ValueFormatter = ValueFormatter.Default,
        hapticFeedback: Boolean = true,
        animation: SliderAnimation = SliderAnimation.Smooth,
        animationDurationMillis: Int? = null,
        histogram: VRHistogramStyle? = null,
        markers: VRMarkerStyle = markers(),
        limitHaptic: Boolean = true,
        rangeLabel: VRRangeLabelStyle? = null,
    ) = VRSliderStyle(
        track, thumb, tooltip, ticks, valueFormatter, hapticFeedback, animation, animationDurationMillis, histogram,
        markers, limitHaptic, rangeLabel,
    )

    /**
     * The label under the middle of each range. Pass it to [style] as `rangeLabel`. The text takes the
     * range's color unless [textStyle] sets one.
     */
    fun rangeLabel(
        formatter: RangeLabelFormatter = RangeLabelFormatter.width(),
        textStyle: TextStyle = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
        margin: Dp = 6.dp,
    ) = VRRangeLabelStyle(formatter, textStyle, margin)

    /** Style for the marker pins on the track and their labels. */
    fun markers(
        color: Color = Color(0xFF334155),
        width: Dp = 2.dp,
        height: Dp = 16.dp,
        labelTextStyle: TextStyle = TextStyle(color = Color(0xFF66708A), fontSize = 11.sp),
        labelMargin: Dp = 4.dp,
    ) = VRMarkerStyle(color, width, height, labelTextStyle, labelMargin)

    /** Style for [com.vr.rangeslider.compose.VRTrimmer]. */
    fun trimmer(
        handleColor: Color = Color(0xFFFFC233),
        gripColor: Color = Color(0xB31B1D29),
        stripColor: Color = Color(0xFF1F2230),
        dimColor: Color = Color(0x99000000),
        waveformColor: Color = Color.White.copy(alpha = 0.35f),
        waveformActiveColor: Color = Color.White,
        playheadColor: Color = Color.White,
        stripHeight: Dp = 56.dp,
        handleWidth: Dp = 16.dp,
        cornerRadius: Dp = 10.dp,
        borderWidth: Dp = 3.dp,
    ) = VRTrimmerStyle(
        handleColor = handleColor,
        gripColor = gripColor,
        stripColor = stripColor,
        dimColor = dimColor,
        waveformColor = waveformColor,
        waveformActiveColor = waveformActiveColor,
        playheadColor = playheadColor,
        stripHeight = stripHeight,
        handleWidth = handleWidth,
        cornerRadius = cornerRadius,
        borderWidth = borderWidth,
    )

    /** Style for [com.vr.rangeslider.compose.VRRangeInputs]. */
    fun inputs(
        primary: Color = Primary,
        textColor: Color = Color(0xFF1B1D29),
        labelColor: Color = textColor.copy(alpha = 0.6f),
        containerColor: Color = Color.Transparent,
        borderColor: Color = textColor.copy(alpha = 0.18f),
        focusedBorderColor: Color = primary,
        cornerRadius: Dp = 12.dp,
        separator: String = "-",
    ) = VRInputStyle(
        textStyle = TextStyle(color = textColor, fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
        labelStyle = TextStyle(color = labelColor, fontSize = 12.sp),
        containerColor = containerColor,
        borderColor = borderColor,
        focusedBorderColor = focusedBorderColor,
        cursorColor = primary,
        cornerRadius = cornerRadius,
        separator = separator,
    )

    fun histogram(
        values: List<Float>,
        primary: Color = Primary,
        height: Dp = 48.dp,
        margin: Dp = 6.dp,
        barSpacing: Dp = 2.dp,
        cornerRadius: Dp = 2.dp,
        color: Color = primary.copy(alpha = 0.18f),
        activeColor: Color = primary.copy(alpha = 0.7f),
        tooltipOverlap: Boolean = true,
    ) = VRHistogramStyle(
        values = values,
        height = height,
        margin = margin,
        barSpacing = barSpacing,
        cornerRadius = cornerRadius,
        color = color,
        activeColor = activeColor,
        tooltipOverlap = tooltipOverlap,
    )

    fun circular(
        primary: Color = Primary,
        startAngle: Float = 135f,
        sweepAngle: Float = 270f,
        direction: CircularDirection = CircularDirection.Clockwise,
        trackWidth: Dp = 12.dp,
        trackColor: Color = primary.copy(alpha = 0.16f),
        activeColor: Color = primary,
        activeGradient: List<Color>? = null,
        rangeColors: RangeColorProvider? = null,
        highlightActiveRange: Boolean = true,
        thumbSize: Dp = 26.dp,
        thumbColor: Color = Color.White,
        thumbStrokeColor: Color = primary,
        thumbStrokeWidth: Dp = 3.dp,
        thumbElevation: Dp = 2.dp,
        thumbPressedScale: Float = 1.15f,
        haloColor: Color = primary.copy(alpha = 0.18f),
        touchSize: Dp = 48.dp,
        icon: Painter? = null,
        image: Painter? = null,
        images: List<Painter?> = emptyList(),
        icons: List<Painter?> = emptyList(),
        iconTint: Color? = null,
        iconSize: Dp = 14.dp,
        tintThumbsWithRangeColor: Boolean = true,
        showTicks: Boolean = false,
        tickColor: Color = primary.copy(alpha = 0.5f),
        activeTickColor: Color = Color.White.copy(alpha = 0.8f),
        tickSize: Dp = 4.dp,
        valueFormatter: ValueFormatter = ValueFormatter.Default,
        rangeSeparator: String = " - ",
        centerTextStyle: TextStyle = TextStyle(color = Color(0xFF141B2D), fontSize = 28.sp, fontWeight = FontWeight.Bold),
        captionTextStyle: TextStyle = TextStyle(color = Color(0xFF66708A), fontSize = 13.sp),
        caption: String? = null,
        hapticFeedback: Boolean = true,
        animation: SliderAnimation = SliderAnimation.Smooth,
        animationDurationMillis: Int? = null,
        markers: VRMarkerStyle = markers(height = 20.dp, labelMargin = 6.dp),
        limitHaptic: Boolean = true,
    ) = VRCircularStyle(
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        direction = direction,
        trackWidth = trackWidth,
        trackColor = trackColor,
        activeColor = activeColor,
        activeGradient = activeGradient,
        rangeColors = rangeColors,
        highlightActiveRange = highlightActiveRange,
        thumbSize = thumbSize,
        thumbColor = thumbColor,
        thumbStrokeColor = thumbStrokeColor,
        thumbStrokeWidth = thumbStrokeWidth,
        thumbElevation = thumbElevation,
        thumbPressedScale = thumbPressedScale,
        haloColor = haloColor,
        touchSize = touchSize,
        icon = icon,
        image = image,
        images = images,
        icons = icons,
        iconTint = iconTint,
        iconSize = iconSize,
        tintThumbsWithRangeColor = tintThumbsWithRangeColor,
        showTicks = showTicks,
        tickColor = tickColor,
        activeTickColor = activeTickColor,
        tickSize = tickSize,
        valueFormatter = valueFormatter,
        rangeSeparator = rangeSeparator,
        centerTextStyle = centerTextStyle,
        captionTextStyle = captionTextStyle,
        caption = caption,
        hapticFeedback = hapticFeedback,
        animation = animation,
        animationDurationMillis = animationDurationMillis,
        markers = markers,
        limitHaptic = limitHaptic,
    )
}
