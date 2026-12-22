package com.vrrangeslider.ui.compose.demos

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vr.rangeslider.compose.VRCenteredSlider
import com.vr.rangeslider.compose.VRCircularRangeSlider
import com.vr.rangeslider.compose.VRCircularSlider
import com.vr.rangeslider.compose.VRDualSlider
import com.vr.rangeslider.compose.VRMultiRangeSlider
import com.vr.rangeslider.compose.VRRangeInputs
import com.vr.rangeslider.compose.VRTrimmer
import com.vr.rangeslider.compose.VRRangeSlider
import com.vr.rangeslider.compose.VRSlider
import com.vr.rangeslider.compose.motion.AutoMoveEffect
import com.vr.rangeslider.compose.style.VRSliderDefaults
import com.vr.rangeslider.compose.style.VRSliderStyle
import com.vr.rangeslider.compose.style.VRThumbStyle
import com.vr.rangeslider.compose.style.VRTickStyle
import com.vr.rangeslider.compose.style.VRTooltipStyle
import com.vr.rangeslider.compose.style.VRTrackStyle
import com.vr.rangeslider.compose.style.toBrush
import com.vr.rangeslider.compose.style.toColors
import com.vr.rangeslider.core.animation.SliderAnimation
import com.vr.rangeslider.core.color.SliderGradient
import com.vr.rangeslider.core.format.RangeLabelFormatter
import com.vr.rangeslider.core.format.ValueFormatter
import com.vr.rangeslider.core.image.ThumbImageCropper
import com.vr.rangeslider.core.model.CircularDirection
import com.vr.rangeslider.core.model.GradientSpan
import com.vr.rangeslider.core.model.RangeColorProvider
import com.vr.rangeslider.core.model.SliderOrientation
import com.vr.rangeslider.core.model.SliderScale
import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.SnapMode
import com.vr.rangeslider.core.model.ThumbCollision
import com.vr.rangeslider.core.model.ThumbShape
import com.vr.rangeslider.core.model.TickLabelPosition
import com.vr.rangeslider.core.model.TooltipMode
import com.vr.rangeslider.core.model.TrackImageMode
import com.vrrangeslider.R
import com.vrrangeslider.ui.common.Accent
import com.vrrangeslider.ui.common.DemoFrames
import com.vrrangeslider.ui.common.SliderReadouts
import com.vrrangeslider.ui.compose.components.SliderSection
import com.vrrangeslider.ui.compose.theme.ShowcaseColors
import com.vrrangeslider.ui.compose.theme.Sora
import com.vrrangeslider.util.ThumbPhotoLoader
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SliderDemos {

    val all: List<@Composable () -> Unit> = listOf(
        { RadiusDemo() },
        { BudgetDemo() },
        { SplitShiftDemo() },
        { AdjustmentDemo() },
        { CrewDemo() },
        { RatingDemo() },
        { HoursDemo() },
        { DistanceDemo() },
        { UrgencyDemo() },
        { PackageDemo() },
        { ExperienceDemo() },
        { ImageDemo() },
        { DialsDemo() },
        { PhotoDemo() },
        { DualDemo() },
        { PriceFilterDemo() },
        { StayDemo() },
        { FileSizeDemo() },
        { BookingDemo() },
        { SalaryDemo() },
        { ThermostatDemo() },
        { PriceInputsDemo() },
        { VideoTrimDemo() },
        { VoiceTrimDemo() },
        { AutoMoveDemo() },
        { GradientsDemo() },
        { FloorsDemo() },
        { PlanDemo() },
    )
}

private val tooltipText = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = ShowcaseColors.Mist)
private val tickText = TextStyle(fontFamily = Sora, fontSize = 10.sp, color = ShowcaseColors.Slate)

private fun showcaseStyle(
    primary: Color = ShowcaseColors.Cobalt,
    trackHeight: Float = 8f,
    tooltipMode: TooltipMode = TooltipMode.Never,
    tooltipColor: Color = ShowcaseColors.Ink,
    build: StyleBuilder.() -> Unit = {},
): VRSliderStyle {
    val builder = StyleBuilder(primary, trackHeight, tooltipMode, tooltipColor).apply(build)
    return VRSliderDefaults.style(
        primary = primary,
        track = builder.track ?: VRSliderDefaults.track(primary, height = trackHeight.dp),
        thumb = builder.thumb ?: VRSliderDefaults.thumb(primary, width = 24.dp, strokeWidth = 3.dp),
        tooltip = builder.tooltip ?: VRSliderDefaults.tooltip(
            primary,
            mode = tooltipMode,
            backgroundColor = tooltipColor,
            textStyle = tooltipText,
            cornerRadius = 10.dp,
        ),
        ticks = builder.ticks ?: VRSliderDefaults.ticks(primary, labelTextStyle = tickText, activeLabelColor = primary),
        valueFormatter = builder.formatter,
        animation = builder.animation,
        histogram = builder.histogram,
        rangeLabel = builder.rangeLabel?.let { VRSliderDefaults.rangeLabel(it, textStyle = rangeLabelText) },
    )
}

private class StyleBuilder(
    val primary: Color,
    val trackHeight: Float,
    val tooltipMode: TooltipMode,
    val tooltipColor: Color,
) {
    var track: VRTrackStyle? = null
    var thumb: VRThumbStyle? = null
    var tooltip: VRTooltipStyle? = null
    var ticks: VRTickStyle? = null
    var formatter: ValueFormatter = ValueFormatter.Default
    var animation: SliderAnimation = SliderAnimation.Smooth
    var histogram: com.vr.rangeslider.compose.style.VRHistogramStyle? = null
    var rangeLabel: RangeLabelFormatter? = null
}

