<div align="center">

<img src="docs/readme/banner.svg" width="100%" alt="VRRangeSlider: beautiful, animated range sliders for Android" />

<br/><br/>

[![JitPack](https://img.shields.io/jitpack/version/com.github.vivekkumar9798/VRRangeSlider?style=for-the-badge&label=JitPack&color=2F45D8)](https://jitpack.io/#vivekkumar9798/VRRangeSlider)
![minSdk](https://img.shields.io/badge/minSdk-24-34A853?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Compose-ready-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
[![License](https://img.shields.io/badge/License-Apache%202.0-F59E0B?style=for-the-badge)](LICENSE)

<br/>

<table>
<tr>
<td align="center"><img src="docs/media/13-circular.gif" width="230" alt="Circular dials" /></td>
<td align="center"><img src="docs/media/02-range.gif" width="230" alt="Range slider" /></td>
<td align="center"><img src="docs/media/16-auto-move.gif" width="230" alt="Auto move" /></td>
</tr>
</table>

<a href="#download"><img src="https://img.shields.io/badge/Download-1D4ED8?style=for-the-badge" alt="Download" /></a> <a href="#gallery"><img src="https://img.shields.io/badge/Gallery-F97316?style=for-the-badge" alt="Gallery" /></a> <a href="#types"><img src="https://img.shields.io/badge/Slider%20types-7C3AED?style=for-the-badge" alt="Slider types" /></a> <a href="#quickstart"><img src="https://img.shields.io/badge/Quick%20start-10B981?style=for-the-badge" alt="Quick start" /></a> <a href="#features"><img src="https://img.shields.io/badge/Features-DC2626?style=for-the-badge" alt="Features" /></a> <a href="#reference"><img src="https://img.shields.io/badge/XML%20attributes-C026D3?style=for-the-badge" alt="XML attributes" /></a> <a href="#compose"><img src="https://img.shields.io/badge/Compose-0891B2?style=for-the-badge" alt="Compose" /></a>

</div>

<br/>

<img src="docs/readme/features.svg" width="100%" alt="19 slider types, XML and Compose, smooth gradients, photo thumbs, circular dials, auto move, animation presets, accessible, pure Kotlin" />

<a name="download"></a>
<img src="docs/readme/header-download.svg" width="100%" alt="Download" />

> **Latest: 1.1.0.** Adds a histogram, whole-range drag, maximum separation, logarithmic scales, blocked zones, input boxes and a video and audio trimmer. See the [changelog](CHANGELOG.md).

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
    implementation("com.github.vivekkumar9798.VRRangeSlider:vrrangeslider-views:1.1.0")
    implementation("com.github.vivekkumar9798.VRRangeSlider:vrrangeslider-compose:1.1.0")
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
    implementation 'com.github.vivekkumar9798.VRRangeSlider:vrrangeslider-views:1.1.0'
    implementation 'com.github.vivekkumar9798.VRRangeSlider:vrrangeslider-compose:1.1.0'
}
```
</details>

<details>
<summary><b>Version catalog (libs.versions.toml)</b></summary>

```toml
[versions]
vrrangeslider = "1.1.0"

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
| `vrrangeslider-views` | XML layouts, ViewBinding, DataBinding (`VRRangeSlider`, `VRCircularRangeSlider`) |
| `vrrangeslider-compose` | Jetpack Compose (`VRSlider`, `VRRangeSlider`, `VRDualSlider`, `VRCircularSlider` and more) |
| `vrrangeslider-core` | The engine only: values, steps, snapping, formatting, gradients, image crop |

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
</table>
</div>

<br/>

<a name="choose"></a>
<img src="docs/readme/header-choose.svg" width="100%" alt="Which slider do I need?" />

| I want the user to... | Use |
|---|---|
| Pick one number | [Single value](#1-single-value) |
| Pick a from and to | [Range](#2-range) |
| Pick several windows at once | [Multi-range](#3-multi-range) |
| Go below or above a neutral point | [Centered](#4-centered) |
| Pick whole numbers with a gap between thumbs | [Stepped with push](#5-stepped-with-push) |
| Choose from a fixed list | [Discrete values](#6-discrete-values) |
| Choose hours of the day | [Time of day](#7-time-of-day) or [Circular dial](#13-circular-dial) |
| Compare two separate values | [Dual](#15-dual) |
| Watch a value play out over time | [Auto move](#16-auto-move) |
| Save horizontal space | [Vertical](#18-vertical) or [Circular dial](#13-circular-dial) |

<br/>

<a name="types"></a>
<img src="docs/readme/header-types.svg" width="100%" alt="Slider types explained" />

Every type works in **XML** and in **Compose**. Open the code blocks under each phone to copy a working example.

### 1. Single value

<table>
<tr>
<td width="250" align="center"><img src="docs/media/01-single.gif" width="230" alt="Single value slider" /></td>
<td>

**What it does:** One thumb picks one number.

**Use it for:** Distance, volume, brightness, a radius around the user.

</td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_mode="single"
    app:vrs_valueFrom="1"
    app:vrs_valueTo="50"
    app:vrs_stepSize="1"
    app:vrs_value="15"
    app:vrs_labelSuffix=" km" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
var radius by remember { mutableFloatStateOf(15f) }

VRSlider(
    value = radius,
    onValueChange = { radius = it },
    valueRange = 1f..50f,
    stepSize = 1f,
)
```
</details>

### 2. Range

<table>
<tr>
<td>

**What it does:** Two thumbs select a start and an end. Tooltips show both values and merge when they touch.

**Use it for:** Price filters, budgets, age ranges.

</td>
<td width="250" align="center"><img src="docs/media/02-range.gif" width="230" alt="Range slider" /></td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_valueFrom="0"
    app:vrs_valueTo="5000"
    app:vrs_stepSize="50"
    app:vrs_startValue="800"
    app:vrs_endValue="2400"
    app:vrs_labelPrefix="$"
    app:vrs_tooltipMode="always"
    app:vrs_activeTrackStartColor="#FFF5A524"
    app:vrs_activeTrackEndColor="#FFFF6B5B"
    app:vrs_gradientSpan="activeRange" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
var budget by remember { mutableStateOf(800f..2400f) }

VRRangeSlider(
    value = budget,
    onValueChange = { budget = it },
    valueRange = 0f..5000f,
    stepSize = 50f,
    style = VRSliderDefaults.style(
        track = VRSliderDefaults.track(
            activeGradient = listOf(Color(0xFFF5A524), Color(0xFFFF6B5B)),
            gradientSpan = GradientSpan.ActiveRange,
        ),
        tooltip = VRSliderDefaults.tooltip(mode = TooltipMode.Always),
        valueFormatter = ValueFormatter.Default.withPrefix("$"),
    ),
)
```
</details>

### 3. Multi-range

<table>
<tr>
<td width="250" align="center"><img src="docs/media/03-multi-range.gif" width="230" alt="Multi-range slider" /></td>
<td>

**What it does:** Any number of ranges on one track, each in its own color. Ranges never overlap.

**Use it for:** Split shifts, opening hours with a lunch break, several time windows.

</td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_valueFrom="0"
    app:vrs_valueTo="1440"
    app:vrs_stepSize="30"
    app:vrs_rangeCount="2"
    app:vrs_values="@array/shift_values"
    app:vrs_rangeColors="@array/shift_colors"
    app:vrs_minSeparation="30"
    app:vrs_labelFormat="time24h" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
var shifts by remember { mutableStateOf(listOf(420f..660f, 840f..1140f)) }

VRMultiRangeSlider(
    ranges = shifts,
    onRangesChange = { shifts = it },
    valueRange = 0f..1440f,
    stepSize = 30f,
    minSeparation = 30f,
)
```
</details>

### 4. Centered

<table>
<tr>
<td>

**What it does:** The fill grows left or right from an anchor point, so negative and positive values read clearly.

**Use it for:** Adjustments such as +/- percent, balance, exposure, temperature offset.

</td>
<td width="250" align="center"><img src="docs/media/04-centered.gif" width="230" alt="Centered slider" /></td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_mode="centered"
    app:vrs_valueFrom="-50"
    app:vrs_valueTo="50"
    app:vrs_anchorValue="0"
    app:vrs_stepSize="5"
    app:vrs_showTicks="true"
    app:vrs_labelSuffix="%" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
var adjust by remember { mutableFloatStateOf(10f) }

VRCenteredSlider(
    value = adjust,
    onValueChange = { adjust = it },
    valueRange = -50f..50f,
    anchor = 0f,
    stepSize = 5f,
)
```
</details>

### 5. Stepped with push

<table>
<tr>
<td width="250" align="center"><img src="docs/media/05-stepped-push.gif" width="230" alt="Stepped with push slider" /></td>
<td>

**What it does:** Values move in fixed steps. When one thumb reaches the other, it pushes it along instead of stopping.

**Use it for:** Team size, number of rooms, any count with a minimum gap.

</td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_valueFrom="1"
    app:vrs_valueTo="12"
    app:vrs_stepSize="1"
    app:vrs_minSeparation="1"
    app:vrs_thumbCollision="push"
    app:vrs_snapMode="onRelease"
    app:vrs_showTicks="true"
    app:vrs_thumbShape="roundedRect" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRRangeSlider(
    value = crew,
    onValueChange = { crew = it },
    valueRange = 1f..12f,
    stepSize = 1f,
    minSeparation = 1f,
    collision = ThumbCollision.Push,
    snapMode = SnapMode.OnRelease,
)
```
</details>

### 6. Discrete values

<table>
<tr>
<td>

**What it does:** Only the values you list can be picked, and every one can have its own label.

**Use it for:** Ratings, sizes (S, M, L, XL), plans, uneven steps.

</td>
<td width="250" align="center"><img src="docs/media/06-discrete.gif" width="230" alt="Discrete values slider" /></td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_discreteValues="@array/rating_values"
    app:vrs_tickLabels="@array/rating_labels"
    app:vrs_showTickLabels="true"
    app:vrs_showTicks="true"
    app:vrs_tooltipMode="never" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRRangeSlider(
    value = rating,
    onValueChange = { rating = it },
    valueRange = 1f..5f,
    discreteValues = listOf(1f, 2f, 3f, 4f, 5f),
    style = VRSliderDefaults.style(
        ticks = VRSliderDefaults.ticks(
            showTicks = true,
            showLabels = true,
            labels = listOf("1", "2", "3", "4", "5"),
        ),
    ),
)
```
</details>

### 7. Time of day

<table>
<tr>
<td width="250" align="center"><img src="docs/media/07-time.gif" width="230" alt="Time of day slider" /></td>
<td>

**What it does:** Values are minutes from midnight, shown as clock times in 12 or 24 hour format.

**Use it for:** Working hours, delivery windows, quiet hours.

</td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_valueFrom="0"
    app:vrs_valueTo="1440"
    app:vrs_stepSize="30"
    app:vrs_startValue="540"
    app:vrs_endValue="1080"
    app:vrs_minSeparation="60"
    app:vrs_labelFormat="time12h"
    app:vrs_showTickLabels="true"
    app:vrs_tickLabelEvery="12" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRRangeSlider(
    value = hours,
    onValueChange = { hours = it },
    valueRange = 0f..1440f,
    stepSize = 30f,
    minSeparation = 60f,
    style = VRSliderDefaults.style(valueFormatter = ValueFormatter.timeOfDay()),
)
```
</details>

### 8. Icons on thumbs

<table>
<tr>
<td>

**What it does:** Each thumb can carry its own small icon, tinted to match.

**Use it for:** Start and end markers like home and flag, min and max, sun and moon.

</td>
<td width="250" align="center"><img src="docs/media/08-thumb-icons.gif" width="230" alt="Icons on thumbs slider" /></td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_startThumbIcon="@drawable/ic_home"
    app:vrs_endThumbIcon="@drawable/ic_flag"
    app:vrs_thumbIconTint="@color/blue"
    app:vrs_thumbWidth="32dp"
    app:vrs_thumbIconSize="16dp" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRRangeSlider(
    value = distance,
    onValueChange = { distance = it },
    style = VRSliderDefaults.style(
        thumb = VRSliderDefaults.thumb(
            width = 32.dp,
            icons = listOf(painterResource(R.drawable.ic_home), painterResource(R.drawable.ic_flag)),
            iconSize = 16.dp,
        ),
    ),
)
```
</details>

### 9. Color follows the range

<table>
<tr>
<td width="250" align="center"><img src="docs/media/09-range-colors.gif" width="230" alt="Color follows the range slider" /></td>
<td>

**What it does:** The range takes its color from where it sits on the track, sampled from a gradient.

**Use it for:** Urgency, risk or heat levels where the color itself carries meaning.

</td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```kotlin
slider.rangeColors = RangeColorProvider.byPosition(SliderGradient.Heat)
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRRangeSlider(
    value = urgency,
    onValueChange = { urgency = it },
    style = VRSliderDefaults.style(
        track = VRSliderDefaults.track(rangeColors = RangeColorProvider.byPosition(SliderGradient.Heat)),
    ),
)
```
</details>

### 10. Animation presets

<table>
<tr>
<td>

**What it does:** Values set from code glide to their new position using one of 8 presets.

**Use it for:** Preset buttons (Basic, Standard, Premium), reset actions, guided onboarding.

</td>
<td width="250" align="center"><img src="docs/media/10-animation-presets.gif" width="230" alt="Animation presets slider" /></td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_animation="bouncy" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRRangeSlider(
    value = pack,
    onValueChange = { pack = it },
    style = VRSliderDefaults.style(animation = SliderAnimation.Bouncy),
)
```
</details>

### 11. Thumb shapes

<table>
<tr>
<td width="250" align="center"><img src="docs/media/11-thumb-shapes.gif" width="230" alt="Thumb shapes slider" /></td>
<td>

**What it does:** Circle, rounded rectangle or diamond thumbs, with labels above or below a square track.

**Use it for:** Matching your brand, or showing that a slider is a different kind of control.

</td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_thumbShape="roundedRect"
    app:vrs_thumbWidth="14dp"
    app:vrs_thumbHeight="26dp"
    app:vrs_thumbCornerRadius="4dp"
    app:vrs_trackCornerRadius="0dp"
    app:vrs_tickLabelPosition="above" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRSliderDefaults.style(
    thumb = VRSliderDefaults.thumb(
        shape = ThumbShape.RoundedRect,
        width = 14.dp,
        height = 26.dp,
        cornerRadius = 4.dp,
    ),
    track = VRSliderDefaults.track(cornerRadius = 0.dp),
)
```
</details>

### 12. Images inside the range

<table>
<tr>
<td>

**What it does:** Your own drawable fills the selected part: stretched, revealed (fill) or repeated (tile).

**Use it for:** Surge pricing stripes, color pickers, product textures.

</td>
<td width="250" align="center"><img src="docs/media/12-range-images.gif" width="230" alt="Images inside the range slider" /></td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_activeTrackImage="@drawable/range_stripes"
    app:vrs_activeTrackImageMode="tile"
    app:vrs_trackHeight="14dp" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRSliderDefaults.track(
    height = 14.dp,
    activeImage = painterResource(R.drawable.range_stripes),
    activeImageMode = TrackImageMode.Tile,
)
```
</details>

### 13. Circular dial

<table>
<tr>
<td width="250" align="center"><img src="docs/media/13-circular.gif" width="230" alt="Circular dial slider" /></td>
<td>

**What it does:** A full circle or a gauge arc. Drag the thumbs around, with the value shown in the middle. It can turn clockwise or anticlockwise.

**Use it for:** Shift planners, sleep schedules, timers, fee gauges.

</td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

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
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRCircularRangeSlider(
    value = shift,
    onValueChange = { shift = it },
    valueRange = 0f..1440f,
    stepSize = 30f,
    style = VRSliderDefaults.circular(
        startAngle = -90f,
        sweepAngle = 360f,
        direction = CircularDirection.Clockwise,
        valueFormatter = ValueFormatter.timeOfDay(),
        caption = "Shift",
    ),
)
```
</details>

### 14. Photo thumbs

<table>
<tr>
<td>

**What it does:** Any picture, cropped into the thumb with a clean ring. Load from resources, a Bitmap, or the gallery, with optional automatic face crop.

**Use it for:** Profile pictures, people comparison, branded logos.

</td>
<td width="250" align="center"><img src="docs/media/14-photo-thumbs.gif" width="230" alt="Photo thumbs slider" /></td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_startThumbImage="@drawable/sunrise"
    app:vrs_endThumbImage="@drawable/night"
    app:vrs_thumbWidth="40dp"
    app:vrs_thumbStrokeColor="@android:color/white"
    app:vrs_thumbStrokeWidth="3dp" />

slider.setThumbImages(
    ThumbImageCropper.cropToFace(photoA),
    ThumbImageCropper.cropToFace(photoB),
)
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRSliderDefaults.thumb(
    width = 40.dp,
    strokeColor = Color.White,
    strokeWidth = 3.dp,
    images = listOf(painterResource(R.drawable.sunrise), BitmapPainter(face.asImageBitmap())),
)
```
</details>

### 15. Dual

<table>
<tr>
<td width="250" align="center"><img src="docs/media/15-dual.gif" width="230" alt="Dual slider" /></td>
<td>

**What it does:** Two independent thumbs on one track that can pass each other, each in its own color. Unlike a range, nothing is selected between them.

**Use it for:** Comparing two values: your price vs the market, before vs after.

</td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_mode="dual"
    app:vrs_valueFrom="0"
    app:vrs_valueTo="1000"
    app:vrs_startValue="450"
    app:vrs_endValue="620"
    app:vrs_tooltipMode="always" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRDualSlider(
    first = you,
    second = market,
    onValueChange = { a, b -> you = a; market = b },
    valueRange = 0f..1000f,
    firstColor = Color(0xFF2747E8),
    secondColor = Color(0xFFFF6B5B),
)
```
</details>

### 16. Auto move

<table>
<tr>
<td>

**What it does:** The slider travels by itself from one value to another over any duration, once, repeating or back and forth. A touch stops it.

**Use it for:** Playback of a day, progress previews, demos and tutorials.

</td>
<td width="250" align="center"><img src="docs/media/16-auto-move.gif" width="230" alt="Auto move slider" /></td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```kotlin
slider.startAutoMove(
    to = 1080f,
    duration = 10.seconds,
    from = 480f,
    repeat = AutoMoveRepeat.Once,
)
slider.onAutoMoveEnd = { completed -> }
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
AutoMoveEffect(
    running = playing,
    from = 480f,
    to = 1080f,
    duration = 10.seconds,
    onValueChange = { marker = it },
    onFinished = { playing = false },
)
```
</details>

### 17. Gradient presets

<table>
<tr>
<td width="250" align="center"><img src="docs/media/17-gradient-presets.gif" width="230" alt="Gradient presets slider" /></td>
<td>

**What it does:** 10 ready-made gradients blended in OKLab, so the colors stay vivid where they meet.

**Use it for:** Beautiful defaults without picking colors: Ocean, Sunset, Aurora, Twilight, Mint, Ember, Berry, Lagoon, Heat, Graphite.

</td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    app:vrs_gradientPreset="twilight"
    app:vrs_gradientSpan="track" />

slider.setActiveTrackGradient(SliderGradient.Aurora)
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRSliderDefaults.track(activeGradient = SliderGradient.Aurora.toColors())
```
</details>

### 18. Vertical

<table>
<tr>
<td>

**What it does:** Every slider type also works vertically, with the lowest value at the bottom.

**Use it for:** Floors, levels, equalizers, compact side panels.

</td>
<td width="250" align="center"><img src="docs/media/18-vertical.gif" width="230" alt="Vertical slider" /></td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    android:layout_width="wrap_content"
    android:layout_height="260dp"
    app:vrs_orientation="vertical"
    app:vrs_valueFrom="0"
    app:vrs_valueTo="30"
    app:vrs_startValue="2"
    app:vrs_endValue="12" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRRangeSlider(
    value = floors,
    onValueChange = { floors = it },
    valueRange = 0f..30f,
    stepSize = 1f,
    orientation = SliderOrientation.Vertical,
    modifier = Modifier.height(260.dp),
)
```
</details>

### 19. Disabled

<table>
<tr>
<td width="250" align="center"><img src="docs/media/19-disabled.png" width="230" alt="Disabled slider" /></td>
<td>

**What it does:** A dimmed, read-only state that keeps the values visible.

**Use it for:** Locked plans, fields waiting on another choice, premium features.

</td>
</tr>
</table>

<details>
<summary><b>XML</b></summary>

```xml
<com.vr.rangeslider.views.VRRangeSlider
    android:enabled="false" />
```
</details>

<details>
<summary><b>Compose</b></summary>

```kotlin
VRRangeSlider(value = plan, onValueChange = {}, enabled = false)
```
</details>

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

<a name="features"></a>
<img src="docs/readme/header-features.svg" width="100%" alt="Features" />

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

### ↔️ Drag the whole range

Drag between the thumbs to move the range and keep its width. Tapping still moves the nearest thumb, and narrow ranges can be grabbed between the visible thumbs. Shift + arrow keys move the whole range, and TalkBack offers "Move range forward" and "Move range back" actions.

```xml
app:vrs_rangeDraggable="true"
```

```kotlin
VRRangeSlider(value = dates, onValueChange = { dates = it }, rangeDraggable = true)
```

### 📏 Maximum separation

Limit how wide a range can be, for example a booking of at most 14 nights. Works with `block` and `push`, with steps, and with several ranges.

```xml
app:vrs_maxSeparation="14"
```

```kotlin
VRRangeSlider(value = stay, onValueChange = { stay = it }, valueRange = 1f..60f, stepSize = 1f, maxSeparation = 14f)
```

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

<br/>

<a name="reference"></a>
<img src="docs/readme/header-reference.svg" width="100%" alt="XML attribute reference" />

<details>
<summary><b>Values and behaviour</b></summary>

| Attribute | Type | Description |
|---|---|---|
| `vrs_mode` | `single` `range` `centered` `dual` | Slider type |
| `vrs_valueFrom` / `vrs_valueTo` | float | Value bounds |
| `vrs_value` | float | Value in single and centered mode |
| `vrs_startValue` / `vrs_endValue` | float | Range values |
| `vrs_values` | float array | All thumb values (multi-range) |
| `vrs_rangeCount` | integer | Number of ranges |
| `vrs_stepSize` | float | Step between values, 0 for continuous |
| `vrs_discreteValues` | float array | Only these values can be selected |
| `vrs_anchorValue` | float | Center point for centered mode |
| `vrs_minSeparation` | float | Minimum distance between thumbs |
| `vrs_maxSeparation` | float | Maximum width of each range, 0 for no limit |
| `vrs_rangeDraggable` | boolean | Drag between thumbs to move the whole range |
| `vrs_valueScale` | `linear` `logarithmic` | How values are spread along the track |
| `vrs_thumbCollision` | `block` `push` | What happens when thumbs meet |
| `vrs_snapMode` | `immediate` `onRelease` | When values snap to steps |
| `vrs_orientation` | `horizontal` `vertical` | Direction |
| `vrs_animation` | `none` `smooth` `snappy` `gentle` `linear` `bouncy` `elastic` `bounce` | Animation preset |
| `vrs_animationDuration` | integer (ms) | Override preset duration |
| `vrs_hapticFeedback` | boolean | Tick on each step |
| `android:enabled` | boolean | Disabled state |
</details>

<details>
<summary><b>Track, gradients and colors</b></summary>

| Attribute | Type | Description |
|---|---|---|
| `vrs_trackHeight` / `vrs_activeTrackHeight` | dimension | Track thickness |
| `vrs_trackCornerRadius` | dimension | Track corner radius |
| `vrs_trackColor` / `vrs_activeTrackColor` | color | Track colors |
| `vrs_gradientPreset` | `ocean` `sunset` `aurora` `twilight` `mint` `ember` `berry` `lagoon` `heat` `graphite` | Ready-made gradient |
| `vrs_activeTrackStartColor` / `CenterColor` / `EndColor` | color | Custom gradient |
| `vrs_gradientSpan` | `track` `activeRange` | Gradient across the whole track or only the range |
| `vrs_rangeColors` | color array | One color per range |
| `vrs_tintThumbsWithRangeColor` | boolean | Thumbs take their range color |
| `vrs_highlightActiveRange` | boolean | Thicken the range while dragging |
| `vrs_activeTrackImage` | drawable | Image inside the range |
| `vrs_activeTrackImageMode` | `stretch` `fill` `tile` | How the image is drawn |
| `vrs_histogram` | float array | One bar height per band above the track |
| `vrs_histogramHeight` / `vrs_histogramMargin` | dimension | Bar area height and gap above the thumbs |
| `vrs_histogramBarSpacing` / `vrs_histogramCornerRadius` | dimension | Gap between bars, bar corners |
| `vrs_histogramColor` / `vrs_histogramActiveColor` | color | Bars outside and inside the selection |
| `vrs_tooltipOverHistogram` | boolean | Bubble floats over the bars (default `true`) |
| `vrs_blockedRanges` | float array | Start, end pairs that cannot be picked |
| `vrs_blockedColor` / `vrs_blockedStripeColor` | color | Blocked band and its stripes |
</details>

<details>
<summary><b>Thumbs</b></summary>

| Attribute | Type | Description |
|---|---|---|
| `vrs_thumbShape` | `circle` `roundedRect` `diamond` | Thumb shape |
| `vrs_thumbWidth` / `vrs_thumbHeight` | dimension | Thumb size |
| `vrs_thumbCornerRadius` | dimension | Corner radius for rounded thumbs |
| `vrs_thumbColor` | color | Fill |
| `vrs_thumbStrokeColor` / `vrs_thumbStrokeWidth` | color / dimension | Ring |
| `vrs_thumbElevation` | dimension | Shadow |
| `vrs_thumbDrawable` | drawable | Replace the thumb entirely |
| `vrs_thumbIcon` / `vrs_startThumbIcon` / `vrs_endThumbIcon` | drawable | Small tinted icon |
| `vrs_thumbIconTint` / `vrs_thumbIconSize` | color / dimension | Icon style |
| `vrs_thumbImage` / `vrs_startThumbImage` / `vrs_endThumbImage` | drawable | Photo cropped to the thumb |
| `vrs_thumbPressedScale` | float | Grow while pressed |
| `vrs_haloRadius` / `vrs_haloColor` | dimension / color | Press halo |
| `vrs_thumbTouchSize` | dimension | Touch target size |
</details>

<details>
<summary><b>Ticks, tooltips and labels</b></summary>

| Attribute | Type | Description |
|---|---|---|
| `vrs_showTicks` | boolean | Dots on each step |
| `vrs_tickSize` / `vrs_tickColor` / `vrs_activeTickColor` | | Tick style |
| `vrs_showTickLabels` / `vrs_tickLabels` / `vrs_tickLabelEvery` | | Labels under the track |
| `vrs_tickLabelPosition` | `below` `above` | Label side |
| `vrs_tooltipMode` | `never` `whileDragging` `afterFirstTouch` `always` | Value bubble |
| `vrs_tooltipBackgroundColor` / `vrs_tooltipTextColor` / `vrs_tooltipTextSize` | | Bubble style |
| `vrs_mergeTooltips` | boolean | Merge bubbles that overlap |
| `vrs_labelPrefix` / `vrs_labelSuffix` | string | Text around values |
| `vrs_labelFormat` | `number` `time12h` `time24h` | Built in formats |
| `vrs_rangeSeparator` | string | Text between two values |
| `vrs_fontFamily` | font | Typeface for all text |
</details>

<details>
<summary><b>Circular only</b></summary>

| Attribute | Type | Description |
|---|---|---|
| `vrs_startAngle` | float (degrees) | Where the arc starts, 0 is 3 o'clock |
| `vrs_sweepAngle` | float (degrees) | Arc length, 360 for a full circle |
| `vrs_direction` | `clockwise` `anticlockwise` | Which way values grow |
| `vrs_showCenterLabel` | boolean | Value text in the middle |
| `vrs_centerTextSize` / `vrs_centerTextColor` | | Center text style |
| `vrs_centerCaption` / `vrs_centerCaptionColor` | | Small caption under the value |
</details>

<details>
<summary><b>Trimmer (VRTrimmerView)</b></summary>

| Attribute | Type | Description |
|---|---|---|
| `vrs_trimFrom` / `vrs_trimTo` | float | Length of the media, such as 0 to 30 seconds |
| `vrs_trimStart` / `vrs_trimEnd` | float | The part to keep |
| `vrs_trimStepSize` | float | Snap step, 0 for none |
| `vrs_trimMinDuration` / `vrs_trimMaxDuration` | float | Shortest and longest clip, 0 for no limit |
| `vrs_trimPlayhead` | float | Shows the playhead at this position |
| `vrs_trimWaveform` | float array | Amplitudes drawn when there are no frames |
| `vrs_trimHandleColor` / `vrs_trimGripColor` | color | Handles, frame border and grip lines |
| `vrs_trimStripColor` / `vrs_trimDimColor` | color | Strip background and the shade outside the clip |
| `vrs_trimWaveformColor` / `vrs_trimWaveformActiveColor` | color | Bars outside and inside the clip |
| `vrs_trimPlayheadColor` | color | Playhead line |
| `vrs_trimStripHeight` / `vrs_trimHandleWidth` | dimension | Strip height and handle width |
| `vrs_trimCornerRadius` / `vrs_trimBorderWidth` | dimension | Corners and frame border |
</details>

<br/>

<a name="compose"></a>
<img src="docs/readme/header-compose.svg" width="100%" alt="Jetpack Compose" />

| Composable | Purpose |
|---|---|
| `VRSlider` | Single value |
| `VRRangeSlider` | One range, or any spec with a list of values |
| `VRMultiRangeSlider` | Several ranges |
| `VRCenteredSlider` | Grows from a center point |
| `VRDualSlider` | Two free thumbs with their own colors |
| `VRCircularSlider` / `VRCircularRangeSlider` | Dials and gauges, with an optional `centerContent` slot |
| `VRTrimmer` | Video or audio trimmer with handles and a playhead |
| `VRRangeInputs` | Min and max text boxes that follow a range slider |
| `AutoMoveEffect` | Moves values over time |

Styling goes through `VRSliderDefaults`: `style()`, `track()`, `thumb()`, `tooltip()`, `ticks()`, `histogram()`, `circular()`, `trimmer()` and `inputs()`.

`VRSlider`, `VRRangeSlider` and `VRMultiRangeSlider` take `scale` and `blockedRanges`; the range sliders also take `maxSeparation` and `rangeDraggable`.

```kotlin
VRDualSlider(
    first = you,
    second = market,
    onValueChange = { a, b -> you = a; market = b },
    valueRange = 0f..1000f,
    firstColor = Color(0xFF2747E8),
    secondColor = Color(0xFFFF6B5B),
)

VRCircularRangeSlider(
    value = shift,
    onValueChange = { shift = it },
    valueRange = 0f..1440f,
    style = VRSliderDefaults.circular(
        startAngle = -90f,
        sweepAngle = 360f,
        direction = CircularDirection.Anticlockwise,
        images = listOf(painterResource(R.drawable.sunrise), painterResource(R.drawable.night)),
        activeGradient = SliderGradient.Twilight.toColors(),
    ),
)
```

<br/>

<a name="sample"></a>
<img src="docs/readme/header-sample.svg" width="100%" alt="Sample app" />

The `app` module shows all 19 types three times: XML with ViewBinding, two-way DataBinding with a ViewModel,
and Jetpack Compose. Open the project in Android Studio and run the `app` configuration.

<br/>

<a name="author"></a>
<img src="docs/readme/header-author.svg" width="100%" alt="Author and license" />

**Vivek** · [@vivekkumar9798](https://github.com/vivekkumar9798)

VRRangeSlider is designed and maintained by Vivek as the sole author.

<br/>

### License

```
Copyright 2026 Vivek

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

<div align="center">

If VRRangeSlider helps you, please give it a ⭐ on GitHub.

</div>
