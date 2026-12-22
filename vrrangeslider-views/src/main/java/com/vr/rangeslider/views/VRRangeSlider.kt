package com.vr.rangeslider.views

import android.animation.TimeInterpolator
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.TypedArray
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.PointF
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.os.SystemClock
import android.util.AttributeSet
import android.util.TypedValue
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.annotation.Px
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.content.res.use
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory
import androidx.core.os.BundleCompat
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import com.vr.rangeslider.core.animation.SliderAnimation
import com.vr.rangeslider.core.color.SliderGradient
import com.vr.rangeslider.core.engine.DragSession
import com.vr.rangeslider.core.engine.SliderJump
import com.vr.rangeslider.core.engine.jump
import com.vr.rangeslider.core.engine.ThumbPick
import com.vr.rangeslider.core.engine.ThumbPicker
import com.vr.rangeslider.core.format.RangeLabelFormatter
import com.vr.rangeslider.core.format.ValueFormatter
import com.vr.rangeslider.core.layout.SliderGeometry
import com.vr.rangeslider.core.model.GradientSpan
import com.vr.rangeslider.core.model.RangeColorProvider
import com.vr.rangeslider.core.model.SliderMarker
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderOrientation
import com.vr.rangeslider.core.model.SliderScale
import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.SnapMode
import com.vr.rangeslider.core.model.ThumbCollision
import com.vr.rangeslider.core.model.ThumbShape
import com.vr.rangeslider.core.model.TickLabelPosition
import com.vr.rangeslider.core.model.TooltipMode
import com.vr.rangeslider.core.model.TrackImageMode
import com.vr.rangeslider.core.motion.AutoMove
import com.vr.rangeslider.core.motion.AutoMoveRepeat
import com.vr.rangeslider.views.internal.accessibility.AccessibleSlider
import com.vr.rangeslider.views.internal.accessibility.SliderAccessibilityHelper
import com.vr.rangeslider.views.internal.draw.SliderPainter
import com.vr.rangeslider.views.internal.motion.AutoMoveDriver
import com.vr.rangeslider.views.listener.OnSliderTouchListener
import com.vr.rangeslider.views.listener.OnValuesChangeListener
import kotlin.math.abs
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty
import kotlin.time.Duration