private val rangeLabelText = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)

@Composable
private fun RadiusDemo() {
    var radius by rememberSaveable { mutableFloatStateOf(15f) }
    SliderSection(
        accent = Accent.Cobalt,
        icon = R.drawable.ic_near_me,
        stringResource(R.string.title_radius),
        stringResource(R.string.type_single),
        stringResource(R.string.desc_radius),
        SliderReadouts.radius(radius),
    ) { drag ->
        VRSlider(
            value = radius,
            onValueChange = { radius = it },
            valueRange = 1f..50f,
            stepSize = 1f,
            contentDescription = stringResource(R.string.title_radius),
            onTrackingStart = drag.onStart,
            onTrackingStop = drag.onStop,
            style = showcaseStyle {
                thumb = VRSliderDefaults.thumb(primary, width = 24.dp, color = primary, strokeWidth = 0.dp)
                formatter = SliderReadouts.kilometres
            },
        )
    }
}

@Composable
private fun BudgetDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(800f, 2400f)) }
    SliderSection(
        accent = Accent.Coral,
        icon = R.drawable.ic_payments,
        stringResource(R.string.title_budget),
        stringResource(R.string.type_range),
        stringResource(R.string.desc_budget),
        SliderReadouts.budget(values[0], values[1]),
    ) { drag ->
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            valueRange = 0f..5000f,
            stepSize = 50f,
            contentDescription = stringResource(R.string.title_budget),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(tooltipMode = TooltipMode.Always, tooltipColor = ShowcaseColors.Coral) {
                track = VRSliderDefaults.track(
                    primary,
                    height = trackHeight.dp,
                    activeGradient = SliderGradient.Sunset.toColors(),
                    gradientSpan = GradientSpan.ActiveRange,
                )
                thumb = VRSliderDefaults.thumb(primary, width = 24.dp, strokeWidth = 3.dp, strokeColor = ShowcaseColors.Coral)
                formatter = SliderReadouts.money
            },
        )
    }
}

@Composable
private fun SplitShiftDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(420f, 660f, 840f, 1140f)) }
    SliderSection(
        accent = Accent.Teal,
        icon = R.drawable.ic_calendar_month,
        stringResource(R.string.title_split),
        stringResource(R.string.type_multi),
        stringResource(R.string.desc_split),
        SliderReadouts.split(values),
    ) { drag ->
        VRMultiRangeSlider(
            ranges = values.chunked(2).map { it[0]..it[1] },
            onRangesChange = { ranges -> values = ranges.flatMap { listOf(it.start, it.endInclusive) } },
            valueRange = 0f..1440f,
            stepSize = 30f,
            minSeparation = 30f,
            contentDescription = stringResource(R.string.title_split),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle {
                track = VRSliderDefaults.track(
                    primary,
                    height = trackHeight.dp,
                    rangeColors = RangeColorProvider.cycle(ShowcaseColors.Cobalt.toArgb(), ShowcaseColors.Marigold.toArgb()),
                )
                ticks = VRSliderDefaults.ticks(primary, showLabels = true, labelEvery = 12, labelTextStyle = tickText)
                formatter = SliderReadouts.clock
            },
        )
    }
}

@Composable
private fun AdjustmentDemo() {
    var adjustment by rememberSaveable { mutableFloatStateOf(10f) }
    val coral = ShowcaseColors.Coral.toArgb()
    val teal = ShowcaseColors.Teal.toArgb()
    SliderSection(
        accent = Accent.Coral,
        icon = R.drawable.ic_percent,
        stringResource(R.string.title_adjust),
        stringResource(R.string.type_centered),
        stringResource(R.string.desc_adjust),
        SliderReadouts.adjustment(adjustment),
    ) { drag ->
        VRCenteredSlider(
            value = adjustment,
            onValueChange = { adjustment = it },
            valueRange = -50f..50f,
            anchor = 0f,
            stepSize = 5f,
            contentDescription = stringResource(R.string.title_adjust),
            onTrackingStart = drag.onStart,
            onTrackingStop = drag.onStop,
            style = showcaseStyle {
                track = VRSliderDefaults.track(
                    primary,
                    height = trackHeight.dp,
                    rangeColors = RangeColorProvider { _, start, end -> if (start < 0.5f && end <= 0.5f) coral else teal },
                )
                ticks = VRSliderDefaults.ticks(primary, showTicks = true)
                formatter = SliderReadouts.percent
            },
        )
    }
}

@Composable
private fun CrewDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(2f, 4f)) }
    SliderSection(
        accent = Accent.Sky,
        icon = R.drawable.ic_group,
        stringResource(R.string.title_crew),
        stringResource(R.string.type_stepped),
        stringResource(R.string.desc_crew),
        SliderReadouts.crew(values[0], values[1]),
    ) { drag ->
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            valueRange = 1f..12f,
            stepSize = 1f,
            minSeparation = 1f,
            collision = ThumbCollision.Push,
            snapMode = SnapMode.OnRelease,
            contentDescription = stringResource(R.string.title_crew),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(tooltipMode = TooltipMode.WhileDragging) {
                thumb = VRSliderDefaults.thumb(
                    primary,
                    shape = ThumbShape.RoundedRect,
                    width = 34.dp,
                    height = 22.dp,
                    cornerRadius = 11.dp,
                    strokeWidth = 3.dp,
                )
                ticks = VRSliderDefaults.ticks(primary, showTicks = true)
                formatter = SliderReadouts.plainFormatter
            },
        )
    }
}

