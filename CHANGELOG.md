# Changelog

## 1.0.1

### Fixed

- Listeners no longer receive an outdated value when another listener changes the slider from inside its callback. Applies to `VRRangeSlider` and `VRCircularRangeSlider`.
- An auto move started on the last frame of the previous one now keeps running.
- `ThumbImageCropper` accepts hardware bitmaps, the default when decoding photos on newer Android versions.

### Added

- Instrumented tests for value updates, auto move restarts, and face cropping on many threads at once.

## 1.0.0

- First release: 19 slider types for XML Views and Jetpack Compose, gradient presets, photo thumbs with face crop, auto move, circular dials and animation presets.
