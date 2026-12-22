package com.vr.rangeslider.views

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.os.Bundle
import android.os.Parcelable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.ColorInt
import androidx.annotation.Px
import androidx.core.content.res.use
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.RangeInfoCompat
import androidx.customview.widget.ExploreByTouchHelper
import com.vr.rangeslider.core.engine.DragSession
import com.vr.rangeslider.core.engine.ThumbPick
import com.vr.rangeslider.core.format.ValueFormatter
import com.vr.rangeslider.core.layout.TrimTarget
import com.vr.rangeslider.core.layout.TrimmerLayout
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.core.model.SliderSpec
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/**
 * A video or audio trimmer: a strip of [frames] (or a [waveform]) with two handles that pick the part to keep.
 *
 * Drag a handle to trim, drag inside the selection to move the whole clip, and drag the playhead to seek.
 * A tap inside the selection seeks there. Set [playhead] to show the playhead; it stays inside the selection.
 */
class VRTrimmerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    fun interface OnTrimChangeListener {
        fun onTrimChanged(view: VRTrimmerView, start: Float, end: Float, fromUser: Boolean)
    }

    fun interface OnPlayheadChangeListener {
        fun onPlayheadChanged(view: VRTrimmerView, position: Float, fromUser: Boolean)
    }

    interface OnTrimTouchListener {
        fun onStartTrimTouch(view: VRTrimmerView, target: TrimTarget) = Unit
        fun onStopTrimTouch(view: VRTrimmerView, target: TrimTarget) = Unit
    }

    private var spec = SliderSpec(0f, 1f, mode = SliderMode.Range, rangeDraggable = true)
        set(value) {
            field = value
            applyValues(value.normalize(values), fromUser = false)
            invalidate()
        }

    var values: List<Float> = spec.defaultValues()
        private set

    val startValue: Float get() = values[0]

    val endValue: Float get() = values[1]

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

    /** Shortest clip allowed. 0 means no limit. */
    var minDuration: Float
        get() = spec.minSeparation
        set(value) {
            spec = spec.copy(minSeparation = value)
        }

    /** Longest clip allowed. 0 means no limit. */
    var maxDuration: Float
        get() = spec.maxSeparation
        set(value) {
            spec = spec.copy(maxSeparation = value)
        }

    /** Playhead position, kept inside the selection. Null hides it. */
    var playhead: Float? = null
        set(value) {
            val next = value?.coerceIn(values[0], values[1])
            if (field == next) return
            field = next
            accessibility.invalidateRoot()
            invalidate()
        }

    /** When false the playhead is shown but cannot be dragged. */
    var isPlayheadDraggable: Boolean = true

    var frames: List<Bitmap> by redraw(emptyList())

    /** One amplitude per sample, drawn as bars when there are no [frames]. */
    var waveform: List<Float> by redraw(emptyList())

    @get:ColorInt var handleColor: Int by redraw(0xFFFFC233.toInt())

    @get:ColorInt var gripColor: Int by redraw(0xB31B1D29.toInt())

    @get:ColorInt var stripColor: Int by redraw(0xFF1F2230.toInt())

    @get:ColorInt var dimColor: Int by redraw(0x99000000.toInt())

    @get:ColorInt var waveformColor: Int by redraw(0x59FFFFFF)

    @get:ColorInt var waveformActiveColor: Int by redraw(0xFFFFFFFF.toInt())

    @get:ColorInt var playheadColor: Int by redraw(0xFFFFFFFF.toInt())

    @get:Px var stripHeight: Float by redraw(dp(56f), layout = true)

    @get:Px var handleWidth: Float by redraw(dp(16f))

    @get:Px var cornerRadius: Float by redraw(dp(10f))

    @get:Px var borderWidth: Float by redraw(dp(3f))

    @get:Px var playheadWidth: Float by redraw(dp(3f))

    @get:Px var playheadOverhang: Float by redraw(dp(6f), layout = true)

    @get:Px var touchSlop: Float = dp(16f)

    /** Formats values for TalkBack. */
    var valueFormatter: ValueFormatter = ValueFormatter.Default

    private val trimListeners = mutableListOf<OnTrimChangeListener>()
    private val playheadListeners = mutableListOf<OnPlayheadChangeListener>()
    private val touchListeners = mutableListOf<OnTrimTouchListener>()

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val rect = RectF()
    private val src = Rect()
    private val path = Path()
    private val radii = FloatArray(8)
    private val systemSlop = ViewConfiguration.get(context).scaledTouchSlop

    private var target: TrimTarget? = null
    private var session: DragSession? = null
    private var dragOffset = 0f
    private var downX = 0f
    private var downY = 0f
    private var downOnHandle = false
    private var isDragging = false

    private val accessibility = TrimmerAccessibility()

    init {
        isFocusable = true
        ViewCompat.setAccessibilityDelegate(this, accessibility)
        context.obtainStyledAttributes(attrs, R.styleable.VrsTrimmerView, defStyleAttr, 0).use { a ->
            val from = a.getFloat(R.styleable.VrsTrimmerView_vrs_trimFrom, 0f)
            val to = a.getFloat(R.styleable.VrsTrimmerView_vrs_trimTo, 1f)
            spec = SliderSpec(
                valueFrom = from,
                valueTo = to,
                stepSize = a.getFloat(R.styleable.VrsTrimmerView_vrs_trimStepSize, 0f),
                mode = SliderMode.Range,
                minSeparation = a.getFloat(R.styleable.VrsTrimmerView_vrs_trimMinDuration, 0f),
                maxSeparation = a.getFloat(R.styleable.VrsTrimmerView_vrs_trimMaxDuration, 0f),
                rangeDraggable = true,
            )
            setRange(a.getFloat(R.styleable.VrsTrimmerView_vrs_trimStart, from), a.getFloat(R.styleable.VrsTrimmerView_vrs_trimEnd, to))
            if (a.hasValue(R.styleable.VrsTrimmerView_vrs_trimPlayhead)) playhead = a.getFloat(R.styleable.VrsTrimmerView_vrs_trimPlayhead, from)
            val waveId = a.getResourceId(R.styleable.VrsTrimmerView_vrs_trimWaveform, 0)
            if (waveId != 0) {
                waveform = resources.obtainTypedArray(waveId).use { array -> (0 until array.length()).map { array.getFloat(it, 0f) } }
            }
            handleColor = a.getColor(R.styleable.VrsTrimmerView_vrs_trimHandleColor, handleColor)
            gripColor = a.getColor(R.styleable.VrsTrimmerView_vrs_trimGripColor, gripColor)
            stripColor = a.getColor(R.styleable.VrsTrimmerView_vrs_trimStripColor, stripColor)
            dimColor = a.getColor(R.styleable.VrsTrimmerView_vrs_trimDimColor, dimColor)
            waveformColor = a.getColor(R.styleable.VrsTrimmerView_vrs_trimWaveformColor, waveformColor)
            waveformActiveColor = a.getColor(R.styleable.VrsTrimmerView_vrs_trimWaveformActiveColor, waveformActiveColor)
            playheadColor = a.getColor(R.styleable.VrsTrimmerView_vrs_trimPlayheadColor, playheadColor)
            stripHeight = a.getDimension(R.styleable.VrsTrimmerView_vrs_trimStripHeight, stripHeight)
            handleWidth = a.getDimension(R.styleable.VrsTrimmerView_vrs_trimHandleWidth, handleWidth)
            cornerRadius = a.getDimension(R.styleable.VrsTrimmerView_vrs_trimCornerRadius, cornerRadius)
            borderWidth = a.getDimension(R.styleable.VrsTrimmerView_vrs_trimBorderWidth, borderWidth)
            isEnabled = a.getBoolean(R.styleable.VrsTrimmerView_android_enabled, true)
        }
    }

    fun setValueRange(from: Float, to: Float) {
        spec = spec.copy(valueFrom = from, valueTo = to)
    }

    fun setRange(start: Float, end: Float) {
        applyValues(spec.normalize(listOf(start, end)), fromUser = false)
    }

    fun addOnTrimChangeListener(listener: OnTrimChangeListener) {
        trimListeners += listener
    }

    fun removeOnTrimChangeListener(listener: OnTrimChangeListener) {
        trimListeners -= listener
    }

    fun addOnPlayheadChangeListener(listener: OnPlayheadChangeListener) {
        playheadListeners += listener
    }

    fun removeOnPlayheadChangeListener(listener: OnPlayheadChangeListener) {
        playheadListeners -= listener
    }

    fun addOnTrimTouchListener(listener: OnTrimTouchListener) {
        touchListeners += listener
    }

    fun removeOnTrimTouchListener(listener: OnTrimTouchListener) {
        touchListeners -= listener
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredHeight = (stripHeight + playheadOverhang * 2f).roundToInt() + paddingTop + paddingBottom
        val desiredWidth = dp(320f).roundToInt() + paddingLeft + paddingRight
        setMeasuredDimension(resolveSize(desiredWidth, widthMeasureSpec), resolveSize(desiredHeight, heightMeasureSpec))
    }

    private fun layoutInfo(): TrimmerLayout {
        val top = paddingTop + (height - paddingTop - paddingBottom - stripHeight) / 2f
        return TrimmerLayout(paddingLeft.toFloat(), (width - paddingRight).toFloat(), top, top + stripHeight, handleWidth)
    }

    private fun xOf(layout: TrimmerLayout, value: Float): Float = layout.xAt(spec.fractionOf(value))

    override fun onDraw(canvas: Canvas) {
        val layout = layoutInfo()
        if (layout.trackWidth <= 0f) return
        val save = if (isEnabled) canvas.save() else canvas.saveLayerAlpha(null, (255 * DISABLED_ALPHA).roundToInt())
        val top = layout.top
        val bottom = layout.bottom
        val startX = xOf(layout, values[0])
        val endX = xOf(layout, values[1])

        canvas.save()
        path.reset()
        rect.set(layout.trackStart, top, layout.trackEnd, bottom)
        path.addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW)
        canvas.clipPath(path)
        fill.color = stripColor
        canvas.drawRect(rect, fill)
        if (frames.isNotEmpty()) drawFrames(canvas, layout) else if (waveform.isNotEmpty()) drawWaveform(canvas, layout, startX, endX)
        fill.color = dimColor
        canvas.drawRect(layout.trackStart, top, startX, bottom, fill)
        canvas.drawRect(endX, top, layout.trackEnd, bottom, fill)
        canvas.restore()

        fill.color = handleColor
        canvas.drawRect(startX, top, endX, top + borderWidth, fill)
        canvas.drawRect(startX, bottom - borderWidth, endX, bottom, fill)
        drawHandle(canvas, startX - handleWidth, top, startX, bottom, leftSide = true)
        drawHandle(canvas, endX, top, endX + handleWidth, bottom, leftSide = false)
        val grip = stripHeight * 0.32f
        line.color = gripColor
        line.strokeWidth = max(dp(2f), handleWidth * 0.16f)
        for (cx in floatArrayOf(startX - handleWidth / 2f, endX + handleWidth / 2f)) {
            canvas.drawLine(cx, layout.centerY - grip / 2f, cx, layout.centerY + grip / 2f, line)
        }

        playhead?.let { head ->
            val x = xOf(layout, head)
            line.color = 0x40000000
            line.strokeWidth = playheadWidth * 2.2f
            canvas.drawLine(x, top - playheadOverhang + playheadWidth, x, bottom + playheadOverhang - playheadWidth, line)
            line.color = playheadColor
            line.strokeWidth = playheadWidth
            canvas.drawLine(x, top - playheadOverhang + playheadWidth / 2f, x, bottom + playheadOverhang - playheadWidth / 2f, line)
        }
        canvas.restoreToCount(save)
    }

    private fun drawHandle(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float, leftSide: Boolean) {
        val r = cornerRadius
        val outer = floatArrayOf(r, r, 0f, 0f, 0f, 0f, r, r)
        val corners = if (leftSide) outer else floatArrayOf(0f, 0f, r, r, r, r, 0f, 0f)
        corners.copyInto(radii)
        path.reset()
        rect.set(left, top, right, bottom)
        path.addRoundRect(rect, radii, Path.Direction.CW)
        fill.color = handleColor
        canvas.drawPath(path, fill)
    }

    private fun drawFrames(canvas: Canvas, layout: TrimmerLayout) {
        val slot = layout.trackWidth / frames.size
        for ((index, bitmap) in frames.withIndex()) {
            if (bitmap.isRecycled) continue
            val left = layout.trackStart + slot * index
            rect.set(left, layout.top, left + slot + 0.5f, layout.bottom)
            val scale = max(rect.width() / bitmap.width, rect.height() / bitmap.height)
            val w = min(bitmap.width, (rect.width() / scale).roundToInt().coerceAtLeast(1))
            val h = min(bitmap.height, (rect.height() / scale).roundToInt().coerceAtLeast(1))
            src.set((bitmap.width - w) / 2, (bitmap.height - h) / 2, (bitmap.width + w) / 2, (bitmap.height + h) / 2)
            canvas.drawBitmap(bitmap, src, rect, bitmapPaint)
        }
    }

    private fun drawWaveform(canvas: Canvas, layout: TrimmerLayout, startX: Float, endX: Float) {
        val barWidth = dp(3f)
        val spacing = dp(2f)
        val pitch = barWidth + spacing
        val inset = layout.handleWidth * 0.5f
        val usable = layout.trackWidth - inset * 2f
        val bars = floor((usable + spacing) / pitch).toInt()
        val peak = waveform.max()
        if (bars <= 0 || peak <= 0f) return
        val maxHeight = layout.height * 0.72f
        for (bar in 0 until bars) {
            val sample = waveform[((bar + 0.5f) / bars * waveform.size).toInt().coerceIn(0, waveform.lastIndex)].coerceAtLeast(0f)
            val h = max(barWidth, maxHeight * sample / peak)
            val cx = layout.trackStart + inset + bar * pitch + barWidth / 2f
            fill.color = if (cx in startX..endX) waveformActiveColor else waveformColor
            rect.set(cx - barWidth / 2f, layout.centerY - h / 2f, cx + barWidth / 2f, layout.centerY + h / 2f)
            canvas.drawRoundRect(rect, barWidth / 2f, barWidth / 2f, fill)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        val layout = layoutInfo()
        if (layout.trackWidth <= 0f) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val startX = xOf(layout, values[0])
                val endX = xOf(layout, values[1])
                val head = playhead
                val playX = if (head != null && isPlayheadDraggable) xOf(layout, head) else null
                val x = event.x
                val picked = layout.pick(x, startX, endX, playX, touchSlop)
                val onHandle = layout.isOnHandle(picked, x, startX, endX, touchSlop)
                dragOffset = when {
                    picked == TrimTarget.Start && onHandle -> startX - x
                    picked == TrimTarget.End && onHandle -> endX - x
                    picked == TrimTarget.Playhead -> playX!! - x
                    else -> 0f
                }
                target = picked
                downX = x
                downY = event.y
                downOnHandle = onHandle
                val downValue = valueAt(layout, x)
                session = when (picked) {
                    TrimTarget.Start -> DragSession(spec, values, ThumbPick(0, true, 0..0), downValue)
                    TrimTarget.End -> DragSession(spec, values, ThumbPick(1, true, 1..1), downValue)
                    TrimTarget.Clip -> DragSession(spec, values, ThumbPick(0, false, 0..0, rangeIndex = 0), downValue)
                    TrimTarget.Playhead -> null
                }
                // Wait for a sideways move before taking the gesture, so a vertical scroll that starts on the
                // trimmer still scrolls its parent.
                isDragging = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val picked = target ?: return false
                if (!isDragging) {
                    val dx = abs(event.x - downX)
                    val dy = abs(event.y - downY)
                    if (dx < systemSlop || dy > dx) return true
                    isDragging = true
                    parent?.requestDisallowInterceptTouchEvent(true)
                    touchListeners.toList().forEach { it.onStartTrimTouch(this, picked) }
                }
                dragTo(layout, event.x)
                return true
            }
            MotionEvent.ACTION_UP -> {
                val picked = target ?: return false
                if (!isDragging) {
                    when (picked) {
                        TrimTarget.Clip -> if (playhead != null && isPlayheadDraggable) seek(spec.valueAt(layout.fractionAt(event.x)))
                        TrimTarget.Start, TrimTarget.End -> if (!downOnHandle) dragTo(layout, event.x)
                        TrimTarget.Playhead -> Unit
                    }
                    performClick()
                }
                finishTouch(picked)
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                target?.let(::finishTouch)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean = super.performClick()

    private fun finishTouch(picked: TrimTarget) {
        if (isDragging) touchListeners.toList().forEach { it.onStopTrimTouch(this, picked) }
        target = null
        session = null
        isDragging = false
    }

    private fun valueAt(layout: TrimmerLayout, x: Float): Float = spec.valueAt(layout.fractionAt(x + dragOffset))

    private fun dragTo(layout: TrimmerLayout, x: Float) {
        val s = session
        if (s == null) {
            seek(valueAt(layout, x))
            return
        }
        if (s.dragTo(valueAt(layout, x))) applyValues(s.values, fromUser = true)
    }

    private fun seek(position: Float) {
        val next = position.coerceIn(values[0], values[1])
        if (next == playhead) return
        playhead = next
        playheadListeners.toList().forEach { it.onPlayheadChanged(this, next, true) }
    }

    private fun applyValues(next: List<Float>, fromUser: Boolean) {
        if (next == values) return
        values = next
        playhead?.let { head ->
            val clamped = head.coerceIn(next[0], next[1])
            if (clamped != head) {
                playhead = clamped
                playheadListeners.toList().forEach { it.onPlayheadChanged(this, clamped, fromUser) }
            }
        }
        trimListeners.toList().forEach { it.onTrimChanged(this, next[0], next[1], fromUser) }
        accessibility.invalidateRoot()
        invalidate()
    }

    private fun moveFromUser(index: Int, target: Float): Boolean {
        if (index == PLAYHEAD) {
            if (playhead == null || !isPlayheadDraggable) return false
            val before = playhead
            seek(target)
            return playhead != before
        }
        val next = spec.moveThumb(values, index, target)
        if (next == values) return false
        applyValues(next, fromUser = true)
        return true
    }

    private fun valueOf(index: Int): Float = if (index == PLAYHEAD) playhead ?: values[0] else values[index]

    override fun dispatchHoverEvent(event: MotionEvent): Boolean =
        accessibility.dispatchHoverEvent(event) || super.dispatchHoverEvent(event)

    override fun dispatchKeyEvent(event: KeyEvent): Boolean =
        accessibility.dispatchKeyEvent(event) || super.dispatchKeyEvent(event)

    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        accessibility.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
    }

    override fun onSaveInstanceState(): Parcelable = bundleOf(
        KEY_SUPER to super.onSaveInstanceState(),
        KEY_VALUES to values.toFloatArray(),
        KEY_PLAYHEAD to (playhead ?: Float.NaN),
    )

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state !is Bundle) {
            super.onRestoreInstanceState(state)
            return
        }
        @Suppress("DEPRECATION")
        super.onRestoreInstanceState(state.getParcelable(KEY_SUPER))
        state.getFloatArray(KEY_VALUES)?.let { values = spec.normalize(it.toList()) }
        state.getFloat(KEY_PLAYHEAD, Float.NaN).takeUnless { it.isNaN() }?.let { playhead = it }
        invalidate()
    }

    private inner class TrimmerAccessibility : ExploreByTouchHelper(this@VRTrimmerView) {

        private val bounds = Rect()

        private fun ids(): List<Int> = if (playhead != null) listOf(0, 1, PLAYHEAD) else listOf(0, 1)

        override fun getVirtualViewAt(x: Float, y: Float): Int {
            val layout = layoutInfo()
            return ids().minByOrNull { abs(centerOf(layout, it) - x) } ?: INVALID_ID
        }

        override fun getVisibleVirtualViews(virtualViewIds: MutableList<Int>) {
            virtualViewIds.addAll(ids())
        }

        private fun centerOf(layout: TrimmerLayout, id: Int): Float = when (id) {
            0 -> xOf(layout, values[0]) - handleWidth / 2f
            1 -> xOf(layout, values[1]) + handleWidth / 2f
            else -> xOf(layout, playhead ?: values[0])
        }

        override fun onPopulateNodeForVirtualView(virtualViewId: Int, node: AccessibilityNodeInfoCompat) {
            val layout = layoutInfo()
            val label = when (virtualViewId) {
                0 -> R.string.vrs_trim_start_description
                1 -> R.string.vrs_trim_end_description
                else -> R.string.vrs_playhead_description
            }
            val value = valueOf(virtualViewId)
            val prefix = contentDescription?.let { "$it, " } ?: ""
            node.contentDescription = "$prefix${context.getString(label)}, ${valueFormatter.format(value)}"
            node.className = "android.widget.SeekBar"
            val range = if (virtualViewId == PLAYHEAD) values[0]..values[1] else spec.valueFrom..spec.valueTo
            node.rangeInfo = RangeInfoCompat.obtain(RangeInfoCompat.RANGE_TYPE_FLOAT, range.start, range.endInclusive, value)
            if (isEnabled && (virtualViewId != PLAYHEAD || isPlayheadDraggable)) {
                node.addAction(AccessibilityActionCompat.ACTION_SCROLL_FORWARD)
                node.addAction(AccessibilityActionCompat.ACTION_SCROLL_BACKWARD)
                node.addAction(AccessibilityActionCompat.ACTION_SET_PROGRESS)
            }
            node.isEnabled = isEnabled
            val half = TOUCH_HALF * resources.displayMetrics.density
            val cx = centerOf(layout, virtualViewId)
            bounds.set((cx - half).roundToInt(), (layout.centerY - half).roundToInt(), (cx + half).roundToInt(), (layout.centerY + half).roundToInt())
            @Suppress("DEPRECATION")
            node.setBoundsInParent(bounds)
        }

        override fun onPerformActionForVirtualView(virtualViewId: Int, action: Int, arguments: Bundle?): Boolean {
            if (!isEnabled) return false
            val current = valueOf(virtualViewId)
            val target = when (action) {
                AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> spec.stepFrom(current, +1)
                AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> spec.stepFrom(current, -1)
                android.R.id.accessibilityActionSetProgress -> arguments
                    ?.takeIf { it.containsKey(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_PROGRESS_VALUE) }
                    ?.getFloat(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_PROGRESS_VALUE)
                else -> null
            } ?: return false
            val changed = moveFromUser(virtualViewId, target)
            if (changed) {
                invalidateVirtualView(virtualViewId)
                sendEventForVirtualView(virtualViewId, android.view.accessibility.AccessibilityEvent.TYPE_VIEW_SELECTED)
            }
            return changed
        }
    }

    private fun <T> redraw(initial: T, layout: Boolean = false) = object : ReadWriteProperty<Any?, T> {
        private var current = initial
        override fun getValue(thisRef: Any?, property: KProperty<*>): T = current
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
            if (current == value) return
            current = value
            if (layout) requestLayout()
            invalidate()
        }
    }

    private fun dp(value: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    private companion object {
        const val PLAYHEAD = 2
        const val TOUCH_HALF = 24f
        const val DISABLED_ALPHA = 0.38f
        const val KEY_SUPER = "super"
        const val KEY_VALUES = "values"
        const val KEY_PLAYHEAD = "playhead"
    }
}
