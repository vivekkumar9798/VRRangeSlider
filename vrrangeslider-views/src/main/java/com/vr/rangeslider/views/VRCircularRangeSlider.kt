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
import android.os.Parcelable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.annotation.Px
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.content.res.use
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import com.vr.rangeslider.core.animation.SliderAnimation
import com.vr.rangeslider.core.color.SliderGradient
import com.vr.rangeslider.core.engine.DragSession
import com.vr.rangeslider.core.engine.SliderJump
import com.vr.rangeslider.core.engine.jump
import com.vr.rangeslider.core.engine.ThumbPick
import com.vr.rangeslider.core.engine.ThumbPicker
import com.vr.rangeslider.core.format.ValueFormatter
import com.vr.rangeslider.core.layout.CircularGeometry
import com.vr.rangeslider.core.model.CircularDirection
import com.vr.rangeslider.core.model.RangeColorProvider
import com.vr.rangeslider.core.model.SliderMarker
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderSpec
import com.vr.rangeslider.core.model.SnapMode
import com.vr.rangeslider.core.model.ThumbCollision
import com.vr.rangeslider.core.motion.AutoMove
import com.vr.rangeslider.core.motion.AutoMoveRepeat
import com.vr.rangeslider.views.internal.accessibility.AccessibleSlider
import com.vr.rangeslider.views.internal.accessibility.SliderAccessibilityHelper
import com.vr.rangeslider.views.internal.draw.CircularPainter
import com.vr.rangeslider.views.internal.motion.AutoMoveDriver
import com.vr.rangeslider.views.listener.OnCircularTouchListener
import com.vr.rangeslider.views.listener.OnCircularValuesChangeListener
import kotlin.math.hypot
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty
import kotlin.time.Duration