@Composable
private fun RatingDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(2f, 4f)) }
    SliderSection(
        accent = Accent.Marigold,
        icon = R.drawable.ic_star,
        stringResource(R.string.title_rating),
        stringResource(R.string.type_discrete),
        stringResource(R.string.desc_rating),
        SliderReadouts.rating(values[0], values[1]),
    ) { drag ->
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            valueRange = 1f..5f,
            discreteValues = listOf(1f, 2f, 3f, 4f, 5f),
            contentDescription = stringResource(R.string.title_rating),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(trackHeight = 12f, tooltipMode = TooltipMode.Never) {
                thumb = VRSliderDefaults.thumb(primary, shape = ThumbShape.RoundedRect, width = 24.dp, cornerRadius = 7.dp, strokeWidth = 3.dp)
                ticks = VRSliderDefaults.ticks(
                    primary,
                    showTicks = true,
                    showLabels = true,
                    labels = SliderReadouts.ratingLabels,
                    labelTextStyle = tickText.copy(fontSize = 12.sp),
                    activeLabelColor = primary,
                )
                formatter = SliderReadouts.rating
            },
        )
    }
}

@Composable
private fun HoursDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(540f, 1080f)) }
    SliderSection(
        accent = Accent.Cobalt,
        icon = R.drawable.ic_schedule,
        stringResource(R.string.title_hours),
        stringResource(R.string.type_time),
        stringResource(R.string.desc_hours),
        SliderReadouts.hours(values[0], values[1]),
    ) { drag ->
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            valueRange = 0f..1440f,
            stepSize = 30f,
            minSeparation = 60f,
            contentDescription = stringResource(R.string.title_hours),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle {
                ticks = VRSliderDefaults.ticks(primary, showLabels = true, labelEvery = 12, labelTextStyle = tickText)
                formatter = SliderReadouts.time
            },
        )
    }
}

@Composable
private fun DistanceDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(5f, 40f)) }
    val home = painterResource(R.drawable.ic_home)
    val flag = painterResource(R.drawable.ic_flag)
    SliderSection(
        accent = Accent.Teal,
        icon = R.drawable.ic_flag,
        stringResource(R.string.title_distance),
        stringResource(R.string.type_icons),
        stringResource(R.string.desc_distance),
        SliderReadouts.distance(values[0], values[1]),
    ) { drag ->
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            valueRange = 0f..100f,
            stepSize = 1f,
            contentDescription = stringResource(R.string.title_distance),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle {
                thumb = VRSliderDefaults.thumb(
                    primary,
                    width = 32.dp,
                    strokeWidth = 3.dp,
                    icons = listOf(home, flag),
                    iconTint = primary,
                    iconSize = 16.dp,
                )
                formatter = SliderReadouts.kilometres
            },
        )
    }
}

@Composable
private fun UrgencyDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(20f, 45f)) }
    val provider = RangeColorProvider.byPosition(
        ShowcaseColors.Teal.toArgb(),
        ShowcaseColors.Cobalt.toArgb(),
        ShowcaseColors.Coral.toArgb(),
    )
    SliderSection(
        accent = Accent.Pink,
        icon = R.drawable.ic_bolt,
        stringResource(R.string.title_urgency),
        stringResource(R.string.type_colors),
        stringResource(R.string.desc_urgency),
        SliderReadouts.urgency(values[0], values[1]),
    ) { drag ->
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            valueRange = 0f..100f,
            contentDescription = stringResource(R.string.title_urgency),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(trackHeight = 10f) {
                track = VRSliderDefaults.track(primary, height = trackHeight.dp, rangeColors = provider)
                formatter = SliderReadouts.plainFormatter
            },
        )
    }
}

private val animationChoices = listOf(
    R.string.animation_smooth to SliderAnimation.Gentle,
    R.string.animation_bouncy to SliderAnimation.Bouncy,
    R.string.animation_elastic to SliderAnimation.Elastic,
    R.string.animation_bounce to SliderAnimation.Bounce,
)

private val packagePresets = listOf(
    R.string.preset_basic to listOf(0f, 300f),
    R.string.preset_standard to listOf(250f, 600f),
    R.string.preset_premium to listOf(650f, 1000f),
)

@Composable
private fun PackageDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(250f, 600f)) }
    var selected by rememberSaveable { mutableIntStateOf(1) }
    var motion by rememberSaveable { mutableIntStateOf(0) }
    SliderSection(
        accent = Accent.Violet,
        icon = R.drawable.ic_sell,
        stringResource(R.string.title_package),
        stringResource(R.string.type_presets),
        stringResource(R.string.desc_package),
        SliderReadouts.budget(values[0], values[1]),
    ) { drag ->
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = {
                values = listOf(it.start, it.endInclusive)
                selected = -1
            },
            valueRange = 0f..1000f,
            stepSize = 25f,
            contentDescription = stringResource(R.string.title_package),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle {
                formatter = SliderReadouts.money
                animation = animationChoices[motion].second
            },
        )
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            animationChoices.forEachIndexed { index, (label, _) ->
                FilterChip(
                    selected = motion == index,
                    onClick = { motion = index },
                    label = { Text(stringResource(label)) },
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            packagePresets.forEachIndexed { index, (label, preset) ->
                FilterChip(
                    selected = selected == index,
                    onClick = {
                        values = preset
                        selected = index
                    },
                    label = { Text(stringResource(label)) },
                )
            }
        }
    }
}

