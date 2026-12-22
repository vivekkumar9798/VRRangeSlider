<div align="center">

<img src="docs/readme/banner.svg" width="100%" alt="VRRangeSlider: beautiful, animated range sliders for Android" />

<br/><br/>

[![JitPack](https://img.shields.io/jitpack/version/com.github.vivekkumar9798/VRRangeSlider?style=for-the-badge&label=JitPack&color=2F45D8)](https://jitpack.io/#vivekkumar9798/VRRangeSlider)
![minSdk](https://img.shields.io/badge/minSdk-24-34A853?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Compose-ready-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
[![License](https://img.shields.io/badge/License-Apache%202.0-F59E0B?style=for-the-badge)](LICENSE)

<br/>

<a href="#download"><img src="https://img.shields.io/badge/Download-1D4ED8?style=for-the-badge" alt="Download" /></a> <a href="#gallery"><img src="https://img.shields.io/badge/Gallery-F97316?style=for-the-badge" alt="Gallery" /></a> <a href="docs/TYPES.md"><img src="https://img.shields.io/badge/Slider%20types-7C3AED?style=for-the-badge" alt="Slider types" /></a> <a href="#quickstart"><img src="https://img.shields.io/badge/Quick%20start-10B981?style=for-the-badge" alt="Quick start" /></a> <a href="docs/FEATURES.md"><img src="https://img.shields.io/badge/Features-DC2626?style=for-the-badge" alt="Features" /></a> <a href="docs/XML_ATTRIBUTES.md"><img src="https://img.shields.io/badge/XML%20attributes-C026D3?style=for-the-badge" alt="XML attributes" /></a> <a href="docs/COMPOSE.md"><img src="https://img.shields.io/badge/Compose-0891B2?style=for-the-badge" alt="Compose" /></a>

</div>

<br/>

<img src="docs/readme/features.svg" width="100%" alt="19 slider types, XML and Compose, smooth gradients, photo thumbs, circular dials, auto move, animation presets, accessible, pure Kotlin, histogram, range drag and limits, log and custom scales, blocked zones, input boxes, media trimmer, markers and haptics, range label, dial markers" />

<a name="download"></a>
<img src="docs/readme/header-download.svg" width="100%" alt="Download" />

> **Latest: 1.2.0.** Adds markers with snapping, a buzz when a drag hits a limit, and Home, End and Page keys. On `main` and coming in the next release: a range label under each range, and markers on circular dials. 1.1.0 brought the histogram, range drag, scales, blocked zones, input boxes and the trimmer.

**Step 1.** Add JitPack to `settings.gradle.kts`

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

**Step 2.** Add the module you need to your app `build.gradle.kts`

```kotlin
dependencies {
    implementation("com.github.vivekkumar9798.VRRangeSlider:vrrangeslider-views:1.2.0")
    implementation("com.github.vivekkumar9798.VRRangeSlider:vrrangeslider-compose:1.2.0")
}
```

Use one or both. Each module brings in `vrrangeslider-core` (the shared engine) automatically.

<details>
<summary><b>Groovy (build.gradle)</b></summary>

```groovy
repositories {
    maven { url 'https://jitpack.io' }
}

dependencies {
    implementation 'com.github.vivekkumar9798.VRRangeSlider:vrrangeslider-views:1.2.0'
    implementation 'com.github.vivekkumar9798.VRRangeSlider:vrrangeslider-compose:1.2.0'
}
```
</details>

<details>
<summary><b>Version catalog (libs.versions.toml)</b></summary>

```toml
[versions]
vrrangeslider = "1.2.0"

[libraries]
vrrangeslider-views = { module = "com.github.vivekkumar9798.VRRangeSlider:vrrangeslider-views", version.ref = "vrrangeslider" }
vrrangeslider-compose = { module = "com.github.vivekkumar9798.VRRangeSlider:vrrangeslider-compose", version.ref = "vrrangeslider" }
```

```kotlin
implementation(libs.vrrangeslider.views)
implementation(libs.vrrangeslider.compose)
```
</details>

| Module | Use it for |
|---|---|
| `vrrangeslider-views` | XML layouts, ViewBinding, DataBinding (`VRRangeSlider`, `VRCircularRangeSlider`, `VRTrimmerView`, `bindRangeInputs()`) |
| `vrrangeslider-compose` | Jetpack Compose (`VRSlider`, `VRRangeSlider`, `VRDualSlider`, `VRCircularSlider`, `VRTrimmer`, `VRRangeInputs` and more) |
| `vrrangeslider-core` | The engine only: values, steps, snapping, scales, blocked zones, formatting, parsing, gradients, image crop, video frames |

**Requirements:** minSdk 24, Java 17.

<br/>

<a name="gallery"></a>
<img src="docs/readme/header-gallery.svg" width="100%" alt="Gallery" />


<div align="center">
<table>
<tr><td align="center" width="25%"><img src="docs/media/01-single.gif" width="200" alt="Single value" /><br/><sub><b>Single value</b></sub></td><td align="center" width="25%"><img src="docs/media/02-range.gif" width="200" alt="Range with tooltips" /><br/><sub><b>Range with tooltips</b></sub></td><td align="center" width="25%"><img src="docs/media/03-multi-range.gif" width="200" alt="Multi-range, a color per range" /><br/><sub><b>Multi-range, a color per range</b></sub></td><td align="center" width="25%"><img src="docs/media/04-centered.gif" width="200" alt="Centered from zero" /><br/><sub><b>Centered from zero</b></sub></td></tr>
<tr><td align="center" width="25%"><img src="docs/media/05-stepped-push.gif" width="200" alt="Stepped, thumbs push each other" /><br/><sub><b>Stepped, thumbs push each other</b></sub></td><td align="center" width="25%"><img src="docs/media/06-discrete.gif" width="200" alt="Discrete values with labels" /><br/><sub><b>Discrete values with labels</b></sub></td><td align="center" width="25%"><img src="docs/media/07-time.gif" width="200" alt="Time of day" /><br/><sub><b>Time of day</b></sub></td><td align="center" width="25%"><img src="docs/media/08-thumb-icons.gif" width="200" alt="Icons on thumbs" /><br/><sub><b>Icons on thumbs</b></sub></td></tr>
<tr><td align="center" width="25%"><img src="docs/media/09-range-colors.gif" width="200" alt="Color follows the range" /><br/><sub><b>Color follows the range</b></sub></td><td align="center" width="25%"><img src="docs/media/10-animation-presets.gif" width="200" alt="Animation presets" /><br/><sub><b>Animation presets</b></sub></td><td align="center" width="25%"><img src="docs/media/11-thumb-shapes.gif" width="200" alt="Square and diamond thumbs" /><br/><sub><b>Square and diamond thumbs</b></sub></td><td align="center" width="25%"><img src="docs/media/12-range-images.gif" width="200" alt="Your image inside the range" /><br/><sub><b>Your image inside the range</b></sub></td></tr>
<tr><td align="center" width="25%"><img src="docs/media/13-circular.gif" width="200" alt="Circular dial and gauge" /><br/><sub><b>Circular dial and gauge</b></sub></td><td align="center" width="25%"><img src="docs/media/14-photo-thumbs.gif" width="200" alt="Photo thumbs" /><br/><sub><b>Photo thumbs</b></sub></td><td align="center" width="25%"><img src="docs/media/15-dual.gif" width="200" alt="Dual, thumbs pass each other" /><br/><sub><b>Dual, thumbs pass each other</b></sub></td><td align="center" width="25%"><img src="docs/media/16-auto-move.gif" width="200" alt="Auto move" /><br/><sub><b>Auto move</b></sub></td></tr>
<tr><td align="center" width="25%"><img src="docs/media/17-gradient-presets.gif" width="200" alt="Gradient presets" /><br/><sub><b>Gradient presets</b></sub></td><td align="center" width="25%"><img src="docs/media/18-vertical.gif" width="200" alt="Vertical" /><br/><sub><b>Vertical</b></sub></td><td align="center" width="25%"><img src="docs/media/19-disabled.png" width="200" alt="Disabled state" /><br/><sub><b>Disabled state</b></sub></td></tr>
<tr><td align="center" width="25%"><img src="docs/media/20-histogram.gif" width="200" alt="Histogram, drag the range" /><br/><sub><b>Histogram, drag the range</b></sub></td><td align="center" width="25%"><img src="docs/media/21-blocked-zones.gif" width="200" alt="Blocked zones, range label" /><br/><sub><b>Blocked zones, range label</b></sub></td><td align="center" width="25%"><img src="docs/media/22-markers.gif" width="200" alt="Markers that snap" /><br/><sub><b>Markers that snap</b></sub></td><td align="center" width="25%"><img src="docs/media/23-dial-markers.gif" width="200" alt="Markers on a dial" /><br/><sub><b>Markers on a dial</b></sub></td></tr>
<tr><td align="center" width="25%"><img src="docs/media/24-input-boxes.gif" width="200" alt="Input boxes" /><br/><sub><b>Input boxes</b></sub></td><td align="center" width="25%"><img src="docs/media/25-trimmer.gif" width="200" alt="Video and audio trimmer" /><br/><sub><b>Video and audio trimmer</b></sub></td></tr>
</table>
</div>

<br/>

<a name="choose"></a>
<img src="docs/readme/header-choose.svg" width="100%" alt="Which slider do I need?" />

| I want the user to... | Use |
|---|---|
| Pick one number | [Single value](docs/TYPES.md#1-single-value) |
| Pick a from and to | [Range](docs/TYPES.md#2-range) |
| Pick several windows at once | [Multi-range](docs/TYPES.md#3-multi-range) |
| Go below or above a neutral point | [Centered](docs/TYPES.md#4-centered) |
| Pick whole numbers with a gap between thumbs | [Stepped with push](docs/TYPES.md#5-stepped-with-push) |
| Choose from a fixed list | [Discrete values](docs/TYPES.md#6-discrete-values) |
| Choose hours of the day | [Time of day](docs/TYPES.md#7-time-of-day) or [Circular dial](docs/TYPES.md#13-circular-dial) |
| Compare two separate values | [Dual](docs/TYPES.md#15-dual) |
| Watch a value play out over time | [Auto move](docs/TYPES.md#16-auto-move) |
| Save horizontal space | [Vertical](docs/TYPES.md#18-vertical) or [Circular dial](docs/TYPES.md#13-circular-dial) |
| See how results spread before filtering | [Histogram](docs/FEATURES.md#histogram) |
| Move a whole range in one drag | [Drag the whole range](docs/FEATURES.md#drag-range) |
| Cap how long a range can be | [Maximum separation](docs/FEATURES.md#max-separation) |
| Pick from a very wide span, like 1 MB to 10 GB | [Logarithmic scale](docs/FEATURES.md#scales) |
| Skip times or values that are taken | [Blocked zones](docs/FEATURES.md#blocked-zones) |
| Type exact numbers as well as drag | [Input boxes](docs/FEATURES.md#input-boxes) |
| Cut a part of a video or voice note | [Trimmer](docs/FEATURES.md#trimmer) |
| Show reference points like "Average" | [Markers](docs/FEATURES.md#markers) |
| Show how long the range is | [Range label](docs/FEATURES.md#range-label) |
| Mark points on a dial, like "Eco" or "Comfort" | [Dial markers](docs/FEATURES.md#markers) |

<br/>

<a name="quickstart"></a>
<img src="docs/readme/header-quickstart.svg" width="100%" alt="Quick start" />

### XML

```xml
<com.vr.rangeslider.views.VRRangeSlider
    android:id="@+id/priceSlider"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:vrs_mode="range"
    app:vrs_valueFrom="0"
    app:vrs_valueTo="5000"
    app:vrs_stepSize="50"
    app:vrs_startValue="800"
    app:vrs_endValue="2400"
    app:vrs_gradientPreset="ocean"
    app:vrs_tooltipMode="whileDragging"
    app:vrs_labelPrefix="$" />
```

```kotlin
binding.priceSlider.doOnRangeChanged { start, end, fromUser ->
    binding.priceText.text = "$start to $end"
}

binding.priceSlider.setValues(1000f, 3000f, animate = true)
```

### Jetpack Compose

```kotlin
var price by remember { mutableStateOf(800f..2400f) }

VRRangeSlider(
    value = price,
    onValueChange = { price = it },
    valueRange = 0f..5000f,
    stepSize = 50f,
    style = VRSliderDefaults.style(
        track = VRSliderDefaults.track(activeGradient = SliderGradient.Ocean.toColors()),
    ),
)
```

### Create from code with an animation

```kotlin
val slider = VRRangeSlider.create(context, SliderAnimation.Bouncy)
val dial = VRCircularRangeSlider.create(context, SliderAnimation.Elastic)
```

<br/>

<a name="docs"></a>
## Documentation

| Guide | What is inside |
|---|---|
| [Slider types](docs/TYPES.md) | XML and Compose code for all 19 types |
| [Features](docs/FEATURES.md) | Circular dials, photo thumbs, auto move, gradients, histogram, range drag, scales, blocked zones, input boxes, trimmer, DataBinding, listeners, formatting |
| [XML attributes](docs/XML_ATTRIBUTES.md) | Every `vrs_` attribute, including the trimmer |
| [Jetpack Compose](docs/COMPOSE.md) | All composables and `VRSliderDefaults` |
| [Changelog](CHANGELOG.md) | What changed in each version |

<br/>

<a name="sample"></a>
<img src="docs/readme/header-sample.svg" width="100%" alt="Sample app" />

The `app` module shows all 19 types three times: XML with ViewBinding, two-way DataBinding with a ViewModel,
and Jetpack Compose. The XML and Compose screens also show the newer features: histogram with range drag,
maximum separation, logarithmic scale, blocked zones, input boxes, and video and voice trimmers.
Open the project in Android Studio and run the `app` configuration.

<br/>

<a name="author"></a>
<img src="docs/readme/header-author.svg" width="100%" alt="Author and license" />

**Vivek** · [@vivekkumar9798](https://github.com/vivekkumar9798)

VRRangeSlider is designed and maintained by Vivek as the sole author.

<br/>

Licensed under the [Apache License 2.0](LICENSE).

<div align="center">

If VRRangeSlider helps you, please give it a ⭐ on GitHub.

</div>
