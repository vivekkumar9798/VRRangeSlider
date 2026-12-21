package com.vrrangeslider.ui.common

import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.widget.ImageView
import android.widget.TextSwitcher
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.vr.rangeslider.views.VRRangeSlider
import com.vrrangeslider.databinding.ViewNavRowBinding
import com.vrrangeslider.databinding.ViewSectionHeaderBinding

fun ViewSectionHeaderBinding.bind(
    accent: Accent,
    @DrawableRes icon: Int,
    @StringRes title: Int,
    @StringRes tag: Int,
    @StringRes description: Int,
) {
    this.icon.paintTile(accent, icon)
    this.title.setText(title)
    this.tag.setText(tag)
    this.tag.tint(accent)
    this.description.setText(description)
    val color = ContextCompat.getColor(root.context, accent.start)
    for (index in 0 until readout.childCount) (readout.getChildAt(index) as? TextView)?.setTextColor(color)
}

fun ViewSectionHeaderBinding.showReadout(text: CharSequence, animate: Boolean) {
    readout.show(text, animate)
}

fun TextSwitcher.show(text: CharSequence, animate: Boolean) {
    val current = (currentView as? TextView)?.text
    if (current == text) return
    if (animate) setText(text) else setCurrentText(text)
}

fun ViewNavRowBinding.bind(accent: Accent, @DrawableRes icon: Int, @StringRes title: Int, @StringRes detail: Int, onClick: () -> Unit) {
    this.icon.paintTile(accent, icon)
    this.title.setText(title)
    this.detail.setText(detail)
    root.setOnClickListener { onClick() }
}

fun ImageView.paintTile(accent: Accent, @DrawableRes icon: Int) {
    setImageResource(icon)
    background = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(ContextCompat.getColor(context, accent.start), ContextCompat.getColor(context, accent.end)),
    ).apply { cornerRadius = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 14f, resources.displayMetrics) }
}

fun TextView.tint(accent: Accent) {
    val color = ContextCompat.getColor(context, accent.start)
    setTextColor(color)
    backgroundTintList = ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 36))
}

fun VRRangeSlider.applyAccent(accent: Accent) {
    val color = ContextCompat.getColor(context, accent.start)
    activeTrackColor = color
    thumbStrokeColor = color
    trackColor = ColorUtils.setAlphaComponent(color, 40)
    haloColor = ColorUtils.setAlphaComponent(color, 46)
    activeTickLabelColor = color
    tickColor = ColorUtils.setAlphaComponent(color, 120)
}