@Composable
private fun ExperienceDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(5f, 15f)) }
    SliderSection(
        accent = Accent.Pink,
        icon = R.drawable.ic_school,
        stringResource(R.string.title_experience),
        stringResource(R.string.type_square),
        stringResource(R.string.desc_experience),
        SliderReadouts.experience(values[0], values[1]),
    ) { drag ->
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            valueRange = 0f..20f,
            stepSize = 5f,
            contentDescription = stringResource(R.string.title_experience),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(tooltipMode = TooltipMode.Never) {
                track = VRSliderDefaults.track(primary, height = 10.dp, cornerRadius = 0.dp)
                thumb = VRSliderDefaults.thumb(
                    primary,
                    shape = ThumbShape.RoundedRect,
                    width = 14.dp,
                    height = 26.dp,
                    cornerRadius = 4.dp,
                    strokeWidth = 3.dp,
                )
                ticks = VRSliderDefaults.ticks(
                    primary,
                    showLabels = true,
                    labelPosition = TickLabelPosition.Above,
                    labelTextStyle = tickText.copy(fontSize = 12.sp),
                    activeLabelColor = primary,
                )
                formatter = SliderReadouts.plainFormatter
            },
        )
    }
}

@Composable
private fun ImageDemo() {
    var surge by rememberSaveable { mutableStateOf(listOf(960f, 1260f)) }
    var shades by rememberSaveable { mutableStateOf(listOf(80f, 220f)) }
    val stripes = painterResource(R.drawable.range_stripes)
    val spectrum = painterResource(R.drawable.range_spectrum)
    val caption = MaterialTheme.typography.bodyMedium
    SliderSection(
        accent = Accent.Coral,
        icon = R.drawable.ic_image,
        stringResource(R.string.title_image),
        stringResource(R.string.type_image),
        stringResource(R.string.desc_image),
        SliderReadouts.surge(surge[0], surge[1], shades[0], shades[1]),
    ) { drag ->
        VRRangeSlider(
            value = surge[0]..surge[1],
            onValueChange = { surge = listOf(it.start, it.endInclusive) },
            valueRange = 0f..1440f,
            stepSize = 30f,
            minSeparation = 60f,
            contentDescription = stringResource(R.string.label_surge),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(trackHeight = 14f) {
                track = VRSliderDefaults.track(
                    primary,
                    height = 14.dp,
                    activeImage = stripes,
                    activeImageMode = TrackImageMode.Tile,
                )
                thumb = VRSliderDefaults.thumb(primary, width = 24.dp, strokeWidth = 3.dp, strokeColor = ShowcaseColors.Ink)
                formatter = SliderReadouts.time
            },
        )
        Text(stringResource(R.string.label_surge), style = caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
        VRRangeSlider(
            value = shades[0]..shades[1],
            onValueChange = { shades = listOf(it.start, it.endInclusive) },
            modifier = Modifier.padding(top = 8.dp),
            valueRange = 0f..360f,
            stepSize = 1f,
            contentDescription = stringResource(R.string.label_shades),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(trackHeight = 14f) {
                track = VRSliderDefaults.track(
                    primary,
                    height = 14.dp,
                    activeImage = spectrum,
                    activeImageMode = TrackImageMode.Fill,
                )
                thumb = VRSliderDefaults.thumb(primary, width = 24.dp, strokeWidth = 3.dp, strokeColor = ShowcaseColors.Ink)
                formatter = SliderReadouts.plainFormatter
            },
        )
        Text(stringResource(R.string.label_shades), style = caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DialsDemo() {
    var shift by rememberSaveable { mutableStateOf(listOf(540f, 1080f)) }
    var fee by rememberSaveable { mutableFloatStateOf(15f) }
    var anticlockwise by rememberSaveable { mutableStateOf(false) }
    val direction = if (anticlockwise) CircularDirection.Anticlockwise else CircularDirection.Clockwise
    val sun = painterResource(R.drawable.ic_light_mode)
    val moon = painterResource(R.drawable.ic_bedtime)
    val colors = MaterialTheme.colorScheme
    val center = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.onSurface, textAlign = TextAlign.Center)
    val caption = TextStyle(fontFamily = Sora, fontSize = 13.sp, color = colors.onSurfaceVariant)
    SliderSection(
        accent = Accent.Cobalt,
        icon = R.drawable.ic_schedule,
        stringResource(R.string.title_dials),
        stringResource(R.string.type_circular),
        stringResource(R.string.desc_dials),
        SliderReadouts.dials(shift[0], shift[1], fee),
    ) { drag ->
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            VRCircularRangeSlider(
                value = shift[0]..shift[1],
                onValueChange = { shift = listOf(it.start, it.endInclusive) },
                modifier = Modifier
                    .weight(1f)
                    .height(170.dp),
                valueRange = 0f..1440f,
                stepSize = 30f,
                minSeparation = 60f,
                contentDescription = stringResource(R.string.caption_shift),
                onTrackingStart = drag.onThumbStart,
                onTrackingStop = drag.onThumbStop,
                style = VRSliderDefaults.circular(
                    primary = colors.primary,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    direction = direction,
                    trackWidth = 10.dp,
                    icons = listOf(sun, moon),
                    iconTint = colors.primary,
                    valueFormatter = SliderReadouts.time,
                    rangeSeparator = "\n",
                    centerTextStyle = center,
                    captionTextStyle = caption,
                    caption = stringResource(R.string.caption_shift),
                ),
            )
            VRCircularSlider(
                value = fee,
                onValueChange = { fee = it },
                modifier = Modifier
                    .weight(1f)
                    .height(170.dp),
                valueRange = 0f..30f,
                stepSize = 5f,
                contentDescription = stringResource(R.string.caption_fee),
                style = VRSliderDefaults.circular(
                    primary = colors.primary,
                    trackWidth = 10.dp,
                    activeGradient = SliderGradient.Sunset.toColors(),
                    direction = direction,
                    startAngle = if (anticlockwise) 45f else 135f,
                    thumbStrokeColor = ShowcaseColors.Coral,
                    showTicks = true,
                    valueFormatter = SliderReadouts.feePercent,
                    centerTextStyle = center,
                    captionTextStyle = caption,
                    caption = stringResource(R.string.caption_fee),
                    animation = SliderAnimation.Bouncy,
                ),
            )
        }
        Row(Modifier.align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !anticlockwise, onClick = { anticlockwise = false }, label = { Text(stringResource(R.string.direction_clockwise)) })
            FilterChip(selected = anticlockwise, onClick = { anticlockwise = true }, label = { Text(stringResource(R.string.direction_anticlockwise)) })
        }
    }
}


@Composable
private fun PhotoDemo() {
    var day by rememberSaveable { mutableStateOf(listOf(360f, 1320f)) }
    var startPhoto by rememberSaveable { mutableStateOf<Uri?>(null) }
    var endPhoto by rememberSaveable { mutableStateOf<Uri?>(null) }
    var pickingThumb by rememberSaveable { mutableIntStateOf(0) }
    var faceOnly by rememberSaveable { mutableStateOf(true) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) if (pickingThumb == 0) startPhoto = uri else endPhoto = uri
    }
    fun pick(thumb: Int) {
        pickingThumb = thumb
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
    val sunrise = rememberPhotoPainter(startPhoto, faceOnly, painterResource(R.drawable.thumb_sunrise))
    val night = rememberPhotoPainter(endPhoto, faceOnly, painterResource(R.drawable.thumb_night))
    val colors = MaterialTheme.colorScheme
    SliderSection(
        accent = Accent.Marigold,
        icon = R.drawable.ic_image,
        stringResource(R.string.title_photo),
        stringResource(R.string.type_photo),
        stringResource(R.string.desc_photo),
        SliderReadouts.hours(day[0], day[1]),
    ) { drag ->
        VRRangeSlider(
            value = day[0]..day[1],
            onValueChange = { day = listOf(it.start, it.endInclusive) },
            valueRange = 0f..1440f,
            stepSize = 30f,
            minSeparation = 120f,
            contentDescription = stringResource(R.string.title_photo),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle {
                track = VRSliderDefaults.track(primary, height = 10.dp, activeGradient = SliderGradient.Sunset.toColors())
                thumb = VRSliderDefaults.thumb(primary, width = 40.dp, height = 40.dp, strokeWidth = 3.dp, strokeColor = Color.White, images = listOf(sunrise, night))
                formatter = SliderReadouts.time
            },
        )
        VRCircularRangeSlider(
            values = day,
            onValuesChange = { day = it },
            spec = remember { SliderSpec(valueFrom = 0f, valueTo = 1440f, stepSize = 30f, minSeparation = 120f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentDescription = stringResource(R.string.title_photo),
            style = VRSliderDefaults.circular(
                primary = colors.primary,
                startAngle = -90f,
                sweepAngle = 360f,
                activeGradient = SliderGradient.Twilight.toColors(),
                thumbSize = 40.dp,
                thumbStrokeColor = Color.White,
                images = listOf(sunrise, night),
                valueFormatter = SliderReadouts.time,
                rangeSeparator = "\n",
                centerTextStyle = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.onSurface, textAlign = TextAlign.Center),
            ),
        )
        Text(
            stringResource(R.string.photo_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = { pick(0) }, modifier = Modifier.weight(1f)) {
                Icon(painterResource(R.drawable.ic_image), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_start_photo))
            }
            FilledTonalButton(onClick = { pick(1) }, modifier = Modifier.weight(1f)) {
                Icon(painterResource(R.drawable.ic_image), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_end_photo))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = faceOnly, onClick = { faceOnly = true }, label = { Text(stringResource(R.string.crop_face)) })
            FilterChip(selected = !faceOnly, onClick = { faceOnly = false }, label = { Text(stringResource(R.string.crop_whole)) })
        }
        TextButton(
            onClick = {
                startPhoto = null
                endPhoto = null
            },
            modifier = Modifier.align(Alignment.End),
        ) { Text(stringResource(R.string.action_reset_photos)) }
    }
}