class VRRangeSlider(
    context: Context,
    attrs: AttributeSet?,
    defStyleAttr: Int,
    defStyleRes: Int,
) : View(context, attrs, defStyleAttr) {

    constructor(context: Context) : this(context, null)

    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, R.attr.vrs_sliderStyle)

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) :
        this(context, attrs, defStyleAttr, R.style.Vrs_Widget_RangeSlider)

    var spec: SliderSpec = SliderSpec()
        set(value) {
            val thumbCountChanged = value.thumbCount != field.thumbCount
            field = value
            if (thumbCountChanged) resetThumbState()
            applyValues(value.normalize(values), fromUser = false, animate = false)
            refreshLayout()
        }

    var values: List<Float> = spec.defaultValues()
        private set

    var mode: SliderMode
        get() = spec.mode
        set(value) {
            spec = spec.copy(mode = value)
        }

    var rangeCount: Int
        get() = spec.rangeCount
        set(value) {
            spec = spec.copy(rangeCount = value)
        }

    var anchorValue: Float
        get() = spec.anchor
        set(value) {
            spec = spec.copy(anchorValue = value)
        }

    var valueFrom: Float
        get() = spec.valueFrom
        set(value) {
            spec = spec.copy(valueFrom = value)
        }

    var valueTo: Float
        get() = spec.valueTo
        set(value) {
            spec = spec.copy(valueTo = value)
        }

    var stepSize: Float
        get() = spec.stepSize
        set(value) {
            spec = spec.copy(stepSize = value)
        }

    var discreteValues: List<Float>
        get() = spec.discreteValues
        set(value) {
            spec = spec.copy(discreteValues = value)
        }

    var minSeparation: Float
        get() = spec.minSeparation
        set(value) {
            spec = spec.copy(minSeparation = value)
        }

    /** Largest gap allowed between the two thumbs of a range. 0 means no limit. */
    var maxSeparation: Float
        get() = spec.maxSeparation
        set(value) {
            spec = spec.copy(maxSeparation = value)
        }

    /** How values are spread along the track, such as [SliderScale.Logarithmic]. */
    var valueScale: SliderScale
        get() = spec.scale
        set(value) {
            spec = spec.copy(scale = value)
        }

    /** When true, dragging inside a range moves the whole range and keeps its width. */
    var isRangeDraggable: Boolean
        get() = spec.rangeDraggable
        set(value) {
            spec = spec.copy(rangeDraggable = value)
        }

    /**
     * Parts of the track that cannot be picked, such as booked time slots. Thumbs stay out of them and a
     * range never covers one.
     */
    var blockedRanges: List<ClosedFloatingPointRange<Float>>
        get() = spec.blockedRanges
        set(value) {
            spec = spec.copy(blockedRanges = value)
        }

    /** Pins on the track, such as "Average" or "Recommended", with an optional label under the track. */
    var markers: List<SliderMarker>
        get() = spec.markers
        set(value) {
            spec = spec.copy(markers = value)
        }

    /**
     * How close a dragged thumb must come to a marker to snap onto it, as a fraction of the track
     * (0.02 is 2%). 0, the default, turns snapping off.
     */
    var markerSnap: Float
        get() = spec.markerSnap
        set(value) {
            spec = spec.copy(markerSnap = value.coerceIn(0f, 1f))
        }

    var thumbCollision: ThumbCollision
        get() = spec.collision
        set(value) {
            spec = spec.copy(collision = value)
        }

    var orientation: SliderOrientation = SliderOrientation.Horizontal
        set(value) {
            if (field == value) return
            field = value
            refreshLayout()
        }

    var snapMode: SnapMode
        get() = spec.snapMode
        set(value) {
            spec = spec.copy(snapMode = value)
        }

    var startValue: Float
        get() = if (spec.isSingleThumb) spec.activeSegments(values).first().start else values.first()
        set(value) {
            if (!spec.isSingleThumb) setValues(values.toMutableList().also { it[0] = value })
        }

    var endValue: Float
        get() = if (spec.isSingleThumb) values.first() else values[1]
        set(value) {
            val index = if (spec.isSingleThumb) 0 else 1
            setValues(values.toMutableList().also { it[index] = value })
        }

    var value: Float
        get() = values.first()
        set(value) {
            setValues(values.toMutableList().also { it[0] = value })
        }

    val ranges: List<ClosedFloatingPointRange<Float>>
        get() = spec.activeSegments(values)

    fun setValueRange(from: Float, to: Float) {
        spec = spec.copy(valueFrom = from, valueTo = to)
    }

    var onAutoMoveEnd: ((completed: Boolean) -> Unit)? = null

    val isAutoMoving: Boolean get() = autoMover.isRunning

    fun startAutoMove(
        to: List<Float>,
        duration: Duration,
        repeat: AutoMoveRepeat = AutoMoveRepeat.Once,
        animation: SliderAnimation = SliderAnimation.Linear,
        from: List<Float> = values,
    ) {
        valueAnimator?.cancel()
        autoMover.start(AutoMove(spec.normalize(from), spec.normalize(to), duration, repeat, animation, spec))
    }

    fun startAutoMove(
        to: Float,
        duration: Duration,
        repeat: AutoMoveRepeat = AutoMoveRepeat.Once,
        animation: SliderAnimation = SliderAnimation.Linear,
        from: Float = values.first(),
    ) = startAutoMove(listOf(to), duration, repeat, animation, listOf(from))

    fun stopAutoMove() = autoMover.cancel()

    private val autoMover = AutoMoveDriver(
        onFrame = { frame ->
            val next = spec.normalize(frame)
            visual = next
            commitValues(next, fromUser = false)
            invalidate()
        },
        onEnd = { completed -> onAutoMoveEnd?.invoke(completed) },
    )

    fun setValues(values: List<Float>, animate: Boolean = false) {
        applyValues(spec.normalize(values), fromUser = false, animate = animate)
    }

    fun setValues(start: Float, end: Float, animate: Boolean = false) {
        setValues(listOf(start, end), animate)
    }

    fun setRanges(ranges: List<ClosedFloatingPointRange<Float>>, animate: Boolean = false) {
        setValues(ranges.flatMap { listOf(it.start, it.endInclusive) }, animate)
    }

    @get:Px var trackHeight: Float by style(dp(6f), layout = true)

    var activeTrackHeight: Float? by style(null, layout = true)

    var trackCornerRadius: Float by style(-1f)

    @get:ColorInt var trackColor: Int by style(0)

    @get:ColorInt var activeTrackColor: Int by style(0)

    var activeTrackGradient: IntArray? by style(null)

    fun setActiveTrackGradient(gradient: SliderGradient) {
        activeTrackGradient = gradient.colors
    }

    var gradientSpan: GradientSpan by style(GradientSpan.Track)

    var rangeColors: RangeColorProvider? by style(null)

    var tintThumbsWithRangeColor: Boolean by style(true)

    var highlightActiveRange: Boolean by style(true)

    var showTicks: Boolean by style(false)

    @get:Px var tickSize: Float by style(dp(4f))

    @get:ColorInt var tickColor: Int by style(0)

    @get:ColorInt var activeTickColor: Int by style(0)

    var showTickLabels: Boolean by style(false, layout = true)

    var tickLabels: List<String>? by style(null, layout = true)

    var tickLabelEvery: Int by style(1)

    @get:ColorInt var tickLabelColor: Int by style(0)

    @get:ColorInt var activeTickLabelColor: Int by style(0)

    @get:Px var tickLabelTextSize: Float by style(sp(12f), layout = true)

    @get:Px var tickLabelMargin: Float by style(dp(6f), layout = true)

    var tickLabelPosition: TickLabelPosition by style(TickLabelPosition.Below, layout = true)

    var tickLabelFormatter: ValueFormatter? by style(null)

    /** One height per bar drawn above the track. Bars split the track into equal widths. Empty hides it. */
    var histogram: List<Float> by style(emptyList(), layout = true)

    @get:Px var histogramHeight: Float by style(dp(48f), layout = true)

    @get:Px var histogramMargin: Float by style(dp(6f), layout = true)

    @get:Px var histogramBarSpacing: Float by style(dp(2f))

    @get:Px var histogramCornerRadius: Float by style(dp(2f))

    @get:ColorInt var histogramColor: Int by style(0)

    @get:ColorInt var histogramActiveColor: Int by style(0)

    @get:ColorInt var blockedColor: Int by style(0x33E5484D)

    @get:ColorInt var blockedStripeColor: Int by style(0x8CE5484D.toInt())

    @get:ColorInt var markerColor: Int by style(DEFAULT_MARKER_COLOR)

    @get:ColorInt var markerLabelColor: Int by style(DEFAULT_LABEL_COLOR)

    @get:Px var markerWidth: Float by style(dp(2f))

    /** Full length of a marker pin across the track. */
    @get:Px var markerHeight: Float by style(dp(16f), layout = true)

    @get:Px var markerLabelTextSize: Float by style(sp(11f), layout = true)

    @get:Px var markerLabelMargin: Float by style(dp(4f), layout = true)

    /**
     * Text under the middle of each range, such as its length. Null, the default, hides it. Try
     * [RangeLabelFormatter.minutes] for times or [RangeLabelFormatter.width] with a value formatter.
     */
    var rangeLabelFormatter: RangeLabelFormatter? by style(null, layout = true)

    /** Color of the range label. 0, the default, uses the active track color. */
    @get:ColorInt var rangeLabelColor: Int by style(0)

    @get:Px var rangeLabelTextSize: Float by style(sp(12f), layout = true)

    @get:Px var rangeLabelMargin: Float by style(dp(6f), layout = true)

    /** When true (the default) a drag that runs into a limit, or lands on a marker, gives a short vibration. */
    var isLimitHapticOn: Boolean = true

    /** When true (the default) the value bubble floats over the histogram instead of sitting above it. */
    var isTooltipOverHistogram: Boolean by style(true, layout = true)

    var thumbShape: ThumbShape by style(ThumbShape.Circle)

    @get:Px var thumbWidth: Float by style(dp(22f), layout = true)

    @get:Px var thumbHeight: Float by style(dp(22f), layout = true)

    @get:Px var thumbCornerRadius: Float by style(dp(6f))

    @get:ColorInt var thumbColor: Int by style(Color.WHITE)

    @get:ColorInt var thumbStrokeColor: Int by style(0)

    @get:Px var thumbStrokeWidth: Float by style(dp(2f))

    @get:Px var thumbElevation: Float by style(dp(2f))

    var thumbDrawable: Drawable? = null
        set(value) {
            field?.callback = null
            field = value?.mutate()?.also { it.callback = this }
            invalidate()
        }

    var activeTrackImage: Drawable? = null
        set(value) {
            field?.callback = null
            field = value?.mutate()?.also { it.callback = this }
            invalidate()
        }

    var activeTrackImageMode: TrackImageMode by style(TrackImageMode.Stretch)

    fun setActiveTrackImage(@DrawableRes resId: Int, mode: TrackImageMode = activeTrackImageMode) {
        activeTrackImageMode = mode
        activeTrackImage = if (resId == 0) null else ContextCompat.getDrawable(context, resId)
    }

    var thumbImage: Drawable? = null
        set(value) {
            field?.callback = null
            field = value?.mutate()?.also { it.callback = this }
            invalidate()
        }

    var thumbImages: List<Drawable?> = emptyList()
        set(value) {
            field.forEach { it?.callback = null }
            field = value.map { image -> image?.mutate()?.also { it.callback = this } }
            invalidate()
        }

    fun setThumbImage(@DrawableRes resId: Int) {
        thumbImage = if (resId == 0) null else ContextCompat.getDrawable(context, resId)
    }

    fun setThumbImage(bitmap: Bitmap?) {
        thumbImage = bitmap?.let { RoundedBitmapDrawableFactory.create(resources, it) }
    }

    fun setThumbImages(vararg bitmaps: Bitmap?) {
        thumbImages = bitmaps.map { bitmap -> bitmap?.let { RoundedBitmapDrawableFactory.create(resources, it) } }
    }

    internal fun imageFor(index: Int): Drawable? = thumbImages.getOrNull(index) ?: thumbImage

    var thumbIcon: Drawable? = null
        set(value) {
            field?.callback = null
            field = value?.mutate()?.also { it.callback = this }
            invalidate()
        }

    var thumbIcons: List<Drawable?> = emptyList()
        set(value) {
            field.forEach { it?.callback = null }
            field = value.map { icon -> icon?.mutate()?.also { it.callback = this } }
            invalidate()
        }

    var thumbIconTint: Int? by style(null)

    @get:Px var thumbIconSize: Float by style(dp(14f))

    var thumbPressedScale: Float by style(1.15f, layout = true)

    @get:Px var haloRadius: Float by style(dp(20f), layout = true)

    @get:ColorInt var haloColor: Int by style(0)

    @get:Px var thumbTouchSize: Float by style(dp(48f), layout = true)

    var tooltipMode: TooltipMode by style(TooltipMode.WhileDragging, layout = true)

    @get:ColorInt var tooltipBackgroundColor: Int by style(0)

    @get:ColorInt var tooltipTextColor: Int by style(Color.WHITE)

    @get:Px var tooltipTextSize: Float by style(sp(13f), layout = true)

    @get:Px var tooltipCornerRadius: Float by style(dp(8f))

    @get:Px var tooltipPaddingHorizontal: Float by style(dp(10f))

    @get:Px var tooltipPaddingVertical: Float by style(dp(5f), layout = true)

    @get:Px var tooltipArrowSize: Float by style(dp(6f), layout = true)

    @get:Px var tooltipMargin: Float by style(dp(4f), layout = true)

    @get:Px var tooltipMinWidth: Float by style(dp(32f))

    var mergeTooltips: Boolean by style(true)

    var rangeSeparator: String by style(" - ")

    var valueFormatter: ValueFormatter by style(ValueFormatter.Default)

    var typeface: Typeface? by style(null, layout = true)

    var isHapticFeedbackOn: Boolean = true

    var sliderAnimation: SliderAnimation = SliderAnimation.Smooth
        set(value) {
            field = value
            animationDuration = value.durationMillis.toLong()
        }

    var animationDuration: Long = SliderAnimation.Smooth.durationMillis.toLong()

    private val valueListeners = mutableListOf<OnValuesChangeListener>()
    private val touchListeners = mutableListOf<OnSliderTouchListener>()

    fun addOnValuesChangeListener(listener: OnValuesChangeListener) {
        valueListeners += listener
    }

    fun removeOnValuesChangeListener(listener: OnValuesChangeListener) {
        valueListeners -= listener
    }

    fun clearOnValuesChangeListeners() = valueListeners.clear()

    fun addOnSliderTouchListener(listener: OnSliderTouchListener) {
        touchListeners += listener
    }

    fun removeOnSliderTouchListener(listener: OnSliderTouchListener) {
        touchListeners -= listener
    }

    fun clearOnSliderTouchListeners() = touchListeners.clear()

    private val painter = SliderPainter(this)
    private val accessibility = object : AccessibleSlider {
        override val spec get() = this@VRRangeSlider.spec
        override val values get() = this@VRRangeSlider.values
        override val thumbIndices get() = this@VRRangeSlider.thumbIndices
        override val thumbTouchSize get() = this@VRRangeSlider.thumbTouchSize
        override fun isEnabled() = this@VRRangeSlider.isEnabled
        override fun describe(index: Int) = this@VRRangeSlider.describe(index)
        override fun stepThumb(index: Int, direction: Int) = this@VRRangeSlider.stepThumb(index, direction)
        override fun setThumbFromUser(index: Int, target: Float) = this@VRRangeSlider.setThumbFromUser(index, target)
        override fun stepRange(index: Int, direction: Int) = this@VRRangeSlider.stepRange(index, direction)
        override fun thumbCenter(index: Int, out: PointF): Boolean {
            val g = geometry ?: return false
            val along = thumbX(index)
            out.set(g.screenX(along, g.centerY), g.screenY(along, g.centerY))
            return true
        }
    }
    private val accessibilityHelper = SliderAccessibilityHelper(this, accessibility)
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private val easing = TimeInterpolator { sliderAnimation.transform(it) }

    internal var visual: List<Float> = values
        private set
    internal var geometry: SliderGeometry? = null
        private set
    internal var hasBeenTouched = false
        private set
    internal var activeThumb: Int? = null

    private var activeRange: Int? = null
        private set
    internal var pressProgress = FloatArray(spec.thumbCount)
        private set
    internal var tooltipProgress = FloatArray(spec.thumbCount)
        private set

    private var valueAnimator: ValueAnimator? = null
    private var pressAnimators = arrayOfNulls<ValueAnimator>(spec.thumbCount)
    private var tooltipAnimators = arrayOfNulls<ValueAnimator>(spec.thumbCount)
    private val rangeColorTransitions = mutableMapOf<Int, ColorTransition>()

    private var session: DragSession? = null
    private var pendingPick: ThumbPick? = null
    private var downX = 0f
    private var grabOffset = 0f
    private var isDragging = false

    init {
        val themePrimary = resolveThemeColor(android.R.attr.colorPrimary, DEFAULT_PRIMARY)
        context.obtainStyledAttributes(attrs, R.styleable.VrsRangeSlider, defStyleAttr, defStyleRes).use { a ->
            readStyle(a, themePrimary)
            readSpecAndValues(a)
            isEnabled = a.getBoolean(R.styleable.VrsRangeSlider_android_enabled, true)
            orientation = SliderOrientation.entries[a.getInt(R.styleable.VrsRangeSlider_vrs_orientation, 0)]
        }
        isFocusable = true
        ViewCompat.setAccessibilityDelegate(this, accessibilityHelper)
        if (importantForAccessibility == IMPORTANT_FOR_ACCESSIBILITY_AUTO) {
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        }
        syncTooltips(animate = false)
    }

    private fun readStyle(a: TypedArray, primary: Int) {
        trackHeight = a.getDimension(R.styleable.VrsRangeSlider_vrs_trackHeight, trackHeight)
        activeTrackHeight = a.dimensionOrNull(R.styleable.VrsRangeSlider_vrs_activeTrackHeight)
        trackCornerRadius = a.getDimension(R.styleable.VrsRangeSlider_vrs_trackCornerRadius, -1f)
        activeTrackColor = a.getColor(R.styleable.VrsRangeSlider_vrs_activeTrackColor, primary)
        trackColor = a.getColor(R.styleable.VrsRangeSlider_vrs_trackColor, withAlpha(activeTrackColor, 0.18f))
        val gradient = listOfNotNull(
            a.colorOrNull(R.styleable.VrsRangeSlider_vrs_activeTrackStartColor),
            a.colorOrNull(R.styleable.VrsRangeSlider_vrs_activeTrackCenterColor),
            a.colorOrNull(R.styleable.VrsRangeSlider_vrs_activeTrackEndColor),
        )
        activeTrackGradient = gradient.takeIf { it.size >= 2 }?.toIntArray()
        val preset = a.getInt(R.styleable.VrsRangeSlider_vrs_gradientPreset, -1)
        if (preset >= 0) activeTrackGradient = SliderGradient.entries[preset].colors
        activeTrackImage = a.getDrawable(R.styleable.VrsRangeSlider_vrs_activeTrackImage)
        activeTrackImageMode = TrackImageMode.entries[a.getInt(R.styleable.VrsRangeSlider_vrs_activeTrackImageMode, 0)]
        gradientSpan = GradientSpan.entries[a.getInt(R.styleable.VrsRangeSlider_vrs_gradientSpan, 0)]
        val rangeColorsId = a.getResourceId(R.styleable.VrsRangeSlider_vrs_rangeColors, 0)
        if (rangeColorsId != 0) {
            val colors = resources.obtainTypedArray(rangeColorsId).use { array ->
                IntArray(array.length()) { array.getColor(it, primary) }
            }
            if (colors.isNotEmpty()) rangeColors = RangeColorProvider.cycle(*colors)
        }
        tintThumbsWithRangeColor = a.getBoolean(R.styleable.VrsRangeSlider_vrs_tintThumbsWithRangeColor, true)
        highlightActiveRange = a.getBoolean(R.styleable.VrsRangeSlider_vrs_highlightActiveRange, true)

        showTicks = a.getBoolean(R.styleable.VrsRangeSlider_vrs_showTicks, false)
        tickSize = a.getDimension(R.styleable.VrsRangeSlider_vrs_tickSize, tickSize)
        activeTickColor = a.getColor(R.styleable.VrsRangeSlider_vrs_activeTickColor, withAlpha(Color.WHITE, 0.7f))
        tickColor = a.getColor(R.styleable.VrsRangeSlider_vrs_tickColor, withAlpha(activeTrackColor, 0.5f))
        showTickLabels = a.getBoolean(R.styleable.VrsRangeSlider_vrs_showTickLabels, false)
        tickLabels = a.getTextArray(R.styleable.VrsRangeSlider_vrs_tickLabels)?.map { it.toString() }
        tickLabelEvery = a.getInt(R.styleable.VrsRangeSlider_vrs_tickLabelEvery, 1).coerceAtLeast(1)
        tickLabelColor = a.getColor(R.styleable.VrsRangeSlider_vrs_tickLabelColor, DEFAULT_LABEL_COLOR)
        activeTickLabelColor = a.getColor(R.styleable.VrsRangeSlider_vrs_activeTickLabelColor, tickLabelColor)
        tickLabelTextSize = a.getDimension(R.styleable.VrsRangeSlider_vrs_tickLabelTextSize, tickLabelTextSize)
        tickLabelMargin = a.getDimension(R.styleable.VrsRangeSlider_vrs_tickLabelMargin, tickLabelMargin)
        tickLabelPosition = TickLabelPosition.entries[a.getInt(R.styleable.VrsRangeSlider_vrs_tickLabelPosition, 0)]

        val histogramId = a.getResourceId(R.styleable.VrsRangeSlider_vrs_histogram, 0)
        if (histogramId != 0) histogram = readFloatArray(histogramId)
        histogramHeight = a.getDimension(R.styleable.VrsRangeSlider_vrs_histogramHeight, histogramHeight)
        histogramMargin = a.getDimension(R.styleable.VrsRangeSlider_vrs_histogramMargin, histogramMargin)
        histogramBarSpacing = a.getDimension(R.styleable.VrsRangeSlider_vrs_histogramBarSpacing, histogramBarSpacing)
        histogramCornerRadius = a.getDimension(R.styleable.VrsRangeSlider_vrs_histogramCornerRadius, histogramCornerRadius)
        histogramColor = a.getColor(R.styleable.VrsRangeSlider_vrs_histogramColor, withAlpha(activeTrackColor, 0.18f))
        histogramActiveColor = a.getColor(R.styleable.VrsRangeSlider_vrs_histogramActiveColor, withAlpha(activeTrackColor, 0.7f))
        isTooltipOverHistogram = a.getBoolean(R.styleable.VrsRangeSlider_vrs_tooltipOverHistogram, true)
        blockedColor = a.getColor(R.styleable.VrsRangeSlider_vrs_blockedColor, blockedColor)
        blockedStripeColor = a.getColor(R.styleable.VrsRangeSlider_vrs_blockedStripeColor, blockedStripeColor)
        markerColor = a.getColor(R.styleable.VrsRangeSlider_vrs_markerColor, markerColor)
        markerLabelColor = a.getColor(R.styleable.VrsRangeSlider_vrs_markerLabelColor, markerLabelColor)
        markerWidth = a.getDimension(R.styleable.VrsRangeSlider_vrs_markerWidth, markerWidth)
        markerHeight = a.getDimension(R.styleable.VrsRangeSlider_vrs_markerHeight, markerHeight)
        markerLabelTextSize = a.getDimension(R.styleable.VrsRangeSlider_vrs_markerLabelTextSize, markerLabelTextSize)
        markerLabelMargin = a.getDimension(R.styleable.VrsRangeSlider_vrs_markerLabelMargin, markerLabelMargin)
        rangeLabelColor = a.getColor(R.styleable.VrsRangeSlider_vrs_rangeLabelColor, rangeLabelColor)
        rangeLabelTextSize = a.getDimension(R.styleable.VrsRangeSlider_vrs_rangeLabelTextSize, rangeLabelTextSize)
        rangeLabelMargin = a.getDimension(R.styleable.VrsRangeSlider_vrs_rangeLabelMargin, rangeLabelMargin)

        thumbShape = ThumbShape.entries[a.getInt(R.styleable.VrsRangeSlider_vrs_thumbShape, 0)]
        thumbWidth = a.getDimension(R.styleable.VrsRangeSlider_vrs_thumbWidth, thumbWidth)
        thumbHeight = a.getDimension(R.styleable.VrsRangeSlider_vrs_thumbHeight, thumbWidth)
        thumbCornerRadius = a.getDimension(R.styleable.VrsRangeSlider_vrs_thumbCornerRadius, thumbCornerRadius)
        thumbColor = a.getColor(R.styleable.VrsRangeSlider_vrs_thumbColor, thumbColor)
        thumbStrokeColor = a.getColor(R.styleable.VrsRangeSlider_vrs_thumbStrokeColor, activeTrackColor)
        thumbStrokeWidth = a.getDimension(R.styleable.VrsRangeSlider_vrs_thumbStrokeWidth, thumbStrokeWidth)
        thumbElevation = a.getDimension(R.styleable.VrsRangeSlider_vrs_thumbElevation, thumbElevation)
        thumbDrawable = a.getDrawable(R.styleable.VrsRangeSlider_vrs_thumbDrawable)
        thumbIcon = a.getDrawable(R.styleable.VrsRangeSlider_vrs_thumbIcon)
        thumbImage = a.getDrawable(R.styleable.VrsRangeSlider_vrs_thumbImage)
        val startImage = a.getDrawable(R.styleable.VrsRangeSlider_vrs_startThumbImage)
        val endImage = a.getDrawable(R.styleable.VrsRangeSlider_vrs_endThumbImage)
        if (startImage != null || endImage != null) thumbImages = listOf(startImage, endImage)
        val startIcon = a.getDrawable(R.styleable.VrsRangeSlider_vrs_startThumbIcon)
        val endIcon = a.getDrawable(R.styleable.VrsRangeSlider_vrs_endThumbIcon)
        if (startIcon != null || endIcon != null) thumbIcons = listOf(startIcon, endIcon)
        thumbIconTint = a.colorOrNull(R.styleable.VrsRangeSlider_vrs_thumbIconTint)
        thumbIconSize = a.getDimension(R.styleable.VrsRangeSlider_vrs_thumbIconSize, thumbIconSize)
        thumbPressedScale = a.getFloat(R.styleable.VrsRangeSlider_vrs_thumbPressedScale, thumbPressedScale)
        haloRadius = a.getDimension(R.styleable.VrsRangeSlider_vrs_haloRadius, haloRadius)
        haloColor = a.getColor(R.styleable.VrsRangeSlider_vrs_haloColor, withAlpha(activeTrackColor, 0.18f))
        thumbTouchSize = a.getDimension(R.styleable.VrsRangeSlider_vrs_thumbTouchSize, thumbTouchSize)

        tooltipMode = TooltipMode.entries[a.getInt(R.styleable.VrsRangeSlider_vrs_tooltipMode, 1)]
        tooltipBackgroundColor = a.getColor(R.styleable.VrsRangeSlider_vrs_tooltipBackgroundColor, activeTrackColor)
        tooltipTextColor = a.getColor(R.styleable.VrsRangeSlider_vrs_tooltipTextColor, tooltipTextColor)
        tooltipTextSize = a.getDimension(R.styleable.VrsRangeSlider_vrs_tooltipTextSize, tooltipTextSize)
        tooltipCornerRadius = a.getDimension(R.styleable.VrsRangeSlider_vrs_tooltipCornerRadius, tooltipCornerRadius)
        tooltipPaddingHorizontal =
            a.getDimension(R.styleable.VrsRangeSlider_vrs_tooltipPaddingHorizontal, tooltipPaddingHorizontal)
        tooltipPaddingVertical =
            a.getDimension(R.styleable.VrsRangeSlider_vrs_tooltipPaddingVertical, tooltipPaddingVertical)
        tooltipArrowSize = a.getDimension(R.styleable.VrsRangeSlider_vrs_tooltipArrowSize, tooltipArrowSize)
        tooltipMargin = a.getDimension(R.styleable.VrsRangeSlider_vrs_tooltipMargin, tooltipMargin)
        tooltipMinWidth = a.getDimension(R.styleable.VrsRangeSlider_vrs_tooltipMinWidth, tooltipMinWidth)
        mergeTooltips = a.getBoolean(R.styleable.VrsRangeSlider_vrs_mergeTooltips, true)
        rangeSeparator = a.getString(R.styleable.VrsRangeSlider_vrs_rangeSeparator) ?: rangeSeparator

        var formatter = when (a.getInt(R.styleable.VrsRangeSlider_vrs_labelFormat, 0)) {
            1 -> ValueFormatter.timeOfDay(is24Hour = false)
            2 -> ValueFormatter.timeOfDay(is24Hour = true)
            else -> ValueFormatter.Default
        }
        a.getString(R.styleable.VrsRangeSlider_vrs_labelPrefix)?.let { formatter = formatter.withPrefix(it) }
        a.getString(R.styleable.VrsRangeSlider_vrs_labelSuffix)?.let { formatter = formatter.withSuffix(it) }
        valueFormatter = formatter
        rangeLabelFormatter = when (a.getInt(R.styleable.VrsRangeSlider_vrs_rangeLabel, 0)) {
            1 -> RangeLabelFormatter.width(formatter)
            2 -> RangeLabelFormatter.minutes()
            3 -> RangeLabelFormatter.seconds()
            else -> null
        }

        val fontId = a.getResourceId(R.styleable.VrsRangeSlider_vrs_fontFamily, 0)
        if (fontId != 0 && !isInEditMode) typeface = ResourcesCompat.getFont(context, fontId)
        isHapticFeedbackOn = a.getBoolean(R.styleable.VrsRangeSlider_vrs_hapticFeedback, true)
        isLimitHapticOn = a.getBoolean(R.styleable.VrsRangeSlider_vrs_limitHaptic, true)
        sliderAnimation = SliderAnimation.entries[a.getInt(R.styleable.VrsRangeSlider_vrs_animation, SliderAnimation.Smooth.ordinal)]
        if (a.hasValue(R.styleable.VrsRangeSlider_vrs_animationDuration)) {
            animationDuration = a.getInt(R.styleable.VrsRangeSlider_vrs_animationDuration, 0).toLong()
        }
    }

    private fun readSpecAndValues(a: TypedArray) {
        val from = a.getFloat(R.styleable.VrsRangeSlider_vrs_valueFrom, 0f)
        val to = a.getFloat(R.styleable.VrsRangeSlider_vrs_valueTo, 100f)
        val discreteId = a.getResourceId(R.styleable.VrsRangeSlider_vrs_discreteValues, 0)
        val discrete = if (discreteId != 0) readFloatArray(discreteId) else emptyList()
        val newSpec = SliderSpec(
            valueFrom = from,
            valueTo = to,
            stepSize = a.getFloat(R.styleable.VrsRangeSlider_vrs_stepSize, 0f),
            discreteValues = discrete,
            mode = SliderMode.entries[a.getInt(R.styleable.VrsRangeSlider_vrs_mode, 1)],
            rangeCount = a.getInt(R.styleable.VrsRangeSlider_vrs_rangeCount, 1),
            minSeparation = a.getFloat(R.styleable.VrsRangeSlider_vrs_minSeparation, 0f),
            maxSeparation = a.getFloat(R.styleable.VrsRangeSlider_vrs_maxSeparation, 0f),
            scale = when (a.getInt(R.styleable.VrsRangeSlider_vrs_valueScale, 0)) {
                1 -> SliderScale.Logarithmic
                else -> SliderScale.Linear
            },
            rangeDraggable = a.getBoolean(R.styleable.VrsRangeSlider_vrs_rangeDraggable, false),
            blockedRanges = a.getResourceId(R.styleable.VrsRangeSlider_vrs_blockedRanges, 0)
                .takeIf { it != 0 }
                ?.let { id -> readFloatArray(id).chunked(2).filter { it.size == 2 }.map { it[0]..it[1] } }
                .orEmpty(),
            markers = readMarkers(a),
            markerSnap = a.getFloat(R.styleable.VrsRangeSlider_vrs_markerSnap, 0f).coerceIn(0f, 1f),
            collision = ThumbCollision.entries[a.getInt(R.styleable.VrsRangeSlider_vrs_thumbCollision, 0)],
            snapMode = SnapMode.entries[a.getInt(R.styleable.VrsRangeSlider_vrs_snapMode, 0)],
            anchorValue = if (a.hasValue(R.styleable.VrsRangeSlider_vrs_anchorValue)) {
                a.getFloat(R.styleable.VrsRangeSlider_vrs_anchorValue, 0f)
            } else {
                null
            },
        )
        spec = newSpec
        val valuesId = a.getResourceId(R.styleable.VrsRangeSlider_vrs_values, 0)
        val initial = when {
            valuesId != 0 -> readFloatArray(valuesId)
            newSpec.isSingleThumb -> listOf(a.getFloat(R.styleable.VrsRangeSlider_vrs_value, newSpec.defaultValues()[0]))
            newSpec.rangeCount == 1 -> listOf(
                a.getFloat(R.styleable.VrsRangeSlider_vrs_startValue, from),
                a.getFloat(R.styleable.VrsRangeSlider_vrs_endValue, to),
            )
            else -> newSpec.defaultValues()
        }
        setValues(initial)
    }

    private fun readMarkers(a: TypedArray): List<SliderMarker> {
        val id = a.getResourceId(R.styleable.VrsRangeSlider_vrs_markers, 0)
        if (id == 0) return emptyList()
        val labels = a.getTextArray(R.styleable.VrsRangeSlider_vrs_markerLabels)
        return readFloatArray(id).mapIndexed { index, value ->
            SliderMarker(value, labels?.getOrNull(index)?.toString()?.takeIf { it.isNotEmpty() })
        }
    }

    private fun readFloatArray(id: Int): List<Float> = resources.obtainTypedArray(id).use { array ->
        (0 until array.length()).map { array.getFloat(it, 0f) }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val length = dp(200f).toInt()
        val thickness = painter.metrics().contentHeight.toInt()
        val vertical = orientation == SliderOrientation.Vertical
        val desiredWidth = (if (vertical) thickness else length) + paddingLeft + paddingRight
        val desiredHeight = (if (vertical) length else thickness) + paddingTop + paddingBottom
        setMeasuredDimension(
            resolveSize(desiredWidth, widthMeasureSpec),
            resolveSize(desiredHeight, heightMeasureSpec),
        )
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        updateGeometry()
    }

    private fun updateGeometry() {
        geometry = SliderGeometry.compute(
            metrics = painter.metrics(),
            width = width.toFloat(),
            height = height.toFloat(),
            paddingLeft = paddingLeft.toFloat(),
            paddingTop = paddingTop.toFloat(),
            paddingRight = paddingRight.toFloat(),
            paddingBottom = paddingBottom.toFloat(),
            isRtl = layoutDirection == LAYOUT_DIRECTION_RTL,
            orientation = orientation,
        )
        accessibilityHelper.invalidateRoot()
    }

    override fun onRtlPropertiesChanged(layoutDirection: Int) {
        super.onRtlPropertiesChanged(layoutDirection)
        if (width > 0) updateGeometry()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val g = geometry ?: return
        if (g.isVertical) {
            canvas.save()
            canvas.translate(0f, height.toFloat())
            canvas.rotate(-90f)
            painter.draw(canvas, g)
            canvas.restore()
        } else {
            painter.draw(canvas, g)
        }
    }

    override fun verifyDrawable(who: Drawable): Boolean =
        who === thumbDrawable || who === thumbIcon || who === activeTrackImage || who in thumbIcons || who === thumbImage || who in thumbImages || super.verifyDrawable(who)

    override fun drawableStateChanged() {
        super.drawableStateChanged()
        invalidate()
    }

    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        if (!enabled) cancelInteraction()
        invalidate()
    }

    internal val thumbIndices: IntRange get() = values.indices

    internal fun thumbX(index: Int): Float = geometry?.xAt(spec.fractionOf(visual[index])) ?: 0f

    internal fun keyboardFocusedThumb(): Int? = accessibilityHelper.keyboardFocusedThumb()

    internal fun iconFor(index: Int): Drawable? = thumbIcons.getOrNull(index) ?: thumbIcon

    internal fun rangeColor(rangeIndex: Int, start: Float, end: Float): Int? {
        val provider = rangeColors ?: return null
        val target = provider.colorFor(rangeIndex, spec.fractionOf(start), spec.fractionOf(end))
        val now = SystemClock.uptimeMillis()
        val transition = rangeColorTransitions[rangeIndex]
        if (transition == null) {
            rangeColorTransitions[rangeIndex] = ColorTransition(target, target, now)
            return target
        }
        if (transition.to != target) {
            rangeColorTransitions[rangeIndex] = ColorTransition(transition.current(now, animationDuration), target, now)
        }
        val current = rangeColorTransitions.getValue(rangeIndex)
        if (now - current.startedAt < animationDuration) postInvalidateOnAnimation()
        return current.current(now, animationDuration)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val g = geometry
        if (!isEnabled || g == null || g.trackWidth <= 0f) return false
        val along = g.alongAxis(event.x, event.y)
        val touchFraction = g.fractionAt(along)
        val touchValue = spec.valueAt(touchFraction)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                stopAutoMove()
                downX = along
                val pick = ThumbPicker.pickAt(
                    spec,
                    values,
                    touchFraction,
                    hitFraction = thumbTouchSize / 2f / g.trackWidth,
                    rangeGrabFraction = thumbWidth / 2f / g.trackWidth,
                )
                val grabbed = values[pick.thumbIndex ?: pick.candidates.first]
                grabOffset = if (pick.isOnThumb) spec.fractionOf(grabbed) - touchFraction else 0f
                if (pick.isOnThumb && (g.isVertical || !isInScrollingContainer())) {
                    beginDrag(pick, spec.valueAt(touchFraction + grabOffset))
                } else {
                    pendingPick = pick
                }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                pendingPick?.let { pick ->
                    if (abs(along - downX) > touchSlop) {
                        pendingPick = null
                        if (!pick.isOnThumb) grabOffset = 0f
                        beginDrag(pick, spec.valueAt(g.fractionAt(downX) + grabOffset))
                    }
                }
                if (isDragging) dragTo(spec.valueAt(touchFraction + grabOffset))
            }

            MotionEvent.ACTION_UP -> {
                if (isDragging) {
                    endDrag()
                } else {
                    pendingPick?.let { tapAt(it, touchValue) }
                    pendingPick = null
                }
                performClick()
            }

            MotionEvent.ACTION_CANCEL -> cancelInteraction()
        }
        return true
    }

    override fun performClick(): Boolean = super.performClick()

    private fun beginDrag(pick: ThumbPick, startValue: Float) {
        valueAnimator?.cancel()
        visual = values
        val s = DragSession(spec, values, pick, startValue)
        session = s
        isDragging = true
        parent?.requestDisallowInterceptTouchEvent(true)
        activeRange = s.rangeIndex
        s.thumbIndex?.let(::startTracking)
    }

    private fun dragTo(touchValue: Float) {
        val s = session ?: return
        val hadThumb = s.thumbIndex != null
        val changed = s.dragTo(touchValue)
        val thumb = s.thumbIndex
        if (!hadThumb && thumb != null) startTracking(thumb)
        visual = s.visual
        if (changed) commitValues(s.values, fromUser = true)
        when {
            s.hitLimit && isLimitHapticOn -> buzz(limit = true)
            s.hitMarker && isLimitHapticOn -> buzz(limit = false)
            changed && spec.isDiscrete -> tick()
        }
        invalidate()
    }

    private fun endDrag() {
        val s = session ?: return
        animateVisualTo(s.finish())
        session = null
        isDragging = false
        activeThumb?.let(::stopTracking)
    }

    private fun tapAt(pick: ThumbPick, touchValue: Float) {
        val thumb = ThumbPicker.resolveByDirection(pick, touchValue - values[pick.candidates.first])
        val target = spec.moveThumb(values, thumb, touchValue)
        startTracking(thumb)
        if (target != values) {
            commitValues(target, fromUser = true)
            if (spec.isDiscrete) tick()
        }
        animateVisualTo(target)
        stopTracking(thumb)
    }

    private fun cancelInteraction() {
        pendingPick = null
        if (isDragging) endDrag()
    }

    private fun startTracking(thumb: Int) {
        activeThumb = thumb
        hasBeenTouched = true
        animatePress(thumb, 1f)
        activeRange?.let { animatePress(it * 2 + 1, 1f) }
        syncTooltips(animate = true)
        touchListeners.toList().forEach { it.onStartTracking(this, thumb) }
    }

    private fun stopTracking(thumb: Int) {
        activeThumb = null
        activeRange?.let { animatePress(it * 2 + 1, 0f) }
        activeRange = null
        animatePress(thumb, 0f)
        syncTooltips(animate = true)
        touchListeners.toList().forEach { it.onStopTracking(this, thumb) }
    }

    private fun isInScrollingContainer(): Boolean {
        var p = parent
        while (p is ViewGroup) {
            if (p.shouldDelayChildPressedState()) return true
            p = p.parent
        }
        return false
    }

    private fun tick() {
        if (!isHapticFeedbackOn) return
        val feedback = if (Build.VERSION.SDK_INT >= 34) {
            HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        performHapticFeedback(feedback)
    }

    /** A firmer buzz than [tick]: a reject double tap at a limit, a confirm tap on a marker. */
    private fun buzz(limit: Boolean) {
        if (!isHapticFeedbackOn) return
        val feedback = when {
            Build.VERSION.SDK_INT >= 30 -> if (limit) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.CONFIRM
            limit -> HapticFeedbackConstants.LONG_PRESS
            else -> HapticFeedbackConstants.VIRTUAL_KEY
        }
        performHapticFeedback(feedback)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (isEnabled) {
            val jump = when (keyCode) {
                KeyEvent.KEYCODE_MOVE_HOME -> SliderJump.Home
                KeyEvent.KEYCODE_MOVE_END -> SliderJump.End
                KeyEvent.KEYCODE_PAGE_UP -> SliderJump.PageUp
                KeyEvent.KEYCODE_PAGE_DOWN -> SliderJump.PageDown
                else -> null
            }
            if (jump != null) {
                val thumb = keyboardFocusedThumb() ?: values.lastIndex
                applyUserValues(spec.jump(values, thumb, jump, wholeRange = event.isShiftPressed))
                return true
            }
            val rtl = layoutDirection == LAYOUT_DIRECTION_RTL && orientation == SliderOrientation.Horizontal
            val vertical = orientation == SliderOrientation.Vertical
            val direction = when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> if (vertical) 1 else 0
                KeyEvent.KEYCODE_DPAD_DOWN -> if (vertical) -1 else 0
                KeyEvent.KEYCODE_DPAD_RIGHT -> if (rtl) -1 else 1
                KeyEvent.KEYCODE_DPAD_LEFT -> if (rtl) 1 else -1
                KeyEvent.KEYCODE_PLUS, KeyEvent.KEYCODE_EQUALS -> 1
                KeyEvent.KEYCODE_MINUS -> -1
                else -> 0
            }
            if (direction != 0) {
                val thumb = keyboardFocusedThumb() ?: values.lastIndex
                if (!(event.isShiftPressed && stepRange(thumb, direction))) stepThumb(thumb, direction)
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean =
        accessibilityHelper.dispatchKeyEvent(event) || super.dispatchKeyEvent(event)

    override fun dispatchHoverEvent(event: MotionEvent): Boolean =
        accessibilityHelper.dispatchHoverEvent(event) || super.dispatchHoverEvent(event)

    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        accessibilityHelper.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        invalidate()
    }

    internal fun stepThumb(index: Int, direction: Int): Boolean =
        setThumbFromUser(index, spec.stepFrom(values[index], direction))

    /** Moves the range that owns thumb [index] one step, when [isRangeDraggable] is on. */
    internal fun stepRange(index: Int, direction: Int): Boolean {
        if (!spec.rangeDraggable) return false
        return applyUserValues(spec.stepRange(values, spec.rangeIndexOf(index), direction))
    }

    internal fun setThumbFromUser(index: Int, target: Float): Boolean =
        applyUserValues(spec.moveThumb(values, index, target))

    private fun applyUserValues(next: List<Float>): Boolean {
        if (next == values) return false
        if (!hasBeenTouched) {
            hasBeenTouched = true
            syncTooltips(animate = true)
        }
        commitValues(next, fromUser = true)
        animateVisualTo(next)
        return true
    }

    internal fun describe(index: Int): String {
        val label = when {
            spec.isSingleThumb -> context.getString(R.string.vrs_value_thumb_description)
            spec.isIndependent -> context.getString(if (index == 0) R.string.vrs_first_thumb_description else R.string.vrs_second_thumb_description)
            spec.rangeCount == 1 && index == 0 -> context.getString(R.string.vrs_start_thumb_description)
            spec.rangeCount == 1 -> context.getString(R.string.vrs_end_thumb_description)
            index % 2 == 0 -> context.getString(R.string.vrs_multi_start_thumb_description, index / 2 + 1)
            else -> context.getString(R.string.vrs_multi_end_thumb_description, index / 2 + 1)
        }
        val prefix = contentDescription?.let { "$it, " } ?: ""
        return "$prefix$label, ${valueFormatter.format(values[index])}"
    }

    private fun applyValues(next: List<Float>, fromUser: Boolean, animate: Boolean) {
        if (animate && isLaidOut) {
            animateVisualTo(next)
        } else {
            valueAnimator?.cancel()
            visual = next
        }
        commitValues(next, fromUser)
        invalidate()
    }

    private fun commitValues(next: List<Float>, fromUser: Boolean) {
        if (next == values) return
        values = next
        accessibilityHelper.onValuesChanged()
        for (listener in valueListeners.toList()) {
            if (values !== next) break
            listener.onValuesChanged(this, next, fromUser)
        }
    }

    private fun animateVisualTo(target: List<Float>) {
        valueAnimator?.cancel()
        if (visual == target || animationDuration <= 0 || visual.size != target.size) {
            visual = target
            invalidate()
            return
        }
        val from = visual
        valueAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = animationDuration
            interpolator = easing
            addUpdateListener { animator ->
                val t = animator.animatedValue as Float
                visual = List(target.size) { spec.lerp(from[it], target[it], t) }
                invalidate()
            }
            start()
        }
    }

    private fun animatePress(thumb: Int, to: Float) = animateSlot(pressAnimators, pressProgress, thumb, to)

    private fun syncTooltips(animate: Boolean) {
        for (thumb in tooltipProgress.indices) {
            val visible = when (tooltipMode) {
                TooltipMode.Never -> false
                TooltipMode.Always -> true
                TooltipMode.AfterFirstTouch -> hasBeenTouched
                TooltipMode.WhileDragging -> activeThumb == thumb || activeRange == thumb / 2
            }
            val target = if (visible) 1f else 0f
            if (animate) {
                animateSlot(tooltipAnimators, tooltipProgress, thumb, target)
            } else {
                tooltipAnimators[thumb]?.cancel()
                tooltipProgress[thumb] = target
            }
        }
        invalidate()
    }

    private fun animateSlot(animators: Array<ValueAnimator?>, progress: FloatArray, index: Int, to: Float) {
        if (index !in progress.indices) return
        animators[index]?.cancel()
        if (progress[index] == to) return
        if (animationDuration <= 0) {
            progress[index] = to
            invalidate()
            return
        }
        animators[index] = ValueAnimator.ofFloat(progress[index], to).apply {
            duration = animationDuration
            interpolator = easing
            addUpdateListener {
                progress[index] = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun resetThumbState() {
        pressAnimators.forEach { it?.cancel() }
        tooltipAnimators.forEach { it?.cancel() }
        val count = spec.thumbCount
        pressProgress = FloatArray(count)
        tooltipProgress = FloatArray(count)
        pressAnimators = arrayOfNulls(count)
        tooltipAnimators = arrayOfNulls(count)
        rangeColorTransitions.clear()
        activeThumb = null
        activeRange = null
    }

    override fun onDetachedFromWindow() {
        stopAutoMove()
        valueAnimator?.cancel()
        pressAnimators.forEach { it?.cancel() }
        tooltipAnimators.forEach { it?.cancel() }
        super.onDetachedFromWindow()
    }

    override fun onSaveInstanceState(): Parcelable = bundleOf(
        KEY_SUPER_STATE to super.onSaveInstanceState(),
        KEY_VALUES to values.toFloatArray(),
        KEY_TOUCHED to hasBeenTouched,
    )

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state !is Bundle) {
            super.onRestoreInstanceState(state)
            return
        }
        super.onRestoreInstanceState(BundleCompat.getParcelable(state, KEY_SUPER_STATE, Parcelable::class.java))
        hasBeenTouched = state.getBoolean(KEY_TOUCHED)
        state.getFloatArray(KEY_VALUES)?.let { setValues(it.toList()) }
        syncTooltips(animate = false)
    }

    private fun refreshLayout() {
        requestLayout()
        if (width > 0) updateGeometry()
        syncTooltips(animate = false)
        invalidate()
    }

    private fun <T> style(initial: T, layout: Boolean = false) = object : ReadWriteProperty<Any?, T> {
        private var current = initial
        override fun getValue(thisRef: Any?, property: KProperty<*>): T = current
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
            if (current == value) return
            current = value
            if (layout) refreshLayout() else invalidate()
        }
    }

    private fun dp(value: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    private fun sp(value: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)

    private fun resolveThemeColor(attr: Int, fallback: Int): Int {
        val out = TypedValue()
        val resolved = context.theme.resolveAttribute(attr, out, true)
        val isColor = out.type in TypedValue.TYPE_FIRST_COLOR_INT..TypedValue.TYPE_LAST_COLOR_INT
        return if (resolved && isColor) out.data else fallback
    }

    private fun TypedArray.colorOrNull(index: Int): Int? = if (hasValue(index)) getColor(index, 0) else null

    private fun TypedArray.dimensionOrNull(index: Int): Float? = if (hasValue(index)) getDimension(index, 0f) else null

    private class ColorTransition(val from: Int, val to: Int, val startedAt: Long) {
        fun current(now: Long, duration: Long): Int {
            if (duration <= 0) return to
            val t = ((now - startedAt).toFloat() / duration).coerceIn(0f, 1f)
            return RangeColorProvider.blend(from, to, t)
        }
    }

    companion object {
        private const val DEFAULT_PRIMARY = 0xFF2747E8.toInt()
        private const val DEFAULT_LABEL_COLOR = 0xFF66708A.toInt()
        private const val DEFAULT_MARKER_COLOR = 0xFF334155.toInt()
        private const val KEY_SUPER_STATE = "vrs_super_state"
        private const val KEY_VALUES = "vrs_values"
        private const val KEY_TOUCHED = "vrs_touched"

        fun create(context: Context, animation: SliderAnimation = SliderAnimation.Smooth): VRRangeSlider =
            VRRangeSlider(context).apply { sliderAnimation = animation }

        internal fun withAlpha(@ColorInt color: Int, alpha: Float): Int =
            (color and 0x00FFFFFF) or ((Color.alpha(color) * alpha).toInt() shl 24)
    }
}
