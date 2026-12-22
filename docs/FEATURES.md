# VRRangeSlider: features

[Back to README](../README.md)

<a name="features"></a>
<img src="readme/header-features.svg" width="100%" alt="Features" />

### Slider modes

| Mode | XML | Compose |
|---|---|---|
| Single value | `app:vrs_mode="single"` | `VRSlider(value, onValueChange)` |
| Range | `app:vrs_mode="range"` | `VRRangeSlider(value = a..b)` |
| Multi-range | `app:vrs_rangeCount="2"` | `VRMultiRangeSlider(ranges)` |
| Centered | `app:vrs_mode="centered"` | `VRCenteredSlider(value)` |
| Dual (free thumbs) | `app:vrs_mode="dual"` | `VRDualSlider(first, second)` |
| Vertical | `app:vrs_orientation="vertical"` | `orientation = SliderOrientation.Vertical` |
| Circular | `VRCircularRangeSlider` | `VRCircularSlider`, `VRCircularRangeSlider` |

### ⭕ Circular slider

```xml
<com.vr.rangeslider.views.VRCircularRangeSlider
    android:layout_width="220dp"
    android:layout_height="220dp"
    app:vrs_startAngle="-90"
    app:vrs_sweepAngle="360"
    app:vrs_direction="clockwise"
    app:vrs_valueFrom="0"
    app:vrs_valueTo="1440"
    app:vrs_labelFormat="time12h"
    app:vrs_centerCaption="Shift" />
```

```kotlin
dial.anticlockwise()
dial.clockwise()
```

Use `vrs_sweepAngle="270"` for a gauge with a gap at the bottom. When you switch a gauge to anticlockwise,
also move `startAngle` (for example from 135 to 45) so the gap stays at the bottom.

### 🖼️ Photo thumbs and face crop

```xml
app:vrs_startThumbImage="@drawable/photo_a"
app:vrs_endThumbImage="@drawable/photo_b"
app:vrs_thumbWidth="40dp"
```

```kotlin
slider.setThumbImage(R.drawable.my_logo)
slider.setThumbImage(bitmap)
slider.setThumbImages(startBitmap, endBitmap)

val faceOnly = ThumbImageCropper.cropToFace(bitmap)
slider.setThumbImage(faceOnly)

val zoomed = ThumbImageCropper.cropSquare(bitmap, focusX = 0.5f, focusY = 0.3f, zoom = 2f)
```

`cropToFace` finds the largest face with Android's built in face detector and falls back to a centered
square when there is none. Run it off the main thread. The sample app shows a full gallery picker flow
using the Photo Picker, which needs no storage permission.

### ▶️ Auto move

```kotlin
slider.startAutoMove(to = 1080f, duration = 2.minutes, from = 480f)
slider.startAutoMove(listOf(200f, 800f), 30.seconds, repeat = AutoMoveRepeat.Reverse)
slider.stopAutoMove()
slider.onAutoMoveEnd = { completed -> }
```

```kotlin
AutoMoveEffect(
    running = playing,
    from = 480f,
    to = 1080f,
    duration = 30.seconds,
    onValueChange = { marker = it },
    onFinished = { playing = false },
)
```

Touching the slider stops auto move. Repeat modes: `Once`, `Restart`, `Reverse`. On a slider with a non-linear scale, pass `valueRange` and `scale` to `AutoMoveEffect` so the thumb glides at an even speed along the track.

### 🌈 Gradients

Presets: `Ocean`, `Sunset`, `Aurora`, `Twilight`, `Mint`, `Ember`, `Berry`, `Lagoon`, `Heat`, `Graphite`.

```xml
app:vrs_gradientPreset="sunset"
```

```kotlin
slider.setActiveTrackGradient(SliderGradient.Sunset)
slider.rangeColors = RangeColorProvider.byPosition(SliderGradient.Heat)
```

Custom gradients (`vrs_activeTrackStartColor`, `CenterColor`, `EndColor`) are blended in OKLab automatically.

### 💫 Animation presets

`None`, `Smooth`, `Snappy`, `Gentle`, `Linear`, `Bouncy`, `Elastic`, `Bounce`

```xml
app:vrs_animation="bouncy"
```

```kotlin
slider.sliderAnimation = SliderAnimation.Elastic
VRSliderDefaults.style(animation = SliderAnimation.Gentle)
```

### 🎨 Range images

Show your own image inside the selected range: `Stretch`, `Fill` (revealed by the range) or `Tile`.

```xml
app:vrs_activeTrackImage="@drawable/stripes"
app:vrs_activeTrackImageMode="tile"
```

<a name="histogram"></a>

### 📊 Histogram above the track

Show how your data is spread, like the number of stays in each price band. Pass one height per bar; bars split the track into equal widths and the ones inside the selection light up.

```xml
app:vrs_histogram="@array/price_histogram"
app:vrs_histogramHeight="56dp"
app:vrs_histogramColor="#297B3FF2"
app:vrs_histogramActiveColor="#BF7B3FF2"
```