@Composable
private fun rememberPhotoPainter(uri: Uri?, faceOnly: Boolean, fallback: Painter): Painter {
    val context = LocalContext.current
    val original by produceState<Bitmap?>(initialValue = null, uri) {
        value = uri?.let { ThumbPhotoLoader.load(context, it) }
    }
    val bitmap by produceState<ImageBitmap?>(initialValue = null, original, faceOnly) {
        val source = original
        value = when {
            source == null -> null
            faceOnly -> withContext(Dispatchers.Default) { ThumbImageCropper.cropToFace(source) }.asImageBitmap()
            else -> source.asImageBitmap()
        }
    }
    return bitmap?.let { remember(it) { BitmapPainter(it) } } ?: fallback
}

@Composable
private fun DualDemo() {
    var you by rememberSaveable { mutableFloatStateOf(450f) }
    var market by rememberSaveable { mutableFloatStateOf(620f) }
    SliderSection(
        accent = Accent.Cobalt,
        icon = R.drawable.ic_compare,
        stringResource(R.string.title_dual),
        stringResource(R.string.type_dual),
        stringResource(R.string.desc_dual),
        SliderReadouts.dual(you, market),
    ) { drag ->
        VRDualSlider(
            first = you,
            second = market,
            onValueChange = { first, second ->
                you = first
                market = second
            },
            valueRange = 0f..1000f,
            stepSize = 10f,
            firstColor = ShowcaseColors.Cobalt,
            secondColor = ShowcaseColors.Coral,
            contentDescription = stringResource(R.string.title_dual),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(tooltipMode = TooltipMode.Always) { formatter = SliderReadouts.money },
        )
    }
}

