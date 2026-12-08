package io.github.vatsaldc.liquidglass

/** Which bottom bar to draw. Both share [LiquidGlassNavItem] and [LiquidGlassNavColors]. */
enum class LiquidGlassNavStyle {
    /** The floating 320dp capsule with an iOS-style bubble. */
    Floating,

    /** A full-width, edge-to-edge native-style bar with a per-tab pill. */
    Native,
}