```kotlin
slider.histogram = listOf(2f, 5f, 9f, 14f, 9f, 4f)

VRRangeSlider(
    value = price,
    onValueChange = { price = it },
    style = VRSliderDefaults.style(histogram = VRSliderDefaults.histogram(values = counts)),
)
```

The value bubble floats over the bars, so no empty band is left above them. Set `vrs_tooltipOverHistogram="false"` or `histogram(tooltipOverlap = false)` to place it above the bars instead. On vertical sliders the bars grow beside the track.

<a name="drag-range"></a>

### ↔️ Drag the whole range

Drag between the thumbs to move the range and keep its width. Tapping still moves the nearest thumb, and narrow ranges can be grabbed between the visible thumbs. Shift + arrow keys move the whole range, and TalkBack offers "Move range forward" and "Move range back" actions.

```xml
app:vrs_rangeDraggable="true"
```

```kotlin
VRRangeSlider(value = dates, onValueChange = { dates = it }, rangeDraggable = true)
```

<a name="max-separation"></a>

### 📏 Maximum separation

Limit how wide a range can be, for example a booking of at most 14 nights. Works with `block` and `push`, with steps, and with several ranges.

```xml
app:vrs_maxSeparation="14"
```

```kotlin
VRRangeSlider(value = stay, onValueChange = { stay = it }, valueRange = 1f..60f, stepSize = 1f, maxSeparation = 14f)
```

<a name="scales"></a>

### 📈 Logarithmic and custom scales

Give small values more room, so 1 MB and 10 GB are both easy to pick. Values, steps and formatting stay the same; only the position on the track changes.

```xml
app:vrs_valueScale="logarithmic"
```

```kotlin
VRSlider(value = size, onValueChange = { size = it }, valueRange = 1f..10_240f, scale = SliderScale.Logarithmic)
slider.valueScale = SliderScale.Power(2f)
```

Implement `SliderScale` for your own mapping.

<a name="blocked-zones"></a>

### 🚧 Blocked zones

Mark parts of the track that cannot be picked, like meeting slots that are already booked. They are drawn as striped bands. A range stops at them and never covers one; a single thumb jumps to the nearest free edge.

```xml
<!-- res/values/arrays.xml: start, end pairs -->
<array name="booked_slots">
    <item>600</item>
    <item>690</item>
</array>

app:vrs_blockedRanges="@array/booked_slots"
app:vrs_blockedColor="#33E5484D"
```

```kotlin
slider.blockedRanges = listOf(600f..690f, 780f..840f)

VRRangeSlider(
    value = meeting,
    onValueChange = { meeting = it },
    valueRange = 480f..1200f,
    stepSize = 15f,
    blockedRanges = listOf(600f..690f, 780f..840f),
)
```

<a name="markers"></a>

### 📍 Markers

Pins on the track for reference points, such as "Average" or "Recommended", with an optional label under the track. Set `markerSnap` (a fraction of the track) and a dragged thumb snaps onto a marker when it comes that close. Labels that would overlap the one before are left out; the pin still shows.

```xml
<!-- res/values/arrays.xml -->
<array name="salary_markers">
    <item>60000</item>
    <item>95000</item>
</array>
<string-array name="salary_marker_labels">
    <item>Low</item>
    <item>Average</item>
</string-array>

app:vrs_markers="@array/salary_markers"
app:vrs_markerLabels="@array/salary_marker_labels"
app:vrs_markerSnap="0.03"
app:vrs_markerColor="#334155"
```

```kotlin
slider.markers = listOf(SliderMarker(60000f, "Low"), SliderMarker(95000f, "Average", color = Color.RED))
slider.markerSnap = 0.03f

VRRangeSlider(
    value = salary,
    onValueChange = { salary = it },
    valueRange = 30000f..200000f,
    markers = listOf(SliderMarker(60000f, "Low"), SliderMarker(95000f, "Average")),
    markerSnap = 0.03f,
    style = VRSliderDefaults.style(markers = VRSliderDefaults.markers(color = Color(0xFF334155))),
)
```

<a name="range-label"></a>

### 📐 Range label

Shows text under the middle of each range, such as its length: "1 h 30 min", "0:45" or "$50,000". The text takes the range's color unless you set one.

```xml
app:vrs_rangeLabel="minutes"   <!-- width, minutes or seconds -->
app:vrs_rangeLabelColor="#FF6B5B"
```

```kotlin
slider.rangeLabelFormatter = RangeLabelFormatter.width(money)

VRRangeSlider(
    value = meeting,
    onValueChange = { meeting = it },
    valueRange = 480f..1200f,
    style = VRSliderDefaults.style(rangeLabel = VRSliderDefaults.rangeLabel(RangeLabelFormatter.minutes())),
)
```

<a name="haptics"></a>