private val autoDurations = listOf(
    R.string.duration_10s to 10.seconds,
    R.string.duration_30s to 30.seconds,
    R.string.duration_1m to 1.minutes,
    R.string.duration_5m to 5.minutes,
)

@Composable
private fun AutoMoveDemo() {
    var window by rememberSaveable { mutableStateOf(listOf(480f, 1080f)) }
    var marker by rememberSaveable { mutableFloatStateOf(480f) }
    var durationIndex by rememberSaveable { mutableIntStateOf(0) }
    var playing by rememberSaveable { mutableStateOf(false) }
    val (durationLabel, duration) = autoDurations[durationIndex]
    AutoMoveEffect(
        running = playing,
        from = window[0],
        to = window[1],
        duration = duration,
        onValueChange = { marker = it },
        onFinished = { playing = false },
    )
    SliderSection(
        accent = Accent.Sky,
        icon = R.drawable.ic_play,
        stringResource(R.string.title_auto),
        stringResource(R.string.type_auto),
        stringResource(R.string.desc_auto),
        SliderReadouts.autoMove(window[0], window[1], stringResource(durationLabel)),
    ) { drag ->
        Text(stringResource(R.string.label_window), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
        VRRangeSlider(
            value = window[0]..window[1],
            onValueChange = {
                playing = false
                window = listOf(it.start, it.endInclusive)
            },
            valueRange = 0f..1440f,
            stepSize = 30f,
            minSeparation = 60f,
            contentDescription = stringResource(R.string.label_window),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle {
                track = VRSliderDefaults.track(primary, height = 8.dp, activeGradient = SliderGradient.Ocean.toColors())
                formatter = SliderReadouts.time
            },
        )
        Text(stringResource(R.string.label_marker), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        VRSlider(
            value = marker,
            onValueChange = {
                playing = false
                marker = it
            },
            valueRange = 0f..1440f,
            contentDescription = stringResource(R.string.label_marker),
            style = showcaseStyle(primary = ShowcaseColors.Coral, tooltipMode = TooltipMode.Always) {
                track = VRSliderDefaults.track(primary, height = 8.dp, activeGradient = SliderGradient.Sunset.toColors())
                formatter = SliderReadouts.time
            },
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            FlowRow(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                autoDurations.forEachIndexed { index, (label, _) ->
                    FilterChip(
                        selected = durationIndex == index,
                        onClick = {
                            playing = false
                            durationIndex = index
                        },
                        label = { Text(stringResource(label)) },
                    )
                }
            }
            Button(onClick = { playing = !playing }) {
                Icon(painterResource(if (playing) R.drawable.ic_stop else R.drawable.ic_play), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(if (playing) R.string.action_stop else R.string.action_play))
            }
        }
    }
}

@Composable
private fun GradientsDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(10f, 85f)) }
    var selected by rememberSaveable { mutableStateOf(SliderGradient.Twilight) }
    SliderSection(
        accent = Accent.Violet,
        icon = R.drawable.ic_gradient,
        stringResource(R.string.title_gradients),
        stringResource(R.string.type_gradient),
        stringResource(R.string.desc_gradients),
        SliderReadouts.gradient(selected.name, values[0], values[1]),
    ) { drag ->
        val accent = Color(selected.colorAt(0.5f))
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            contentDescription = stringResource(R.string.title_gradients),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(primary = accent) {
                track = VRSliderDefaults.track(primary, height = 8.dp, activeHeight = 10.dp, activeGradient = selected.toColors())
            },
        )
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SliderGradient.entries.forEach { gradient ->
                FilterChip(
                    selected = selected == gradient,
                    onClick = { selected = gradient },
                    label = { Text(gradient.name) },
                    leadingIcon = {
                        Box(
                            Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(gradient.toBrush()),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun FloorsDemo() {
    var floors by rememberSaveable { mutableStateOf(listOf(2f, 12f)) }
    var load by rememberSaveable { mutableFloatStateOf(40f) }
    SliderSection(
        accent = Accent.Marigold,
        icon = R.drawable.ic_stairs,
        stringResource(R.string.title_floors),
        stringResource(R.string.type_vertical),
        stringResource(R.string.desc_floors),
        SliderReadouts.floors(floors[0], floors[1], load),
    ) { drag ->
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                VRRangeSlider(
                    value = floors[0]..floors[1],
                    onValueChange = { floors = listOf(it.start, it.endInclusive) },
                    modifier = Modifier.height(240.dp),
                    valueRange = 0f..30f,
                    stepSize = 1f,
                    minSeparation = 1f,
                    orientation = SliderOrientation.Vertical,
                    contentDescription = stringResource(R.string.label_floors),
                    onTrackingStart = drag.onThumbStart,
                    onTrackingStop = drag.onThumbStop,
                    style = showcaseStyle {
                        ticks = VRSliderDefaults.ticks(primary, showLabels = true, labelEvery = 10, labelTextStyle = tickText.copy(fontSize = 12.sp))
                        formatter = SliderReadouts.plainFormatter
                    },
                )
                Text(stringResource(R.string.label_floors), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                VRSlider(
                    value = load,
                    onValueChange = { load = it },
                    modifier = Modifier.height(240.dp),
                    valueRange = 0f..80f,
                    stepSize = 5f,
                    orientation = SliderOrientation.Vertical,
                    contentDescription = stringResource(R.string.label_load),
                    onTrackingStart = drag.onStart,
                    onTrackingStop = drag.onStop,
                    style = showcaseStyle(trackHeight = 12f, tooltipMode = TooltipMode.Always, tooltipColor = ShowcaseColors.Coral) {
                        track = VRSliderDefaults.track(
                            primary,
                            height = trackHeight.dp,
                            activeGradient = listOf(ShowcaseColors.Marigold, ShowcaseColors.Coral),
                        )
                        thumb = VRSliderDefaults.thumb(primary, width = 24.dp, strokeWidth = 3.dp, strokeColor = ShowcaseColors.Coral)
                        formatter = SliderReadouts.kilograms
                    },
                )
                Text(stringResource(R.string.label_load), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PriceFilterDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(120f, 320f)) }
    SliderSection(
        accent = Accent.Violet,
        icon = R.drawable.ic_sell,
        stringResource(R.string.title_price_filter),
        stringResource(R.string.type_histogram),
        stringResource(R.string.desc_price_filter),
        SliderReadouts.budget(values[0], values[1]),
    ) { drag ->
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            valueRange = 0f..720f,
            stepSize = 10f,
            minSeparation = 20f,
            rangeDraggable = true,
            contentDescription = stringResource(R.string.title_price_filter),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(primary = ShowcaseColors.Violet, trackHeight = 4f, tooltipMode = TooltipMode.WhileDragging) {
                histogram = VRSliderDefaults.histogram(
                    values = SliderReadouts.priceHistogram,
                    primary = primary,
                    height = 56.dp,
                    activeColor = primary.copy(alpha = 0.75f),
                    color = primary.copy(alpha = 0.16f),
                )
                formatter = SliderReadouts.money
            },
        )
    }
}

@Composable
private fun StayDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(3f, 10f)) }
    SliderSection(
        accent = Accent.Teal,
        icon = R.drawable.ic_calendar_month,
        stringResource(R.string.title_stay),
        stringResource(R.string.type_max_gap),
        stringResource(R.string.desc_stay),
        SliderReadouts.stay(values[0], values[1]),
    ) { drag ->
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            valueRange = 1f..60f,
            stepSize = 1f,
            minSeparation = 1f,
            maxSeparation = 14f,
            rangeDraggable = true,
            contentDescription = stringResource(R.string.title_stay),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(primary = ShowcaseColors.Teal, tooltipMode = TooltipMode.WhileDragging) {
                formatter = ValueFormatter.decimal("0").withPrefix("Day ")
            },
        )
    }
}

