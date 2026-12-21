package com.vrrangeslider.ui.home

import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.doOnLayout
import com.vr.rangeslider.core.animation.SliderAnimation
import com.vr.rangeslider.views.listener.doOnRangeChanged
import com.vrrangeslider.R
import com.vrrangeslider.databinding.ActivityMainBinding
import com.vrrangeslider.ui.binding.DataBindingDemoActivity
import com.vrrangeslider.ui.common.SliderReadouts
import com.vrrangeslider.ui.common.bind
import com.vrrangeslider.ui.common.Accent
import com.vrrangeslider.ui.compose.ComposeDemoActivity
import com.vrrangeslider.ui.xml.XmlDemoActivity
import com.vrrangeslider.util.applyEdgeToEdgeHeader
import com.vrrangeslider.util.applyStatusBarHeight

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.scroll.applyEdgeToEdgeHeader(binding.heroContent)
        binding.statusScrim.applyStatusBarHeight()
        binding.scroll.setOnScrollChangeListener { _, _, scrollY, _, _ ->
            binding.statusScrim.alpha = (scrollY / binding.heroContent.paddingTop.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        }
        binding.statusScrim.alpha = 0f
        setupHero(playIntro = savedInstanceState == null)
        setupNavigation()
    }

    private fun setupHero(playIntro: Boolean) = with(binding) {
        dialHero.centerLabelProvider = { values ->
            SliderReadouts.time.format(values[0]) + "\n" + SliderReadouts.time.format(values[1])
        }
        fun render(start: Float, end: Float) {
            dialHero.centerCaption = getString(R.string.home_hours_suffix, SliderReadouts.duration(start, end))
        }
        render(dialHero.startValue, dialHero.endValue)
        dialHero.doOnRangeChanged { start, end, _ -> render(start, end) }
        if (playIntro) {
            dialHero.doOnLayout {
                dialHero.sliderAnimation = SliderAnimation.Elastic
                dialHero.animationDuration = INTRO_DURATION
                dialHero.setValues(listOf(WORKDAY_START, WORKDAY_END), animate = true)
                dialHero.postDelayed({ dialHero.sliderAnimation = SliderAnimation.Smooth }, INTRO_DURATION)
            }
        }
    }

    private fun setupNavigation() = with(binding) {
        rowXml.bind(Accent.Cobalt, R.drawable.ic_widgets, R.string.open_xml, R.string.open_xml_detail) {
            startActivity(Intent(this@MainActivity, XmlDemoActivity::class.java))
        }
        rowBinding.bind(Accent.Violet, R.drawable.ic_tune, R.string.open_data_binding, R.string.open_data_binding_detail) {
            startActivity(Intent(this@MainActivity, DataBindingDemoActivity::class.java))
        }
        rowCompose.bind(Accent.Coral, R.drawable.ic_bolt, R.string.open_compose, R.string.open_compose_detail) {
            startActivity(Intent(this@MainActivity, ComposeDemoActivity::class.java))
        }
    }

    private companion object {
        const val WORKDAY_START = 540f
        const val WORKDAY_END = 1080f
        const val INTRO_DURATION = 1100L
    }
}
