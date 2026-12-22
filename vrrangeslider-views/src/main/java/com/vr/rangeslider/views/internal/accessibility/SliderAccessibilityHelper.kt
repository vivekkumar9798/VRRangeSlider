package com.vr.rangeslider.views.internal.accessibility

import android.graphics.PointF
import android.graphics.Rect
import android.os.Bundle
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.RangeInfoCompat
import androidx.customview.widget.ExploreByTouchHelper
import com.vr.rangeslider.core.model.SliderMode
import com.vr.rangeslider.views.R
import android.view.View
import kotlin.math.hypot

internal class SliderAccessibilityHelper(
    private val host: View,
    private val slider: AccessibleSlider,
) : ExploreByTouchHelper(host) {

    private val bounds = Rect()
    private val point = PointF()

    fun keyboardFocusedThumb(): Int? =
        keyboardFocusedVirtualViewId.takeIf { it != INVALID_ID && it in slider.thumbIndices }

    fun onValuesChanged() {
        for (thumb in slider.thumbIndices) invalidateVirtualView(thumb)
    }

    override fun getVirtualViewAt(x: Float, y: Float): Int {
        val thumb = slider.thumbIndices.minByOrNull {
            if (slider.thumbCenter(it, point)) hypot(point.x - x, point.y - y) else Float.MAX_VALUE
        } ?: return INVALID_ID
        thumbBounds(thumb, bounds)
        return if (bounds.contains(x.toInt(), y.toInt())) thumb else INVALID_ID
    }

    override fun getVisibleVirtualViews(virtualViewIds: MutableList<Int>) {
        virtualViewIds += slider.thumbIndices
    }

    override fun onPopulateNodeForVirtualView(virtualViewId: Int, node: AccessibilityNodeInfoCompat) {
        val spec = slider.spec
        val value = slider.values.getOrElse(virtualViewId) { spec.valueFrom }
        node.className = "android.widget.SeekBar"
        node.contentDescription = slider.describe(virtualViewId)
        node.isEnabled = slider.isEnabled()
        node.isFocusable = slider.isEnabled()
        node.rangeInfo = RangeInfoCompat.obtain(RangeInfoCompat.RANGE_TYPE_FLOAT, spec.valueFrom, spec.valueTo, value)
        if (slider.isEnabled()) {
            if (spec.stepFrom(value, +1) != value) node.addAction(AccessibilityActionCompat.ACTION_SCROLL_FORWARD)
            if (spec.stepFrom(value, -1) != value) node.addAction(AccessibilityActionCompat.ACTION_SCROLL_BACKWARD)
            node.addAction(AccessibilityActionCompat.ACTION_SET_PROGRESS)
            if (spec.rangeDraggable && spec.mode == SliderMode.Range) {
                val context = host.context
                node.addAction(AccessibilityActionCompat(R.id.vrs_action_move_range_forward, context.getString(R.string.vrs_move_range_forward)))
                node.addAction(AccessibilityActionCompat(R.id.vrs_action_move_range_backward, context.getString(R.string.vrs_move_range_backward)))
            }
        }
        thumbBounds(virtualViewId, bounds)
        @Suppress("DEPRECATION")
        node.setBoundsInParent(bounds)
    }

    override fun onPerformActionForVirtualView(virtualViewId: Int, action: Int, arguments: Bundle?): Boolean {
        if (!slider.isEnabled() || virtualViewId !in slider.thumbIndices) return false
        val changed = when (action) {
            AccessibilityNodeInfoCompat.ACTION_SCROLL_FORWARD -> slider.stepThumb(virtualViewId, +1)
            AccessibilityNodeInfoCompat.ACTION_SCROLL_BACKWARD -> slider.stepThumb(virtualViewId, -1)
            R.id.vrs_action_move_range_forward -> slider.stepRange(virtualViewId, +1)
            R.id.vrs_action_move_range_backward -> slider.stepRange(virtualViewId, -1)
            android.R.id.accessibilityActionSetProgress -> {
                val target = arguments?.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE) ?: return false
                slider.setThumbFromUser(virtualViewId, target)
            }
            else -> return false
        }
        if (changed) onValuesChanged()
        return changed
    }

    private fun thumbBounds(thumb: Int, out: Rect) {
        if (!slider.thumbCenter(thumb, point)) return out.setEmpty()
        val half = slider.thumbTouchSize / 2f
        out.set((point.x - half).toInt(), (point.y - half).toInt(), (point.x + half).toInt(), (point.y + half).toInt())
    }
}