@Composable
private fun FileSizeDemo() {
    var size by rememberSaveable { mutableFloatStateOf(250f) }
    SliderSection(
        accent = Accent.Marigold,
        icon = R.drawable.ic_stairs,
        stringResource(R.string.title_file_size),
        stringResource(R.string.type_log),
        stringResource(R.string.desc_file_size),
        SliderReadouts.fileSize.format(size),
    ) { drag ->
        VRSlider(
            value = size,
            onValueChange = { size = it },
            valueRange = 1f..10_240f,
            scale = SliderScale.Logarithmic,
            contentDescription = stringResource(R.string.title_file_size),
            onTrackingStart = drag.onStart,
            onTrackingStop = drag.onStop,
            style = showcaseStyle(primary = ShowcaseColors.Marigold, tooltipMode = TooltipMode.WhileDragging) {
                track = VRSliderDefaults.track(
                    primary,
                    height = trackHeight.dp,
                    activeGradient = SliderGradient.Ember.toColors(),
                )
                formatter = SliderReadouts.fileSize
            },
        )
    }
}

@Composable
private fun BookingDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(690f, 750f)) }
    SliderSection(
        accent = Accent.Coral,
        icon = R.drawable.ic_schedule,
        stringResource(R.string.title_booking),
        stringResource(R.string.type_blocked),
        stringResource(R.string.desc_booking),
        SliderReadouts.booking(values[0], values[1]),
    ) { drag ->
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            valueRange = 480f..1200f,
            stepSize = 15f,
            minSeparation = 30f,
            rangeDraggable = true,
            blockedRanges = SliderReadouts.bookedSlots,
            contentDescription = stringResource(R.string.title_booking),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(primary = ShowcaseColors.Coral, tooltipMode = TooltipMode.WhileDragging) {
                formatter = SliderReadouts.time
                rangeLabel = RangeLabelFormatter.minutes()
            },
        )
    }
}

@Composable
private fun SalaryDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(70000f, 120000f)) }
    SliderSection(
        accent = Accent.Violet,
        icon = R.drawable.ic_flag,
        stringResource(R.string.title_salary),
        stringResource(R.string.type_markers),
        stringResource(R.string.desc_salary),
        SliderReadouts.budget(values[0], values[1]),
    ) { drag ->
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            valueRange = 30000f..200000f,
            stepSize = 1000f,
            minSeparation = 5000f,
            markers = SliderReadouts.salaryMarkers,
            markerSnap = 0.03f,
            contentDescription = stringResource(R.string.title_salary),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(primary = ShowcaseColors.Violet, tooltipMode = TooltipMode.WhileDragging) {
                formatter = SliderReadouts.money
                rangeLabel = RangeLabelFormatter.width(SliderReadouts.money)
            },
        )
    }
}

@Composable
private fun ThermostatDemo() {
    var heat by rememberSaveable { mutableFloatStateOf(19.5f) }
    val colors = MaterialTheme.colorScheme
    SliderSection(
        accent = Accent.Coral,
        icon = R.drawable.ic_light_mode,
        stringResource(R.string.title_thermostat),
        stringResource(R.string.type_dial_markers),
        stringResource(R.string.desc_thermostat),
        SliderReadouts.thermostat(heat),
    ) { _ ->
        VRCircularSlider(
            value = heat,
            onValueChange = { heat = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .padding(top = 8.dp),
            valueRange = 10f..30f,
            stepSize = 0.5f,
            markers = SliderReadouts.thermostatMarkers,
            markerSnap = 0.04f,
            contentDescription = stringResource(R.string.title_thermostat),
            style = VRSliderDefaults.circular(
                primary = ShowcaseColors.Coral,
                activeGradient = listOf(ShowcaseColors.Sky, ShowcaseColors.Marigold, ShowcaseColors.Coral),
                thumbStrokeColor = ShowcaseColors.Coral,
                valueFormatter = SliderReadouts.celsius,
                centerTextStyle = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = colors.onSurface),
                markers = VRSliderDefaults.markers(
                    height = 22.dp,
                    labelMargin = 6.dp,
                    labelTextStyle = TextStyle(fontFamily = Sora, fontSize = 11.sp, color = ShowcaseColors.Slate),
                ),
            ),
        )
    }
}

