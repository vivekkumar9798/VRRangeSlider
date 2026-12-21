package com.vrrangeslider.util

import android.view.View
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import com.google.android.material.appbar.MaterialToolbar
import com.vrrangeslider.R

fun View.applySystemBarPadding() {
    val start = paddingLeft
    val top = paddingTop
    val end = paddingRight
    val bottom = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        view.updatePadding(start + bars.left, top + bars.top, end + bars.right, bottom + bars.bottom)
        insets
    }
}

fun View.applyHero(hero: View, @StringRes title: Int, @StringRes subtitle: Int, onBack: () -> Unit) {
    applyEdgeToEdgeHeader(hero.findViewById(R.id.heroContent))
    hero.findViewById<TextView>(R.id.heroTitle).setText(title)
    hero.findViewById<TextView>(R.id.heroSubtitle).setText(subtitle)
    hero.findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { onBack() }
}

fun View.applyEdgeToEdgeHeader(header: View) {
    val headerTop = header.paddingTop
    val bottom = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        header.updatePadding(top = headerTop + bars.top)
        view.updatePadding(left = bars.left, right = bars.right, bottom = bottom + bars.bottom)
        insets
    }
}

fun View.applyStatusBarHeight() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        view.updateLayoutParams { height = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top }
        insets
    }
}
