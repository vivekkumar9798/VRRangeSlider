# VRRangeSlider: Jetpack Compose

[Back to README](../README.md)

<a name="compose"></a>
<img src="readme/header-compose.svg" width="100%" alt="Jetpack Compose" />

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

Styling goes through `VRSliderDefaults`: `style()`, `track()`, `thumb()`, `tooltip()`, `ticks()`, `histogram()`, `markers()`, `rangeLabel()`, `circular()`, `trimmer()` and `inputs()`.

`VRSlider`, `VRRangeSlider` and `VRMultiRangeSlider` take `scale`, `blockedRanges`, `markers` and `markerSnap`; the circular sliders take `markers` and `markerSnap` too; the range sliders also take `maxSeparation` and `rangeDraggable`.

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

[Back to README](../README.md)
