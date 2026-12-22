# VRRangeSlider: slider types

[Back to README](../README.md)

<a name="types"></a>
<img src="readme/header-types.svg" width="100%" alt="Slider types explained" />

Every type works in **XML** and in **Compose**. Open the code blocks to copy a working example.

### 1. Single value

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

[Back to README](../README.md)