### 📳 Limit haptics

A drag that runs into something gives a firm buzz once: the track end, the other thumb, the maximum separation or a blocked zone. Landing on a marker gives a light one. Stepped sliders still tick on each step. It is on by default and follows the main haptic switch.

```xml
app:vrs_limitHaptic="false"
```

```kotlin
slider.isLimitHapticOn = false

VRSlider(value = v, onValueChange = { v = it }, style = VRSliderDefaults.style(limitHaptic = false))
```

<a name="keyboard"></a>

### ⌨️ Keyboard keys

| Key | What it does |
|---|---|
| Arrow keys, `+`, `-` | One step |
| Page Up / Page Down | A tenth of the track, in whole steps |
| Home / End | Track start or end, stopping at the other thumb |
| Shift + any of these | Moves the whole range, when `rangeDraggable` is on |

These work in Views and Compose, on linear and circular sliders, with no setup.

Markers and limit haptics also work on circular sliders: pins cross the ring and labels sit just inside it.

```kotlin
VRCircularSlider(
    value = heat,
    onValueChange = { heat = it },
    valueRange = 10f..30f,
    markers = listOf(SliderMarker(19f, "Eco"), SliderMarker(22f, "Comfort")),
    markerSnap = 0.04f,
)
```

<a name="input-boxes"></a>

### ⌨️ Input boxes

Let people type the exact numbers. The boxes follow the slider while it is dragged, and a typed value is applied on Next, Done or when the box loses focus. Typed values follow the slider's rules: range, steps, separation and blocked zones. `"$1,200"` reads as 1200.

```kotlin
// XML Views: bind any two EditTexts, such as TextInputEditTexts
slider.bindRangeInputs(minInput, maxInput, formatter = ValueFormatter.decimal("0"))

// Compose: pass the same value and rules as the slider
VRRangeInputs(
    value = price,
    onValueChange = { price = it },
    valueRange = 0f..2000f,
    stepSize = 10f,
    prefix = "$",
    startLabel = "Min price",
    endLabel = "Max price",
)
```

Pass a `ValueParser` to read your own formats.

<a name="trimmer"></a>

### ✂️ Trimmer

A video or audio trimmer: frames (or a waveform) with two handles. Drag a handle to trim, drag inside to move the whole clip, and drag the playhead or tap inside to seek. `minDuration` and `maxDuration` limit the clip length. Vertical scrolls that start on the trimmer still scroll the page.

```xml
<com.vr.rangeslider.views.VRTrimmerView
    android:id="@+id/trimmer"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:vrs_trimFrom="0"
    app:vrs_trimTo="30"
    app:vrs_trimStart="4"
    app:vrs_trimEnd="16"
    app:vrs_trimMinDuration="3"
    app:vrs_trimMaxDuration="20"
    app:vrs_trimPlayhead="7" />
```

```kotlin
trimmer.frames = VideoFrames.load(context, videoUri, count = 10) // call off the main thread
trimmer.addOnTrimChangeListener { _, start, end, fromUser -> }
trimmer.addOnPlayheadChangeListener { _, position, fromUser -> player.seekTo(position) }

VRTrimmer(
    value = clip,
    onValueChange = { clip = it },
    valueRange = 0f..30f,
    frames = frames,              // List<ImageBitmap>, or waveform = amplitudes
    playhead = position,
    onPlayheadChange = { position = it },
    minDuration = 3f,
    maxDuration = 20f,
)
```

Style it with `VRSliderDefaults.trimmer(handleColor = ..., stripHeight = ...)` or the `vrs_trim*` attributes below.

### 🔗 DataBinding

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_startValue="@={vm.minPrice}"
    app:vrs_endValue="@={vm.maxPrice}"
    app:vrs_valueFormatter="@{vm.money}"
    app:vrs_onTrackingStop="@{(view, thumb) -> vm.onTrackingStopped(thumb)}" />
```

Binding attributes: `vrs_value`, `vrs_values`, `vrs_startValue`, `vrs_endValue` (all two-way),
`vrs_valueFormatter`, `vrs_rangeColorProvider`, `vrs_sliderMode`, `vrs_tooltipVisibility`, `vrs_maxSeparation`, `vrs_histogramValues`,
`vrs_onTrackingStart`, `vrs_onTrackingStop`.

### 👂 Listeners

```kotlin
slider.doOnValuesChanged { values, fromUser -> }
slider.doOnValueChanged { value, fromUser -> }
slider.doOnRangeChanged { start, end, fromUser -> }
slider.doOnRangesChanged { ranges, fromUser -> }
slider.doOnTracking(onStart = { thumb -> }, onStop = { thumb -> })
```

### 🔢 Formatting

```kotlin
slider.valueFormatter = ValueFormatter.decimal("#,##0").withPrefix("$")
slider.valueFormatter = ValueFormatter.timeOfDay(is24Hour = false)
```

[Back to README](../README.md)
