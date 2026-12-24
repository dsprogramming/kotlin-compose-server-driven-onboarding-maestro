# Changelog

All notable changes to RouteReady for Android are recorded here.
The format follows Keep a Changelog, and versions follow the iOS-derived release names.

## [Unreleased]

## [0.0.3] - 2026-12-24

The first published release of the Android app: version 0.0.2 was never tagged, so this one also contains everything listed there.
The behavior follows the iOS 0.0.2 specification, and the appearance follows design 5.0.

### Added

- Design 5.0 tokens with the Nunito font: colors in light and dark, text styles, distances, radii, and sizes.
- Design 5.0 artwork: 17 icons and 11 illustrations as vector drawables, with dark versions.
- Design 5.0 components with previews in light, dark, and large text: buttons, selection cards, the input, and information cards.
- Design 5.0 scenes: a town, a road, and six subjects that fill any area.
- Design 5.0 screen plan: four arrangements for phones, folding phones, and tablets, decided by a pure function.
- Design 5.0 screen scaffold, which keeps the typed text and its focus when the window changes size.
- A visible Back control on every step after Welcome.
- A new app icon with a themed version, and a launch screen since Android 12.

### Changed

- The seven screens and the loading screen use design 5.0 in light and dark.
- Screen readers read the Back control first, and rows stay apart in large text.
- The fast gate, the device tests, and the Maestro flows run through the scripts of the Mobile Team Handbook.

## [0.0.2] - 2026-12-22

### Added

- Six-step configuration-driven onboarding with bundled and built-in definitions.
- Exact weekly delivery capacity, equipment readiness, and weekly-hours validation.
- Navigation 3 coordinator, Compose screens, design system, and stable test identifiers.
- JVM, Compose instrumented, Accessibility Test Framework, and Maestro coverage.
- Tag-gated release packaging with provenance attestations.
- Readable text in the dark theme, with a contrast test for every screen in both themes.
- Edge-to-edge screens without the platform action bar, with status bar icons that follow the theme.
