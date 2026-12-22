# VRRangeSlider: XML attributes

[Back to README](../README.md)

<a name="reference"></a>
<img src="readme/header-reference.svg" width="100%" alt="XML attribute reference" />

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
| `vrs_limitHaptic` | boolean | Buzz at a limit or on a marker (default `true`) |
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
| `vrs_markers` | float array | Marker values |
| `vrs_markerLabels` | string array | One label per marker, under the track |
| `vrs_markerSnap` | float | Snap distance as a fraction of the track, 0 turns it off |
| `vrs_markerColor` / `vrs_markerLabelColor` | color | Pin and label colors |
| `vrs_markerWidth` / `vrs_markerHeight` | dimension | Pin thickness and length |
| `vrs_markerLabelTextSize` / `vrs_markerLabelMargin` | dimension | Label size and gap under the track |
| `vrs_rangeLabel` | `none` `width` `minutes` `seconds` | Text under the middle of each range |
| `vrs_rangeLabelColor` | color | Range label color (defaults to the range color) |
| `vrs_rangeLabelTextSize` / `vrs_rangeLabelMargin` | dimension | Range label size and gap |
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

[Back to README](../README.md)