@Composable
private fun PriceInputsDemo() {
    var values by rememberSaveable { mutableStateOf(listOf(200f, 900f)) }
    SliderSection(
        accent = Accent.Cobalt,
        icon = R.drawable.ic_payments,
        stringResource(R.string.title_price_inputs),
        stringResource(R.string.type_inputs),
        stringResource(R.string.desc_price_inputs),
        SliderReadouts.budget(values[0], values[1]),
    ) { drag ->
        VRRangeSlider(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            valueRange = 0f..2000f,
            stepSize = 10f,
            minSeparation = 50f,
            contentDescription = stringResource(R.string.title_price_inputs),
            onTrackingStart = drag.onThumbStart,
            onTrackingStop = drag.onThumbStop,
            style = showcaseStyle(primary = ShowcaseColors.Cobalt, tooltipMode = TooltipMode.WhileDragging) {
                formatter = SliderReadouts.money
            },
        )
        Spacer(Modifier.height(12.dp))
        VRRangeInputs(
            value = values[0]..values[1],
            onValueChange = { values = listOf(it.start, it.endInclusive) },
            valueRange = 0f..2000f,
            stepSize = 10f,
            minSeparation = 50f,
            startLabel = stringResource(R.string.label_min_price),
            endLabel = stringResource(R.string.label_max_price),
            prefix = "$",
            style = VRSliderDefaults.inputs(
                primary = ShowcaseColors.Cobalt,
                textColor = MaterialTheme.colorScheme.onSurface,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun VideoTrimDemo() {
    val frames = remember { DemoFrames.sunset().map { it.asImageBitmap() } }
    var clip by rememberSaveable { mutableStateOf(listOf(4f, 16f)) }
    var head by rememberSaveable { mutableFloatStateOf(7f) }
    var playing by remember { mutableStateOf(false) }
    LaunchedEffect(playing) {
        var last = 0L
        while (playing) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val next = head + (now - last) / 1_000_000_000f
                    head = if (next >= clip[1]) clip[0] else next
                }
                last = now
            }
        }
    }
    SliderSection(
        accent = Accent.Marigold,
        icon = R.drawable.ic_play,
        stringResource(R.string.title_video_trim),
        stringResource(R.string.type_trimmer),
        stringResource(R.string.desc_video_trim),
        SliderReadouts.trim(clip[0], clip[1], head),
    ) {
        VRTrimmer(
            value = clip[0]..clip[1],
            onValueChange = { clip = listOf(it.start, it.endInclusive) },
            valueRange = 0f..30f,
            frames = frames,
            playhead = head,
            onPlayheadChange = { head = it },
            minDuration = 3f,
            maxDuration = 20f,
            formatter = SliderReadouts.clipTime,
            contentDescription = stringResource(R.string.title_video_trim),
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = { playing = !playing }) {
            Icon(painterResource(if (playing) R.drawable.ic_stop else R.drawable.ic_play), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(if (playing) R.string.action_stop else R.string.action_play))
        }
    }
}

@Composable
private fun VoiceTrimDemo() {
    var clip by rememberSaveable { mutableStateOf(listOf(6f, 30f)) }
    var head by rememberSaveable { mutableFloatStateOf(12f) }
    SliderSection(
        accent = Accent.Teal,
        icon = R.drawable.ic_mic,
        stringResource(R.string.title_voice_trim),
        stringResource(R.string.type_waveform),
        stringResource(R.string.desc_voice_trim),
        SliderReadouts.trim(clip[0], clip[1], head),
    ) {
        VRTrimmer(
            value = clip[0]..clip[1],
            onValueChange = { clip = listOf(it.start, it.endInclusive) },
            valueRange = 0f..48f,
            waveform = SliderReadouts.voiceWaveform,
            playhead = head,
            onPlayheadChange = { head = it },
            minDuration = 2f,
            stepSize = 0.5f,
            formatter = SliderReadouts.clipTime,
            contentDescription = stringResource(R.string.title_voice_trim),
            style = VRSliderDefaults.trimmer(
                handleColor = ShowcaseColors.Teal,
                gripColor = Color.White.copy(alpha = 0.85f),
                stripColor = ShowcaseColors.Ink,
                waveformActiveColor = Color(0xFF7FE0C4),
                stripHeight = 48.dp,
            ),
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        )
    }
}

@Composable
private fun PlanDemo() {
    SliderSection(
        accent = Accent.Sky,
        icon = R.drawable.ic_lock,
        stringResource(R.string.title_plan),
        stringResource(R.string.type_disabled),
        stringResource(R.string.desc_plan),
        SliderReadouts.plain(30f, 70f),
    ) {
        VRRangeSlider(
            value = 30f..70f,
            onValueChange = {},
            enabled = false,
            contentDescription = stringResource(R.string.title_plan),
            style = showcaseStyle(tooltipMode = TooltipMode.Never) {
                thumb = VRSliderDefaults.thumb(primary, shape = ThumbShape.Diamond, width = 24.dp, strokeWidth = 3.dp)
            },
        )
    }
}
