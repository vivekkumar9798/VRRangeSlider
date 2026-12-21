package com.vrrangeslider.ui.binding

import android.os.Bundle
import android.graphics.Color
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.vrrangeslider.R
import com.vrrangeslider.databinding.ActivityDataBindingDemoBinding
import com.vrrangeslider.ui.common.Accent
import com.vrrangeslider.ui.common.paintTile
import com.vrrangeslider.ui.common.tint
import com.vrrangeslider.util.applyHero

class DataBindingDemoActivity : AppCompatActivity() {

    private val viewModel: PriceFilterViewModel by viewModels()
    private lateinit var binding: ActivityDataBindingDemoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        binding = DataBindingUtil.setContentView(this, R.layout.activity_data_binding_demo)
        binding.lifecycleOwner = this
        binding.vm = viewModel
        binding.root.applyHero(binding.appBar.root, R.string.screen_binding_title, R.string.screen_binding_subtitle, ::finish)
        binding.icon.paintTile(Accent.Cobalt, R.drawable.ic_payments)
        binding.tag.tint(Accent.Cobalt)
    }
}
