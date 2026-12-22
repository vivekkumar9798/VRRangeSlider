package com.vrrangeslider.ui.xml

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.google.android.material.chip.Chip
import com.vr.rangeslider.core.animation.SliderAnimation
import com.vr.rangeslider.core.color.SliderGradient
import com.vr.rangeslider.core.format.RangeLabelFormatter
import com.vr.rangeslider.core.image.ThumbImageCropper
import com.vr.rangeslider.core.model.RangeColorProvider
import com.vr.rangeslider.views.VRCircularRangeSlider
import com.vr.rangeslider.views.VRRangeSlider
import com.vr.rangeslider.views.listener.doOnValuesChanged
import com.vrrangeslider.R
import com.vrrangeslider.databinding.ActivityXmlDemoBinding
import com.vrrangeslider.databinding.ViewSectionHeaderBinding
import com.vrrangeslider.ui.common.Accent
import com.vrrangeslider.ui.common.DemoFrames
import com.vrrangeslider.ui.common.SliderReadouts
import com.vrrangeslider.ui.common.applyAccent
import com.vrrangeslider.ui.common.bind
import com.vrrangeslider.ui.common.showReadout
import com.vrrangeslider.util.ThumbPhotoLoader
import com.vrrangeslider.util.applyHero
import com.vr.rangeslider.views.input.bindRangeInputs
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class XmlDemoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityXmlDemoBinding

    private val pickedPhotos = arrayOfNulls<Uri>(2)

    private val originalPhotos = arrayOfNulls<Bitmap>(2)

    private val loadJobs = arrayOfNulls<Job>(2)

    private val cropJobs = arrayOfNulls<Job>(2)

    private var pickingThumb = 0

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) applyPhoto(pickingThumb, uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        binding = ActivityXmlDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applyHero(binding.appBar.root, R.string.screen_xml_title, R.string.screen_xml_subtitle, ::finish)
        setupSections()
        setupCodeOnlyStyling()
        setupPresets()
        savedInstanceState?.let { state ->
            pickingThumb = state.getInt(KEY_PICKING)
            state.getStringArray(KEY_PHOTOS)?.forEachIndexed { index, value -> value?.let { applyPhoto(index, it.toUri()) } }
        }
    }

    private fun setupSections() = with(binding) {
        section(Accent.Cobalt, true, headerRadius, sliderRadius, R.drawable.ic_near_me, R.string.title_radius, R.string.type_single, R.string.desc_radius) {
            SliderReadouts.radius(it[0])
        }
        section(Accent.Coral, false, headerBudget, sliderBudget, R.drawable.ic_payments, R.string.title_budget, R.string.type_range, R.string.desc_budget) {
            SliderReadouts.budget(it[0], it[1])
        }
        section(Accent.Teal, false, headerSplit, sliderSplit, R.drawable.ic_calendar_month, R.string.title_split, R.string.type_multi, R.string.desc_split) {
            SliderReadouts.split(it)
        }
        section(Accent.Coral, false, headerAdjust, sliderAdjust, R.drawable.ic_percent, R.string.title_adjust, R.string.type_centered, R.string.desc_adjust) {
            SliderReadouts.adjustment(it[0])
        }
        section(Accent.Sky, true, headerCrew, sliderCrew, R.drawable.ic_group, R.string.title_crew, R.string.type_stepped, R.string.desc_crew) {
            SliderReadouts.crew(it[0], it[1])
        }
        section(Accent.Marigold, true, headerRating, sliderRating, R.drawable.ic_star, R.string.title_rating, R.string.type_discrete, R.string.desc_rating) {
            SliderReadouts.rating(it[0], it[1])
        }
        section(Accent.Cobalt, false, headerHours, sliderHours, R.drawable.ic_schedule, R.string.title_hours, R.string.type_time, R.string.desc_hours) {
            SliderReadouts.hours(it[0], it[1])
        }
        section(Accent.Teal, false, headerDistance, sliderDistance, R.drawable.ic_flag, R.string.title_distance, R.string.type_icons, R.string.desc_distance) {
            SliderReadouts.distance(it[0], it[1])
        }
        section(Accent.Pink, false, headerUrgency, sliderUrgency, R.drawable.ic_bolt, R.string.title_urgency, R.string.type_colors, R.string.desc_urgency) {
            SliderReadouts.urgency(it[0], it[1])
        }
        section(Accent.Violet, false, headerPackage, sliderPackage, R.drawable.ic_sell, R.string.title_package, R.string.type_presets, R.string.desc_package) {
            SliderReadouts.budget(it[0], it[1])
        }
        section(Accent.Pink, true, headerExperience, sliderExperience, R.drawable.ic_school, R.string.title_experience, R.string.type_square, R.string.desc_experience) {
            SliderReadouts.experience(it[0], it[1])
        }
        setupImages()
        setupDials()
        setupPhoto()
        setupDual()
        section(Accent.Violet, true, headerPriceFilter, sliderPriceFilter, R.drawable.ic_sell, R.string.title_price_filter, R.string.type_histogram, R.string.desc_price_filter) {
            SliderReadouts.budget(it[0], it[1])
        }
        section(Accent.Teal, true, headerStay, sliderStay, R.drawable.ic_calendar_month, R.string.title_stay, R.string.type_max_gap, R.string.desc_stay) {
            SliderReadouts.stay(it[0], it[1])
        }
        sliderFileSize.valueFormatter = SliderReadouts.fileSize
        section(Accent.Marigold, true, headerFileSize, sliderFileSize, R.drawable.ic_stairs, R.string.title_file_size, R.string.type_log, R.string.desc_file_size) {
            SliderReadouts.fileSize.format(it[0])
        }
        sliderBooking.valueFormatter = SliderReadouts.time
        section(Accent.Coral, true, headerBooking, sliderBooking, R.drawable.ic_schedule, R.string.title_booking, R.string.type_blocked, R.string.desc_booking) {
            SliderReadouts.booking(it[0], it[1])
        }
        sliderSalary.valueFormatter = SliderReadouts.money
        section(Accent.Violet, true, headerSalary, sliderSalary, R.drawable.ic_flag, R.string.title_salary, R.string.type_markers, R.string.desc_salary) {
            SliderReadouts.budget(it[0], it[1])
        }
        sliderSalary.rangeLabelFormatter = RangeLabelFormatter.width(SliderReadouts.money)
        headerThermostat.bind(Accent.Coral, R.drawable.ic_light_mode, R.string.title_thermostat, R.string.type_dial_markers, R.string.desc_thermostat)
        dialThermostat.valueFormatter = SliderReadouts.celsius
        headerThermostat.showReadout(SliderReadouts.thermostat(dialThermostat.value), false)
        dialThermostat.doOnValuesChanged { values, fromUser -> headerThermostat.showReadout(SliderReadouts.thermostat(values[0]), !fromUser) }
        sliderPriceInputs.valueFormatter = SliderReadouts.money
        section(Accent.Cobalt, true, headerPriceInputs, sliderPriceInputs, R.drawable.ic_payments, R.string.title_price_inputs, R.string.type_inputs, R.string.desc_price_inputs) {
            SliderReadouts.budget(it[0], it[1])
        }
        sliderPriceInputs.bindRangeInputs(inputMinPrice, inputMaxPrice)
        setupTrimmers()
        setupAutoMove()
        setupGradients()
        setupFloors()
        section(Accent.Sky, false, headerPlan, sliderPlan, R.drawable.ic_lock, R.string.title_plan, R.string.type_disabled, R.string.desc_plan) {
            SliderReadouts.plain(it[0], it[1])
        }
    }

    private fun setupImages() = with(binding) {
        headerImage.bind(Accent.Coral, R.drawable.ic_image, R.string.title_image, R.string.type_image, R.string.desc_image)
        sliderSurge.valueFormatter = SliderReadouts.time
        fun render(animate: Boolean) {
            val text = SliderReadouts.surge(sliderSurge.startValue, sliderSurge.endValue, sliderShades.startValue, sliderShades.endValue)
            headerImage.showReadout(text, animate)
        }
        render(animate = false)
        sliderSurge.doOnValuesChanged { _, fromUser -> render(animate = !fromUser) }
        sliderShades.doOnValuesChanged { _, fromUser -> render(animate = !fromUser) }
    }

    private fun setupDials() = with(binding) {
        headerDials.bind(Accent.Cobalt, R.drawable.ic_schedule, R.string.title_dials, R.string.type_circular, R.string.desc_dials)
        fun render(animate: Boolean) {
            headerDials.showReadout(SliderReadouts.dials(dialShift.startValue, dialShift.endValue, dialFee.value), animate)
        }
        render(animate = false)
        dialShift.doOnValuesChanged { _, fromUser -> render(animate = !fromUser) }
        dialFee.doOnValuesChanged { _, fromUser -> render(animate = !fromUser) }
        chipsDirection.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.firstOrNull() == R.id.chipAnticlockwise) {
                dialShift.anticlockwise()
                dialFee.anticlockwise()
                dialFee.startAngle = GAUGE_START_ANTICLOCKWISE
            } else {
                dialShift.clockwise()
                dialFee.clockwise()
                dialFee.startAngle = GAUGE_START_CLOCKWISE
            }
        }
    }

    private fun setupPhoto() = with(binding) {
        headerPhoto.bind(Accent.Marigold, R.drawable.ic_image, R.string.title_photo, R.string.type_photo, R.string.desc_photo)
        sliderPhoto.valueFormatter = SliderReadouts.time
        sliderPhoto.contentDescription = getString(R.string.title_photo)
        dialPhoto.contentDescription = getString(R.string.title_photo)
        fun render(animate: Boolean) = headerPhoto.showReadout(SliderReadouts.hours(sliderPhoto.startValue, sliderPhoto.endValue), animate)
        render(animate = false)
        sliderPhoto.doOnValuesChanged { values, fromUser ->
            if (fromUser) dialPhoto.setValues(values, animate = true)
            render(animate = !fromUser)
        }
        dialPhoto.doOnValuesChanged { values, fromUser ->
            if (fromUser) sliderPhoto.setValues(values, animate = true)
        }
        buttonStartPhoto.setOnClickListener { launchPicker(0) }
        buttonEndPhoto.setOnClickListener { launchPicker(1) }
        chipsCrop.setOnCheckedStateChangeListener { _, _ -> originalPhotos.indices.forEach(::showPhoto) }
        buttonResetPhotos.setOnClickListener {
            (loadJobs + cropJobs).forEach { it?.cancel() }
            pickedPhotos.fill(null)
            originalPhotos.fill(null)
            sliderPhoto.setDefaultPhotos()
            dialPhoto.setDefaultPhotos()
        }
    }

    private fun launchPicker(thumb: Int) {
        pickingThumb = thumb
        pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun applyPhoto(thumb: Int, uri: Uri) {
        loadJobs[thumb]?.cancel()
        loadJobs[thumb] = lifecycleScope.launch {
            val bitmap = ThumbPhotoLoader.load(this@XmlDemoActivity, uri)
            if (bitmap == null) {
                Toast.makeText(this@XmlDemoActivity, R.string.photo_failed, Toast.LENGTH_SHORT).show()
                return@launch
            }
            pickedPhotos[thumb] = uri
            originalPhotos[thumb] = bitmap
            showPhoto(thumb)
        }
    }

    private fun showPhoto(thumb: Int) {
        val original = originalPhotos[thumb] ?: return
        val faceOnly = binding.chipsCrop.checkedChipId == R.id.chipCropFace
        cropJobs[thumb]?.cancel()
        cropJobs[thumb] = lifecycleScope.launch {
            val shown = if (faceOnly) withContext(Dispatchers.Default) { ThumbImageCropper.cropToFace(original) } else original
            binding.sliderPhoto.replacePhoto(thumb, shown)
            binding.dialPhoto.replacePhoto(thumb, shown)
        }
    }

    private fun VRRangeSlider.replacePhoto(thumb: Int, bitmap: Bitmap) {
        thumbImages = thumbImages.toMutableList().also { it[thumb] = BitmapDrawable(resources, bitmap) }
    }

    private fun VRCircularRangeSlider.replacePhoto(thumb: Int, bitmap: Bitmap) {
        thumbImages = thumbImages.toMutableList().also { it[thumb] = BitmapDrawable(resources, bitmap) }
    }

    private fun VRRangeSlider.setDefaultPhotos() {
        thumbImages = listOf(getDrawable(R.drawable.thumb_sunrise), getDrawable(R.drawable.thumb_night))
    }

    private fun VRCircularRangeSlider.setDefaultPhotos() {
        thumbImages = listOf(getDrawable(R.drawable.thumb_sunrise), getDrawable(R.drawable.thumb_night))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_PICKING, pickingThumb)
        outState.putStringArray(KEY_PHOTOS, pickedPhotos.map { it?.toString() }.toTypedArray())
    }

    private fun setupTrimmers() = with(binding) {
        headerVideoTrim.bind(Accent.Marigold, R.drawable.ic_play, R.string.title_video_trim, R.string.type_trimmer, R.string.desc_video_trim)
        headerVoiceTrim.bind(Accent.Teal, R.drawable.ic_mic, R.string.title_voice_trim, R.string.type_waveform, R.string.desc_voice_trim)
        trimmerVideo.frames = DemoFrames.sunset()
        trimmerVoice.waveform = SliderReadouts.voiceWaveform
        for ((trimmer, header, title) in listOf(
            Triple(trimmerVideo, headerVideoTrim, R.string.title_video_trim),
            Triple(trimmerVoice, headerVoiceTrim, R.string.title_voice_trim),
        )) {
            trimmer.valueFormatter = SliderReadouts.clipTime
            trimmer.contentDescription = getString(title)
            fun render(animate: Boolean) = header.showReadout(SliderReadouts.trim(trimmer.startValue, trimmer.endValue, trimmer.playhead), animate)
            render(animate = false)
            trimmer.addOnTrimChangeListener { _, _, _, fromUser -> render(animate = !fromUser) }
            trimmer.addOnPlayheadChangeListener { _, _, fromUser -> render(animate = !fromUser) }
        }
        val ticker = object : Runnable {
            var last = 0L
            override fun run() {
                val now = android.os.SystemClock.uptimeMillis()
                val head = trimmerVideo.playhead ?: trimmerVideo.startValue
                val next = head + (now - last) / 1000f
                trimmerVideo.playhead = if (next >= trimmerVideo.endValue) trimmerVideo.startValue else next
                headerVideoTrim.showReadout(SliderReadouts.trim(trimmerVideo.startValue, trimmerVideo.endValue, trimmerVideo.playhead), animate = false)
                last = now
                trimmerVideo.postOnAnimation(this)
            }
        }
        var playing = false
        buttonPlayVideo.setOnClickListener {
            playing = !playing
            if (playing) {
                ticker.last = android.os.SystemClock.uptimeMillis()
                trimmerVideo.postOnAnimation(ticker)
            } else {
                trimmerVideo.removeCallbacks(ticker)
            }
            buttonPlayVideo.setText(if (playing) R.string.action_stop else R.string.action_play)
            buttonPlayVideo.setIconResource(if (playing) R.drawable.ic_stop else R.drawable.ic_play)
        }
    }

    private fun setupDual() = with(binding) {
        headerDual.bind(Accent.Cobalt, R.drawable.ic_compare, R.string.title_dual, R.string.type_dual, R.string.desc_dual)
        val cobalt = ContextCompat.getColor(this@XmlDemoActivity, R.color.cobalt)
        val coral = ContextCompat.getColor(this@XmlDemoActivity, R.color.coral)
        sliderDual.rangeColors = RangeColorProvider.cycle(cobalt, coral)
        sliderDual.valueFormatter = SliderReadouts.money
        sliderDual.contentDescription = getString(R.string.title_dual)
        fun render(animate: Boolean) = headerDual.showReadout(SliderReadouts.dual(sliderDual.values[0], sliderDual.values[1]), animate)
        render(animate = false)
        sliderDual.doOnValuesChanged { _, fromUser -> render(animate = !fromUser) }
    }

    private fun setupAutoMove() = with(binding) {
        headerAuto.bind(Accent.Sky, R.drawable.ic_play, R.string.title_auto, R.string.type_auto, R.string.desc_auto)
        sliderAutoWindow.valueFormatter = SliderReadouts.time
        sliderAutoMarker.valueFormatter = SliderReadouts.time
        sliderAutoWindow.contentDescription = getString(R.string.label_window)
        sliderAutoMarker.contentDescription = getString(R.string.label_marker)
        fun chosen(): Pair<Duration, String> = when (chipsDuration.checkedChipId) {
            R.id.chip30s -> 30.seconds to getString(R.string.duration_30s)
            R.id.chip1m -> 1.minutes to getString(R.string.duration_1m)
            R.id.chip5m -> 5.minutes to getString(R.string.duration_5m)
            else -> 10.seconds to getString(R.string.duration_10s)
        }
        fun render(animate: Boolean) {
            headerAuto.showReadout(SliderReadouts.autoMove(sliderAutoWindow.startValue, sliderAutoWindow.endValue, chosen().second), animate)
        }
        fun showPlaying(playing: Boolean) {
            buttonPlay.setText(if (playing) R.string.action_stop else R.string.action_play)
            buttonPlay.setIconResource(if (playing) R.drawable.ic_stop else R.drawable.ic_play)
        }
        render(animate = false)
        sliderAutoWindow.doOnValuesChanged { _, fromUser ->
            sliderAutoMarker.stopAutoMove()
            render(animate = !fromUser)
        }
        chipsDuration.setOnCheckedStateChangeListener { _, _ ->
            sliderAutoMarker.stopAutoMove()
            render(animate = true)
        }
        sliderAutoMarker.onAutoMoveEnd = { showPlaying(false) }
        buttonPlay.setOnClickListener {
            if (sliderAutoMarker.isAutoMoving) {
                sliderAutoMarker.stopAutoMove()
            } else {
                sliderAutoMarker.startAutoMove(
                    to = sliderAutoWindow.endValue,
                    duration = chosen().first,
                    from = sliderAutoWindow.startValue,
                )
                showPlaying(true)
            }
        }
    }

    private fun setupGradients() = with(binding) {
        headerGradients.bind(Accent.Violet, R.drawable.ic_gradient, R.string.title_gradients, R.string.type_gradient, R.string.desc_gradients)
        sliderGradient.contentDescription = getString(R.string.title_gradients)
        var selected = SliderGradient.Twilight
        fun render(animate: Boolean) {
            headerGradients.showReadout(SliderReadouts.gradient(selected.name, sliderGradient.startValue, sliderGradient.endValue), animate)
        }
        SliderGradient.entries.forEach { gradient ->
            val chip = Chip(this@XmlDemoActivity, null, R.attr.showcaseChipStyle).apply {
                id = View.generateViewId()
                text = gradient.name
                isCheckable = true
                isChecked = gradient == selected
                chipIcon = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, gradient.smoothColors).apply {
                    shape = GradientDrawable.OVAL
                }
                isChipIconVisible = true
                setOnClickListener {
                    selected = gradient
                    sliderGradient.setActiveTrackGradient(gradient)
                    sliderGradient.thumbStrokeColor = gradient.colorAt(0.5f)
                    render(animate = true)
                }
            }
            chipsGradient.addView(chip)
        }
        sliderGradient.thumbStrokeColor = selected.colorAt(0.5f)
        render(animate = false)
        sliderGradient.doOnValuesChanged { _, fromUser -> render(animate = !fromUser) }
    }

    private fun setupFloors() = with(binding) {
        headerFloors.bind(Accent.Marigold, R.drawable.ic_stairs, R.string.title_floors, R.string.type_vertical, R.string.desc_floors)
        sliderLoad.valueFormatter = SliderReadouts.kilograms
        fun render(animate: Boolean) {
            val text = SliderReadouts.floors(sliderFloors.startValue, sliderFloors.endValue, sliderLoad.value)
            headerFloors.showReadout(text, animate)
        }
        render(animate = false)
        sliderFloors.doOnValuesChanged { _, fromUser -> render(animate = !fromUser) }
        sliderLoad.doOnValuesChanged { _, fromUser -> render(animate = !fromUser) }
    }

    private fun section(
        accent: Accent,
        tintSlider: Boolean,
        header: ViewSectionHeaderBinding,
        slider: VRRangeSlider,
        icon: Int,
        title: Int,
        tag: Int,
        description: Int,
        readout: (List<Float>) -> String,
    ) {
        header.bind(accent, icon, title, tag, description)
        if (tintSlider) slider.applyAccent(accent)
        slider.contentDescription = getString(title)
        header.showReadout(readout(slider.values), animate = false)
        slider.doOnValuesChanged { values, fromUser -> header.showReadout(readout(values), animate = !fromUser) }
    }

    private fun setupCodeOnlyStyling() = with(binding) {
        val teal = ContextCompat.getColor(this@XmlDemoActivity, R.color.teal)
        val cobalt = ContextCompat.getColor(this@XmlDemoActivity, R.color.cobalt)
        val coral = ContextCompat.getColor(this@XmlDemoActivity, R.color.coral)
        sliderAdjust.rangeColors = RangeColorProvider { _, start, end -> if (start < 0.5f && end <= 0.5f) coral else teal }
        sliderAdjust.valueFormatter = SliderReadouts.percent
        sliderRating.valueFormatter = SliderReadouts.rating
        sliderBudget.valueFormatter = SliderReadouts.money
        sliderPackage.valueFormatter = SliderReadouts.money
        sliderRadius.valueFormatter = SliderReadouts.kilometres
        sliderDistance.valueFormatter = SliderReadouts.kilometres
        sliderUrgency.rangeColors = RangeColorProvider.byPosition(teal, cobalt, coral)
        sliderUrgency.valueFormatter = SliderReadouts.plainFormatter
    }

    private fun setupPresets() = with(binding) {
        chipsAnimation.setOnCheckedStateChangeListener { _, checkedIds ->
            sliderPackage.sliderAnimation = when (checkedIds.firstOrNull()) {
                R.id.chipBouncy -> SliderAnimation.Bouncy
                R.id.chipElastic -> SliderAnimation.Elastic
                R.id.chipBounce -> SliderAnimation.Bounce
                else -> SliderAnimation.Gentle
            }
        }
        chipsPackage.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.chipBasic -> sliderPackage.setValues(0f, 300f, animate = true)
                R.id.chipStandard -> sliderPackage.setValues(250f, 600f, animate = true)
                R.id.chipPremium -> sliderPackage.setValues(650f, 1000f, animate = true)
            }
        }
    }

    private companion object {
        const val GAUGE_START_CLOCKWISE = 135f
        const val GAUGE_START_ANTICLOCKWISE = 45f
        const val KEY_PHOTOS = "picked_photos"
        const val KEY_PICKING = "picking_thumb"
    }
}