class VRCircularRangeSlider(
    context: Context,
    attrs: AttributeSet?,
    defStyleAttr: Int,
    defStyleRes: Int,
) : View(context, attrs, defStyleAttr) {

    constructor(context: Context) : this(context, null)

    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, R.attr.vrs_circularSliderStyle)

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) :
        this(context, attrs, defStyleAttr, R.style.Vrs_Widget_CircularRangeSlider)

    var spec: SliderSpec = SliderSpec()
        set(value) {
            val countChanged = value.thumbCount != field.thumbCount
            field = value
            if (countChanged) {
                pressProgress = FloatArray(value.thumbCount)
                pressAnimators.forEach { it?.cancel() }
                pressAnimators = arrayOfNulls(value.thumbCount)
            }
            applyValues(value.normalize(values), fromUser = false, animate = false)
            invalidate()
        }

    var values: List<Float> = spec.defaultValues()
        private set

    /** Pins across the ring, such as "Bedtime", with an optional label just inside it. */
    var markers: List<SliderMarker>
        get() = spec.markers
        set(value) {
            spec = spec.copy(markers = value)
        }

    /** How close a dragged thumb must come to a marker to snap onto it, as a fraction of the ring. 0 turns it off. */
    var markerSnap: Float
        get() = spec.markerSnap
        set(value) {
            spec = spec.copy(markerSnap = value.coerceIn(0f, 1f))
        }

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

    var thumbCollision: ThumbCollision
        get() = spec.collision
        set(value) {
            spec = spec.copy(collision = value)
        }

    var snapMode: SnapMode
        get() = spec.snapMode
        set(value) {
            spec = spec.copy(snapMode = value)
        }

    var value: Float
        get() = values.first()
        set(value) = setValues(listOf(value))

    val startValue: Float get() = values.first()

    val endValue: Float get() = values.last()

    val ranges: List<ClosedFloatingPointRange<Float>>
        get() = if (spec.isSingleThumb) listOf(spec.anchor..values.first()) else values.chunked(2).map { it[0]..it[1] }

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
        autoMover.start(AutoMove(spec.normalize(from), spec.normalize(to), duration, repeat, animation))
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

    fun setValues(values: List<Float>, animate: Boolean = false) =
        applyValues(spec.normalize(values), fromUser = false, animate = animate)

    fun setValues(start: Float, end: Float, animate: Boolean = false) = setValues(listOf(start, end), animate)

    fun setRanges(ranges: List<ClosedFloatingPointRange<Float>>, animate: Boolean = false) {
        if (ranges.size != spec.rangeCount) spec = spec.copy(rangeCount = ranges.size.coerceAtLeast(1))
        setValues(ranges.flatMap { listOf(it.start, it.endInclusive) }, animate)
    }

    var startAngle: Float by style(DEFAULT_START_ANGLE)

    var sweepAngle: Float by style(DEFAULT_SWEEP_ANGLE)

    var direction: CircularDirection by style(CircularDirection.Clockwise)

    fun clockwise() {
        direction = CircularDirection.Clockwise
    }

    fun anticlockwise() {
        direction = CircularDirection.Anticlockwise
    }

    @get:Px var trackWidth: Float by style(dp(12f))

    @get:ColorInt var trackColor: Int by style(0)

    @get:ColorInt var activeTrackColor: Int by style(DEFAULT_PRIMARY)

    var activeTrackGradient: IntArray? by style(null)

    fun setActiveTrackGradient(gradient: SliderGradient) {
        activeTrackGradient = gradient.colors
    }

    var rangeColors: RangeColorProvider? by style(null)

    var tintThumbsWithRangeColor: Boolean by style(true)

    var highlightActiveRange: Boolean by style(true)

    var showTicks: Boolean by style(false)

    @get:ColorInt var tickColor: Int by style(0)

    @get:ColorInt var activeTickColor: Int by style(Color.WHITE)

    @get:Px var tickSize: Float by style(dp(4f))

    @get:ColorInt var markerColor: Int by style(DEFAULT_MARKER)

    @get:ColorInt var markerLabelColor: Int by style(DEFAULT_CAPTION)

    @get:Px var markerWidth: Float by style(dp(2f))

    /** Full length of a marker pin across the ring. */
    @get:Px var markerHeight: Float by style(dp(20f))

    @get:Px var markerLabelTextSize: Float by style(sp(11f))

    @get:Px var markerLabelMargin: Float by style(dp(6f))

    @get:Px var thumbSize: Float by style(dp(26f))

    @get:ColorInt var thumbColor: Int by style(Color.WHITE)

    @get:ColorInt var thumbStrokeColor: Int by style(DEFAULT_PRIMARY)

    @get:Px var thumbStrokeWidth: Float by style(dp(3f))

    @get:Px var thumbElevation: Float by style(dp(2f))

    var thumbPressedScale: Float by style(1.15f)

    @get:Px var thumbTouchSize: Float by style(dp(48f))

    @get:ColorInt var haloColor: Int by style(0)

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
            field = value?.mutate()
            invalidate()
        }

    var thumbIcons: List<Drawable?> = emptyList()
        set(value) {
            field = value.map { it?.mutate() }
            invalidate()
        }

    var thumbIconTint: Int? by style(null)

    @get:Px var thumbIconSize: Float by style(dp(14f))

    var showCenterLabel: Boolean by style(true)

    var centerCaption: CharSequence? by style(null)

    @get:Px var centerTextSize: Float by style(sp(28f))

    @get:ColorInt var centerTextColor: Int by style(DEFAULT_TEXT)

    @get:Px var centerCaptionSize: Float by style(sp(13f))

    @get:ColorInt var centerCaptionColor: Int by style(DEFAULT_CAPTION)

    var centerLabelProvider: ((List<Float>) -> CharSequence)? by style(null)

    var rangeSeparator: String by style(" - ")

    var valueFormatter: ValueFormatter by style(ValueFormatter.Default)

    var typeface: Typeface? by style(null)

    var isHapticFeedbackOn: Boolean = true

    /** When true (the default) a drag that runs into a limit, or lands on a marker, gives a short vibration. */
    var isLimitHapticOn: Boolean = true

    var sliderAnimation: SliderAnimation = SliderAnimation.Smooth
        set(value) {
            field = value
            animationDuration = value.durationMillis.toLong()
        }

    var animationDuration: Long = SliderAnimation.Smooth.durationMillis.toLong()

    private val valueListeners = mutableListOf<OnCircularValuesChangeListener>()
    private val touchListeners = mutableListOf<OnCircularTouchListener>()

    fun addOnValuesChangeListener(listener: OnCircularValuesChangeListener) {
        valueListeners += listener
    }

    fun removeOnValuesChangeListener(listener: OnCircularValuesChangeListener) {
        valueListeners -= listener
    }

    fun addOnSliderTouchListener(listener: OnCircularTouchListener) {
        touchListeners += listener
    }

    fun removeOnSliderTouchListener(listener: OnCircularTouchListener) {
        touchListeners -= listener
    }

    internal var geometry: CircularGeometry? = null
        private set

    internal var visual: List<Float> = values
        private set

    internal var pressProgress = FloatArray(spec.thumbCount)
        private set

    internal val thumbIndices: IntRange get() = values.indices

    private val painter = CircularPainter(this)
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private val easing = TimeInterpolator { sliderAnimation.transform(it) }
    private var valueAnimator: ValueAnimator? = null
    private var pressAnimators = arrayOfNulls<ValueAnimator>(spec.thumbCount)
    private var session: DragSession? = null
    private var pendingPick: ThumbPick? = null
    private var downX = 0f
    private var downY = 0f
    private var downValue = 0f
    private var lastFraction: Float? = null

    private val accessibility = object : AccessibleSlider {
        override val spec get() = this@VRCircularRangeSlider.spec
        override val values get() = this@VRCircularRangeSlider.values
        override val thumbIndices get() = this@VRCircularRangeSlider.thumbIndices
        override val thumbTouchSize get() = this@VRCircularRangeSlider.thumbTouchSize
        override fun isEnabled() = this@VRCircularRangeSlider.isEnabled
        override fun describe(index: Int) = this@VRCircularRangeSlider.describe(index)
        override fun stepThumb(index: Int, direction: Int) =
            setThumbFromUser(index, this@VRCircularRangeSlider.spec.stepFrom(this@VRCircularRangeSlider.values[index], direction))
        override fun setThumbFromUser(index: Int, target: Float) = this@VRCircularRangeSlider.setThumbFromUser(index, target)
        override fun thumbCenter(index: Int, out: PointF): Boolean {
            val g = geometry ?: return false
            val fraction = this@VRCircularRangeSlider.spec.fractionOf(visual[index])
            out.set(g.xAt(fraction), g.yAt(fraction))
            return true
        }
    }
    private val accessibilityHelper = SliderAccessibilityHelper(this, accessibility)

    init {
        val primary = resolvePrimary()
        context.obtainStyledAttributes(attrs, R.styleable.VrsCircularRangeSlider, defStyleAttr, defStyleRes).use { a ->
            readStyle(a, primary)
            readSpec(a)
            isEnabled = a.getBoolean(R.styleable.VrsCircularRangeSlider_android_enabled, true)
        }
        isFocusable = true
        ViewCompat.setAccessibilityDelegate(this, accessibilityHelper)
        if (importantForAccessibility == IMPORTANT_FOR_ACCESSIBILITY_AUTO) {
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        }
    }

    private fun readStyle(a: TypedArray, primary: Int) {
        startAngle = a.getFloat(R.styleable.VrsCircularRangeSlider_vrs_startAngle, DEFAULT_START_ANGLE)
        sweepAngle = a.getFloat(R.styleable.VrsCircularRangeSlider_vrs_sweepAngle, DEFAULT_SWEEP_ANGLE)
        direction = CircularDirection.entries[a.getInt(R.styleable.VrsCircularRangeSlider_vrs_direction, 0)]
        trackWidth = a.getDimension(R.styleable.VrsCircularRangeSlider_vrs_trackHeight, trackWidth)
        activeTrackColor = a.getColor(R.styleable.VrsCircularRangeSlider_vrs_activeTrackColor, primary)
        trackColor = a.getColor(R.styleable.VrsCircularRangeSlider_vrs_trackColor, withAlpha(activeTrackColor, 0.16f))
        val gradient = listOfNotNull(
            a.colorOrNull(R.styleable.VrsCircularRangeSlider_vrs_activeTrackStartColor),
            a.colorOrNull(R.styleable.VrsCircularRangeSlider_vrs_activeTrackCenterColor),
            a.colorOrNull(R.styleable.VrsCircularRangeSlider_vrs_activeTrackEndColor),
        )
        activeTrackGradient = gradient.takeIf { it.size >= 2 }?.toIntArray()
        val preset = a.getInt(R.styleable.VrsCircularRangeSlider_vrs_gradientPreset, -1)
        if (preset >= 0) activeTrackGradient = SliderGradient.entries[preset].colors
        val rangeColorsId = a.getResourceId(R.styleable.VrsCircularRangeSlider_vrs_rangeColors, 0)
        if (rangeColorsId != 0) {
            val colors = resources.obtainTypedArray(rangeColorsId).use { array -> IntArray(array.length()) { array.getColor(it, 0) } }
            if (colors.isNotEmpty()) rangeColors = RangeColorProvider.cycle(*colors)
        }
        tintThumbsWithRangeColor = a.getBoolean(R.styleable.VrsCircularRangeSlider_vrs_tintThumbsWithRangeColor, true)
        highlightActiveRange = a.getBoolean(R.styleable.VrsCircularRangeSlider_vrs_highlightActiveRange, true)
        showTicks = a.getBoolean(R.styleable.VrsCircularRangeSlider_vrs_showTicks, false)
        tickColor = a.getColor(R.styleable.VrsCircularRangeSlider_vrs_tickColor, withAlpha(activeTrackColor, 0.5f))
        activeTickColor = a.getColor(R.styleable.VrsCircularRangeSlider_vrs_activeTickColor, withAlpha(Color.WHITE, 0.8f))
        thumbSize = a.getDimension(R.styleable.VrsCircularRangeSlider_vrs_thumbWidth, thumbSize)
        thumbColor = a.getColor(R.styleable.VrsCircularRangeSlider_vrs_thumbColor, Color.WHITE)
        thumbStrokeColor = a.getColor(R.styleable.VrsCircularRangeSlider_vrs_thumbStrokeColor, primary)
        thumbStrokeWidth = a.getDimension(R.styleable.VrsCircularRangeSlider_vrs_thumbStrokeWidth, thumbStrokeWidth)
        thumbElevation = a.getDimension(R.styleable.VrsCircularRangeSlider_vrs_thumbElevation, thumbElevation)
        haloColor = a.getColor(R.styleable.VrsCircularRangeSlider_vrs_haloColor, withAlpha(primary, 0.18f))
        thumbIcon = a.getDrawable(R.styleable.VrsCircularRangeSlider_vrs_thumbIcon)
        thumbImage = a.getDrawable(R.styleable.VrsCircularRangeSlider_vrs_thumbImage)
        val startImage = a.getDrawable(R.styleable.VrsCircularRangeSlider_vrs_startThumbImage)
        val endImage = a.getDrawable(R.styleable.VrsCircularRangeSlider_vrs_endThumbImage)
        if (startImage != null || endImage != null) thumbImages = listOf(startImage, endImage)
        val startIcon = a.getDrawable(R.styleable.VrsCircularRangeSlider_vrs_startThumbIcon)
        val endIcon = a.getDrawable(R.styleable.VrsCircularRangeSlider_vrs_endThumbIcon)
        if (startIcon != null || endIcon != null) thumbIcons = listOf(startIcon, endIcon)
        thumbIconTint = a.colorOrNull(R.styleable.VrsCircularRangeSlider_vrs_thumbIconTint)
        thumbIconSize = a.getDimension(R.styleable.VrsCircularRangeSlider_vrs_thumbIconSize, thumbIconSize)
        showCenterLabel = a.getBoolean(R.styleable.VrsCircularRangeSlider_vrs_showCenterLabel, true)
        centerCaption = a.getText(R.styleable.VrsCircularRangeSlider_vrs_centerCaption)
        centerTextSize = a.getDimension(R.styleable.VrsCircularRangeSlider_vrs_centerTextSize, centerTextSize)
        centerTextColor = a.getColor(R.styleable.VrsCircularRangeSlider_vrs_centerTextColor, DEFAULT_TEXT)
        centerCaptionColor = a.getColor(R.styleable.VrsCircularRangeSlider_vrs_centerCaptionColor, DEFAULT_CAPTION)
        a.getString(R.styleable.VrsCircularRangeSlider_vrs_rangeSeparator)?.let { rangeSeparator = it }
        var formatter = when (a.getInt(R.styleable.VrsCircularRangeSlider_vrs_labelFormat, 0)) {
            1 -> ValueFormatter.timeOfDay(is24Hour = false)
            2 -> ValueFormatter.timeOfDay(is24Hour = true)
            else -> ValueFormatter.Default
        }
        a.getString(R.styleable.VrsCircularRangeSlider_vrs_labelPrefix)?.let { formatter = formatter.withPrefix(it) }
        a.getString(R.styleable.VrsCircularRangeSlider_vrs_labelSuffix)?.let { formatter = formatter.withSuffix(it) }
        valueFormatter = formatter
        val fontId = a.getResourceId(R.styleable.VrsCircularRangeSlider_vrs_fontFamily, 0)
        if (fontId != 0 && !isInEditMode) typeface = ResourcesCompat.getFont(context, fontId)
        isHapticFeedbackOn = a.getBoolean(R.styleable.VrsCircularRangeSlider_vrs_hapticFeedback, true)
        isLimitHapticOn = a.getBoolean(R.styleable.VrsCircularRangeSlider_vrs_limitHaptic, true)
        markerColor = a.getColor(R.styleable.VrsCircularRangeSlider_vrs_markerColor, markerColor)
        markerLabelColor = a.getColor(R.styleable.VrsCircularRangeSlider_vrs_markerLabelColor, markerLabelColor)
        markerWidth = a.getDimension(R.styleable.VrsCircularRangeSlider_vrs_markerWidth, markerWidth)
        markerHeight = a.getDimension(R.styleable.VrsCircularRangeSlider_vrs_markerHeight, markerHeight)
        markerLabelTextSize = a.getDimension(R.styleable.VrsCircularRangeSlider_vrs_markerLabelTextSize, markerLabelTextSize)
        markerLabelMargin = a.getDimension(R.styleable.VrsCircularRangeSlider_vrs_markerLabelMargin, markerLabelMargin)
        sliderAnimation = SliderAnimation.entries[a.getInt(R.styleable.VrsCircularRangeSlider_vrs_animation, SliderAnimation.Smooth.ordinal)]
        if (a.hasValue(R.styleable.VrsCircularRangeSlider_vrs_animationDuration)) {
            animationDuration = a.getInt(R.styleable.VrsCircularRangeSlider_vrs_animationDuration, 0).toLong()
        }
    }

    private fun readSpec(a: TypedArray) {
        val from = a.getFloat(R.styleable.VrsCircularRangeSlider_vrs_valueFrom, 0f)
        val to = a.getFloat(R.styleable.VrsCircularRangeSlider_vrs_valueTo, 100f)
        val discreteId = a.getResourceId(R.styleable.VrsCircularRangeSlider_vrs_discreteValues, 0)
        val discrete = if (discreteId != 0) readFloats(discreteId) else emptyList()
        val mode = SliderMode.entries[a.getInt(R.styleable.VrsCircularRangeSlider_vrs_mode, SliderMode.Range.ordinal)]
        spec = SliderSpec(
            valueFrom = from,
            valueTo = to,
            stepSize = a.getFloat(R.styleable.VrsCircularRangeSlider_vrs_stepSize, 0f),
            discreteValues = discrete,
            mode = mode,
            rangeCount = a.getInt(R.styleable.VrsCircularRangeSlider_vrs_rangeCount, 1).coerceAtLeast(1),
            minSeparation = a.getFloat(R.styleable.VrsCircularRangeSlider_vrs_minSeparation, 0f),
            collision = ThumbCollision.entries[a.getInt(R.styleable.VrsCircularRangeSlider_vrs_thumbCollision, 0)],
            snapMode = SnapMode.entries[a.getInt(R.styleable.VrsCircularRangeSlider_vrs_snapMode, 0)],
            markers = readMarkers(a),
            markerSnap = a.getFloat(R.styleable.VrsCircularRangeSlider_vrs_markerSnap, 0f).coerceIn(0f, 1f),
            anchorValue = if (a.hasValue(R.styleable.VrsCircularRangeSlider_vrs_anchorValue)) {
                a.getFloat(R.styleable.VrsCircularRangeSlider_vrs_anchorValue, 0f)
            } else {
                null
            },
        )
        val valuesId = a.getResourceId(R.styleable.VrsCircularRangeSlider_vrs_values, 0)
        val initial = when {
            valuesId != 0 -> readFloats(valuesId)
            spec.isSingleThumb -> listOf(a.getFloat(R.styleable.VrsCircularRangeSlider_vrs_value, spec.defaultValues().first()))
            else -> listOf(
                a.getFloat(R.styleable.VrsCircularRangeSlider_vrs_startValue, spec.defaultValues().first()),
                a.getFloat(R.styleable.VrsCircularRangeSlider_vrs_endValue, spec.defaultValues().last()),
            )
        }
        applyValues(spec.normalize(initial), fromUser = false, animate = false)
    }

    private fun readFloats(id: Int): List<Float> = resources.obtainTypedArray(id).use { array ->
        List(array.length()) { array.getFloat(it, 0f) }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desired = dp(DEFAULT_SIZE_DP).toInt()
        val width = resolveSize(desired + paddingLeft + paddingRight, widthMeasureSpec)
        val height = resolveSize(desired + paddingTop + paddingBottom, heightMeasureSpec)
        setMeasuredDimension(width, height)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateGeometry()
    }

    private fun updateGeometry() {
        if (width == 0) return
        val inset = maxOf(thumbSize * thumbPressedScale / 2f, trackWidth * HIGHLIGHT_SCALE / 2f, thumbTouchSize / 2f)
        geometry = CircularGeometry.compute(
            width.toFloat(),
            height.toFloat(),
            paddingLeft.toFloat(),
            paddingTop.toFloat(),
            paddingRight.toFloat(),
            paddingBottom.toFloat(),
            inset,
            startAngle,
            sweepAngle,
            direction,
        )
        accessibilityHelper.invalidateRoot()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val g = geometry ?: return
        painter.draw(canvas, g)
    }

    internal fun iconFor(index: Int): Drawable? = thumbIcons.getOrNull(index) ?: thumbIcon

    internal fun keyboardFocusedThumb(): Int? = accessibilityHelper.keyboardFocusedThumb()

    internal fun centerLabel(): CharSequence {
        centerLabelProvider?.let { return it(values) }
        return when {
            spec.isSingleThumb -> valueFormatter.format(values.first())
            else -> values.chunked(2).joinToString("\n") { valueFormatter.format(it[0]) + rangeSeparator + valueFormatter.format(it[1]) }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val g = geometry
        if (!isEnabled || g == null || g.radius <= 0f) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                stopAutoMove()
                if (g.distanceFromRing(event.x, event.y) > thumbTouchSize) return false
                parent?.requestDisallowInterceptTouchEvent(true)
                downX = event.x
                downY = event.y
                val fraction = g.fractionAt(event.x, event.y)
                downValue = spec.valueAt(fraction)
                lastFraction = fraction
                val hitRadius = thumbTouchSize / 2f / g.arcLength * spec.span
                val pick = ThumbPicker.pick(spec, values, downValue, hitRadius)
                if (pick.isOnThumb) beginDrag(pick, values[pick.thumbIndex ?: pick.candidates.first]) else pendingPick = pick
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val fraction = g.fractionAt(event.x, event.y, lastFraction)
                lastFraction = fraction
                val touchValue = spec.valueAt(fraction)
                pendingPick?.let { pick ->
                    if (hypot(event.x - downX, event.y - downY) > touchSlop) {
                        pendingPick = null
                        beginDrag(pick, downValue)
                    }
                }
                session?.let { dragTo(it, touchValue) }
            }

            MotionEvent.ACTION_UP -> {
                val active = session
                if (active != null) {
                    endDrag(active)
                } else {
                    pendingPick?.let { tapAt(it, spec.valueAt(g.fractionAt(event.x, event.y))) }
                }
                pendingPick = null
                performClick()
            }

            MotionEvent.ACTION_CANCEL -> {
                session?.let { endDrag(it) }
                pendingPick = null
            }
        }
        return true
    }

    override fun performClick(): Boolean = super.performClick()

    private fun beginDrag(pick: ThumbPick, startValue: Float) {
        valueAnimator?.cancel()
        visual = values
        session = DragSession(spec, values, pick, startValue).also { s -> s.thumbIndex?.let(::startTracking) }
    }

    private fun dragTo(active: DragSession, touchValue: Float) {
        val hadThumb = active.thumbIndex != null
        val changed = active.dragTo(touchValue)
        val thumb = active.thumbIndex
        if (!hadThumb && thumb != null) startTracking(thumb)
        visual = active.visual
        if (changed) commitValues(active.values, fromUser = true)
        when {
            active.hitLimit && isLimitHapticOn -> buzz(limit = true)
            active.hitMarker && isLimitHapticOn -> buzz(limit = false)
            changed -> tick()
        }
        invalidate()
    }

    private fun endDrag(active: DragSession) {
        val final = active.finish()
        session = null
        lastFraction = null
        commitValues(final, fromUser = true)
        animateVisualTo(final)
        active.thumbIndex?.let(::stopTracking)
    }

    private fun tapAt(pick: ThumbPick, touchValue: Float) {
        val current = values[pick.thumbIndex ?: pick.candidates.first]
        val thumb = ThumbPicker.resolveByDirection(pick, touchValue - current)
        startTracking(thumb)
        setThumbFromUser(thumb, touchValue)
        stopTracking(thumb)
    }

    private fun startTracking(thumb: Int) {
        animatePress(thumb, 1f)
        touchListeners.toList().forEach { it.onStartTracking(this, thumb) }
    }

    private fun stopTracking(thumb: Int) {
        animatePress(thumb, 0f)
        touchListeners.toList().forEach { it.onStopTracking(this, thumb) }
    }

    private fun buzz(limit: Boolean) {
        if (!isHapticFeedbackOn) return
        val feedback = when {
            Build.VERSION.SDK_INT >= 30 -> if (limit) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.CONFIRM
            limit -> HapticFeedbackConstants.LONG_PRESS
            else -> HapticFeedbackConstants.VIRTUAL_KEY
        }
        performHapticFeedback(feedback)
    }

    private fun readMarkers(a: TypedArray): List<SliderMarker> {
        val id = a.getResourceId(R.styleable.VrsCircularRangeSlider_vrs_markers, 0)
        if (id == 0) return emptyList()
        val labels = a.getTextArray(R.styleable.VrsCircularRangeSlider_vrs_markerLabels)
        return readFloats(id).mapIndexed { index, value ->
            SliderMarker(value, labels?.getOrNull(index)?.toString()?.takeIf { it.isNotEmpty() })
        }
    }

    private fun tick() {
        if (!isHapticFeedbackOn || !spec.isDiscrete) return
        val feedback = if (Build.VERSION.SDK_INT >= 34) {
            HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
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
                applyUserValues(spec.jump(values, thumb, jump))
                return true
            }
            val direction = when (keyCode) {
                KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_PLUS, KeyEvent.KEYCODE_EQUALS -> 1
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_MINUS -> -1
                else -> 0
            }
            if (direction != 0) {
                val thumb = keyboardFocusedThumb() ?: values.lastIndex
                setThumbFromUser(thumb, spec.stepFrom(values[thumb], direction))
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
    }

    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        invalidate()
    }

    private fun setThumbFromUser(index: Int, target: Float): Boolean = applyUserValues(spec.moveThumb(values, index, target))

    private fun applyUserValues(next: List<Float>): Boolean {
        if (next == values) return false
        commitValues(next, fromUser = true)
        animateVisualTo(next)
        return true
    }

    private fun describe(index: Int): String {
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
        if (next.size != values.size) {
            values = next
            visual = next
            invalidate()
            return
        }
        commitValues(next, fromUser)
        if (animate && isLaidOut) animateVisualTo(next) else {
            visual = next
            invalidate()
        }
    }

    private fun commitValues(next: List<Float>, fromUser: Boolean) {
        if (next == values) return
        values = next
        accessibilityHelper.onValuesChanged()
        for (listener in valueListeners.toList()) {
            if (values !== next) break
            listener.onValuesChanged(this, next, fromUser)
        }
        invalidate()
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
                visual = List(target.size) { from[it] + (target[it] - from[it]) * t }
                invalidate()
            }
            start()
        }
    }

    private fun animatePress(index: Int, to: Float) {
        if (index !in pressProgress.indices) return
        pressAnimators[index]?.cancel()
        if (animationDuration <= 0) {
            pressProgress[index] = to
            invalidate()
            return
        }
        pressAnimators[index] = ValueAnimator.ofFloat(pressProgress[index], to).apply {
            duration = animationDuration
            interpolator = easing
            addUpdateListener {
                pressProgress[index] = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun verifyDrawable(who: Drawable): Boolean =
        who === thumbIcon || who in thumbIcons || who === thumbImage || who in thumbImages || super.verifyDrawable(who)

    override fun onDetachedFromWindow() {
        stopAutoMove()
        valueAnimator?.cancel()
        pressAnimators.forEach { it?.cancel() }
        super.onDetachedFromWindow()
    }

    override fun onSaveInstanceState(): Parcelable = bundleOf(
        KEY_SUPER_STATE to super.onSaveInstanceState(),
        KEY_VALUES to values.toFloatArray(),
    )

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state !is android.os.Bundle) return super.onRestoreInstanceState(state)
        @Suppress("DEPRECATION")
        super.onRestoreInstanceState(state.getParcelable(KEY_SUPER_STATE))
        state.getFloatArray(KEY_VALUES)?.let { setValues(it.toList()) }
    }

    private fun <T> style(initial: T) = object : ReadWriteProperty<Any?, T> {
        private var current = initial
        override fun getValue(thisRef: Any?, property: KProperty<*>): T = current
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
            if (current == value) return
            current = value
            updateGeometry()
            invalidate()
        }
    }

    private fun dp(value: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    private fun sp(value: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)

    private fun resolvePrimary(): Int {
        val typed = TypedValue()
        return if (context.theme.resolveAttribute(android.R.attr.colorPrimary, typed, true) && typed.type >= TypedValue.TYPE_FIRST_COLOR_INT) {
            typed.data
        } else {
            DEFAULT_PRIMARY
        }
    }

    private fun TypedArray.colorOrNull(index: Int): Int? = if (hasValue(index)) getColor(index, 0) else null

    companion object {
        private const val DEFAULT_PRIMARY = 0xFF2747E8.toInt()
        private const val DEFAULT_TEXT = 0xFF141B2D.toInt()
        private const val DEFAULT_CAPTION = 0xFF66708A.toInt()
        private const val DEFAULT_MARKER = 0xFF334155.toInt()
        private const val DEFAULT_START_ANGLE = 135f
        private const val DEFAULT_SWEEP_ANGLE = 270f
        private const val DEFAULT_SIZE_DP = 240f
        internal const val HIGHLIGHT_SCALE = 1.35f
        private const val KEY_SUPER_STATE = "vrs_super_state"
        private const val KEY_VALUES = "vrs_values"

        fun create(context: Context, animation: SliderAnimation = SliderAnimation.Smooth): VRCircularRangeSlider =
            VRCircularRangeSlider(context).apply { sliderAnimation = animation }

        internal fun withAlpha(@ColorInt color: Int, alpha: Float): Int =
            (color and 0x00FFFFFF) or ((Color.alpha(color) * alpha).toInt() shl 24)
    }
}
