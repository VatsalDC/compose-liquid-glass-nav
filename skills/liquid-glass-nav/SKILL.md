---
name: liquid-glass-nav
description: Add an iOS-style liquid-glass bottom navigation bar to a Jetpack Compose app using compose-liquid-glass-nav. Use when the user wants a floating glass capsule tab bar with a refractive press-and-drag bubble, a full-width native-style glass bar, glass theming, glass on/off fallback, or haptic tab feedback.
---

# Liquid Glass Nav skill

This repo (`compose-liquid-glass-nav`) ships two bottom navigation bars for
Jetpack Compose, built on Haze glass. Follow these steps to get the iOS-style
liquid glass into an app. Do not reimplement the bars — consume the library.

## 1. Check the host app qualifies

- Jetpack Compose with Material3.
- `minSdk` 26 or higher. Full refraction renders only on Android 13+; below
  that the library automatically draws the same geometry as a painted bar, so
  never gate usage on OS version yourself.
- Haze comes in transitively (`haze`, `haze-blur`, `haze-glass` 2.2.0). Do not
  add Haze separately unless the app needs it directly — and if you do, keep
  every Haze artifact on one version.

## 2. Add the dependency

The library is fetched from JitPack. Add the repository once:

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

```kotlin
// app/build.gradle.kts
dependencies {
    implementation("com.github.VatsalDC:compose-liquid-glass-nav:1.0.0")
}
```

## 3. Wire the bar (default path)

`LiquidGlassScaffold` is the entry point. It owns the glass capture wiring,
which is the one part that is easy to get wrong — prefer it over placing the
bar manually:

```kotlin
var selected by remember { mutableIntStateOf(0) }
val items = listOf(
    LiquidGlassNavItem("Home", Icons.Outlined.Home, Icons.Filled.Home),
    LiquidGlassNavItem("Media", Icons.Outlined.PlayCircle, Icons.Filled.PlayCircle),
    LiquidGlassNavItem("Devices", Icons.Outlined.Devices, Icons.Filled.Devices),
    LiquidGlassNavItem("Settings", Icons.Outlined.Settings, Icons.Filled.Settings),
)

LiquidGlassScaffold(
    items = items,
    selectedIndex = selected,
    onSelect = { selected = it },
) { index ->
    Screen(index)
}
```

Rules:

- `selectedIndex` is clamped, so stale/restored state cannot crash the bar.
- An empty list draws nothing; 1 item stays centred. There is no fixed
  destination enum — any count works.
- Labels truncate with an ellipsis; the glyph never moves.
- Each tab is a `Role.Tab` with selected state; the label is the accessible name.
- Scrolling screens must add `LiquidGlassNavBarClearance` to their bottom
  content padding so the last item clears the floating bar.

## 4. Only go custom when you own the layout

If the host owns the layout (pager, custom chrome, snackbars), place the bar
directly. The content must be registered as the glass backdrop **before** the
bar in z order, with the same style on both sides:

```kotlin
val state = rememberLiquidGlassNavState()

Box(Modifier.fillMaxSize()) {
    Box(Modifier.fillMaxSize().liquidGlassSource(state)) { Screen() }
    LiquidGlassNavBar(
        items = items,
        selectedIndex = selected,
        onSelect = { selected = it },
        state = state,
        modifier = Modifier.align(Alignment.BottomCenter),
    )
}
```

Internals you must not break: the floating bar needs two capture layers, the
native bar one (`liquidGlassSource` handles this per style). The capsule
refracts the page only; the bubble refracts the page plus the finished bar and
glyphs. Darkness comes from an opaque plate under the glass, never from a tint
inside the style.

## 5. Theme, glass toggle, haptics

- `colors = rememberLiquidGlassNavColors()` resolves Dark, Light or OLED from
  `MaterialTheme.colorScheme.background`. Force one with
  `rememberLiquidGlassNavColors(LiquidGlassNavAppearance.Oled)` when the app
  has its own theme switch. Every value is a plain `Color`, so a full custom
  palette is a data-class copy away.
- `style = LiquidGlassNavStyle.Native` switches to the full-width bar.
- `glass = false` draws the painted material (same geometry and motion, no
  refraction). Expose it behind a "reduce transparency" or performance
  preference.
- Haptics are opt-in and silent by default (`LiquidGlassHaptics.None`). Use
  `rememberSystemLiquidGlassHaptics(enabled = ...)` or a custom implementation
  of the two hooks: `destinationChanged()` on tap-select,
  `thresholdCrossed()` when a drag crosses into the next destination. Neither
  fires when the current tab is re-selected.
- `isLiquidGlassSupported` is true on Android 13+; show it in debug UI to
  explain why a device renders painted instead of glass.

## 6. Verify on a real device, not just the emulator

- `./gradlew :demo:installDebug` builds the demo, which toggles
  floating/native, glass/painted and dark/OLED/light over dense colourful
  content.
- Judge glass colour only on hardware. Emulator GPUs (SwiftShader) exaggerate
  specular blowout and precision artefacts; the library's bubble runs with no
  specular or ambient light precisely so it refracts only the backdrop.

## Deliberate divergences from the source app

Record these if asked why the library differs from BeyondTheDevices 2.0.0:

- Bubble runs with zero specular/ambient light (pure refraction, no whitish
  flash on press).
- Light plate is fully opaque, matching Dark/OLED (no page bleed-through
  under the glass).
