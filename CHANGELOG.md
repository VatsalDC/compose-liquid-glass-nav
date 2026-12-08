# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-08

### Added

- `LiquidGlassScaffold`, a screen host that wires Haze capture correctly.
- `LiquidGlassNavBar` with `LiquidGlassNavStyle.Floating` (the 320dp capsule
  with a refractive, draggable bubble) and `LiquidGlassNavStyle.Native` (the
  full-width bar with a per-tab growing pill).
- `LiquidGlassNavItem`, `LiquidGlassNavColors`, `LiquidGlassNavAppearance` and
  `rememberLiquidGlassNavColors()` for theme-adaptive Dark, OLED and Light
  palettes.
- `LiquidGlassNavState`, `rememberLiquidGlassNavState()` and
  `Modifier.liquidGlassSource()` for hosts that own their layout.
- Optional `LiquidGlassHaptics` hooks, with
  `rememberSystemLiquidGlassHaptics()`.
- Painted-material fallback via `glass = false`, applied automatically below
  Android 13.
- RTL-aware geometry, selection clamping, 0/1/2–5 item support, long-label
  ellipsis, and `Role.Tab` accessibility semantics.
- `LiquidGlassNavBarClearance` for scroll container padding.
- Demo app covering both styles, glass on/off and all palettes over dense
  colourful content.
- Unit tests for pill geometry and palette resolution; instrumented tests for
  selection behaviour and the glass path.

### Fixed

- Bubble lens runs with no specular or ambient light terms, so it refracts
  only the backdrop instead of flashing whitish on press. The 2.0.0 app this
  was extracted from runs `specularIntensity = 0.18`; the difference is
  strongest on emulator GPUs.
- Light plate is fully opaque, like Dark and OLED. The `0.90` alpha it
  inherited let page content bleed through sharply underneath the glass.
