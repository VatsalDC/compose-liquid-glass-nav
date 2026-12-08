# Liquid Glass Nav

Two bottom navigation bars for Jetpack Compose: a floating glass capsule with
an iOS-style bubble, and a full-width native-style bar. Extracted from the
BeyondTheDevices Android app, so the optics, springs and geometry are the
tuned originals rather than a re-creation.

```kotlin
implementation("io.github.vatsaldc:liquid-glass-nav:1.0.0")
```

```kotlin
var selected by remember { mutableIntStateOf(0) }

LiquidGlassScaffold(
    items = items,               // List<LiquidGlassNavItem(label, icon, selectedIcon)>
    selectedIndex = selected,
    onSelect = { selected = it },
) { index ->
    Screen(index)
}
```

Pass `style = LiquidGlassNavStyle.Native` for the full-width bar, or
`glass = false` for the painted material with no refraction (also what renders
automatically below Android 13). Palette, haptics and insets are optional
parameters; scrolling screens should pad their last item with
`LiquidGlassNavBarClearance`. If you own the layout, use `LiquidGlassNavBar`
with `rememberLiquidGlassNavState()` and `Modifier.liquidGlassSource(state)`
applied to the content behind the bar.

## How it works

The bars are lenses over a live capture of the screen. Haze (`hazeSource`)
captures the content behind the bar, and `hazeGlass` draws that capture back
bent through a `GlassStyle` — refraction profile, strength, displacement and
depth. Nothing is blurred or tinted: the look comes from bending the real page.

The floating bar needs two captures. `pageState` holds the page alone, which
the capsule refracts. `stackState` holds the page plus the finished capsule and
glyphs, which the bubble refracts — that is why the bubble shows the bar and
icons bent inside it where it overlaps them. The capsule samples only
`pageState`: it sits inside the stack source, so sampling the stack would
refract its own dark plate and flatten to black. Darkness always comes from an
opaque plate drawn under the glass, never from a tint inside the style. The
bubble blooms in over ~160ms while the finger is down and eases back to a
painted pill at rest. The native bar is the same idea with one capture: opaque
plate plus glass behind the content, with a per-tab pill that grows in place.

Two values differ deliberately from the 2.0.0 app this was extracted from,
both verified on device:

- The bubble runs with no specular or ambient light, so it refracts only the
  backdrop instead of flashing whitish on press.
- The Light plate is fully opaque, like Dark and OLED, so page content never
  shows through sharply underneath the glass.

## Dependencies

- [Haze](https://github.com/chrisbanes/haze) `2.2.0` (`haze`, `haze-blur`,
  `haze-glass`) — the glass renderer. Its full refraction needs Android 13+;
  below that the library draws the same geometry as a painted bar.
- Jetpack Compose (BOM `2026.09.00`, Material3) — UI only.
- Minimum SDK 26, compile SDK 37.

Licensed under the [Apache License 2.0](LICENSE). The glass renderer,
[Haze](https://github.com/chrisbanes/haze), is Apache-2.0 as well.

## Agent skill

`skills/liquid-glass-nav/SKILL.md` instructs an AI coding agent how to add the
bars to an app: dependency, `LiquidGlassScaffold` wiring, custom-layout rules,
theming, glass toggle, haptics, and device verification.

The bubble geometry, drag physics, selection clamping, RTL mirroring and
TalkBack semantics have unit and instrumented tests. A demo app under `demo/`
exercises both styles, glass on/off and all three palettes.
