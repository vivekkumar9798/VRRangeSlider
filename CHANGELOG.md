# Changelog

## Unreleased

### Added

- Range label: text under the middle of each range, such as its length. `vrs_rangeLabel` (`width`, `minutes`, `seconds`) and `rangeLabelFormatter` in Views, `VRSliderDefaults.rangeLabel()` in Compose. `RangeLabelFormatter.width()`, `minutes()` and `seconds()` cover common cases.
- Circular sliders get markers and limit haptics: pins across the ring with labels just inside it, snapping with `markerSnap`, and a buzz at a limit or on a marker. `VRCircularRangeSlider.markers`, `vrs_markers` and `markers`/`markerSnap` on `VRCircularSlider` and `VRCircularRangeSlider`.
- Six new GIFs in the README gallery: histogram, blocked zones with the range label, markers, dial markers, input boxes and the trimmer.

## 1.2.0

### Added

- Markers: pins on the track with an optional label under it, such as "Average" or "Recommended". Set `markerSnap` and a dragged thumb snaps onto a nearby marker. `vrs_markers`, `vrs_markerLabels`, `vrs_markerSnap`, `markers`, `markerSnap`, and `VRSliderDefaults.markers()` in Compose. Labels that would overlap the one before are left out.
- Limit haptics: a firm buzz when a drag runs into the track end, the other thumb, the maximum separation or a blocked zone, and a light one when a thumb lands on a marker. On by default; turn off with `vrs_limitHaptic="false"`, `isLimitHapticOn` or `VRSliderDefaults.style(limitHaptic = false)`.
- Jump keys: Home and End go to the track ends, Page Up and Page Down move a tenth of the track. Hold Shift on a draggable range to move the whole range. Works on linear and circular sliders in Views and Compose. `SliderSpec.jump()` and `pageFrom()` share the logic.

## 1.1.0

### Added

- Histogram above the track: bars inside the selection light up. `vrs_histogram` and `histogram` in Views, `VRSliderDefaults.histogram()` in Compose.
- Drag the whole range: touch between the thumbs and drag to move the range with its width kept. `vrs_rangeDraggable`, `rangeDraggable`.
- Maximum separation: limit how wide each range can be. `vrs_maxSeparation`, `maxSeparation`.
- Value scales: `SliderScale.Linear`, `SliderScale.Logarithmic`, `SliderScale.Power(exponent)` or your own. `vrs_valueScale`, `valueScale`, `scale`.
- `ThumbPicker.pickAt` picks in track fractions, so touch areas keep their size on any scale.
- The histogram works on vertical sliders: bars grow beside the track.
- The value bubble floats over the histogram by default, so no empty band is left above the bars. Turn it off with `vrs_tooltipOverHistogram="false"` or `VRSliderDefaults.histogram(tooltipOverlap = false)`.
- Move the whole range from the keyboard (Shift + arrow keys) and from TalkBack ("Move range forward" and "Move range back" actions).
- `AutoMoveEffect` takes `valueRange` and `scale`, so auto moves on a logarithmic slider glide evenly along the track.
- Blocked zones: parts of the track that cannot be picked, drawn as striped bands. `vrs_blockedRanges`, `blockedRanges`.
- Input boxes for exact values: `bindRangeInputs()` for two EditTexts in Views, `VRRangeInputs` in Compose. Typed values follow the slider's rules. `ValueParser` reads numbers like "$1,200".
- Trimmer for video and audio: `VRTrimmerView` and `VRTrimmer`, with frames or a waveform, handles, clip drag, a playhead, and minimum and maximum duration. `VideoFrames.load()` reads frames from a video.

### Changed

- Value animations and auto moves run along the track position, so on non-linear scales the thumbs move at an even speed.

## 1.0.1

### Fixed

- Listeners no longer receive an outdated value when another listener changes the slider from inside its callback. Applies to `VRRangeSlider` and `VRCircularRangeSlider`.
- An auto move started on the last frame of the previous one now keeps running.
- `ThumbImageCropper` accepts hardware bitmaps, the default when decoding photos on newer Android versions.

### Added

- Instrumented tests for value updates, auto move restarts, and face cropping on many threads at once.

## 1.0.0

- First release: 19 slider types for XML Views and Jetpack Compose, gradient presets, photo thumbs with face crop, auto move, circular dials and animation presets.
