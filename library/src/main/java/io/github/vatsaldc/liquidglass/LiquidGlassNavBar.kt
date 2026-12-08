package io.github.vatsaldc.liquidglass

import android.os.Build
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Bottom scroll clearance for content that passes under the floating bar.
 *
 * Add this to a list's bottom content padding so the last row can scroll clear
 * of the capsule.
 */
val LiquidGlassNavBarClearance: Dp = 112.dp

/**
 * True when this device can render the refractive glass material.
 *
 * Haze's full glass renderer needs `RuntimeShader`, which is Android 13
 * (API 33) and newer. Below that the bars draw their painted material instead —
 * same geometry, motion and accessibility, just no refraction. That is a
 * deliberate fallback: a transparent glass bubble on an unsupported renderer
 * would be invisible.
 */
val isLiquidGlassSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/**
 * Draws a bottom navigation bar.
 *
 * Prefer [LiquidGlassScaffold] unless you own the layout: it wires the content
 * capture the glass needs, which is the one thing that is easy to get wrong.
 * If you do own the layout, apply [liquidGlassSource] to the content and place
 * this bar after it in z order.
 *
 * @param items destinations, left-to-right in LTR and right-to-left in RTL.
 * @param selectedIndex the active index. Out-of-range values are clamped.
 * @param onSelect called with the new index. The current tab is never reported.
 * @param state capture state. Kept stable across recompositions.
 * @param glass set false to force the painted material, for example behind a
 *   "reduce transparency" preference.
 */
@Composable
fun LiquidGlassNavBar(
    items: List<LiquidGlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    state: LiquidGlassNavState,
    modifier: Modifier = Modifier,
    style: LiquidGlassNavStyle = LiquidGlassNavStyle.Floating,
    glass: Boolean = true,
    colors: LiquidGlassNavColors = rememberLiquidGlassNavColors(),
    haptics: LiquidGlassHaptics = LiquidGlassHaptics.None,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
) {
    when (style) {
        LiquidGlassNavStyle.Floating -> LiquidGlassFloatingNavBar(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            state = state,
            modifier = modifier,
            glass = glass,
            colors = colors,
            haptics = haptics,
            windowInsets = windowInsets,
        )

        LiquidGlassNavStyle.Native -> LiquidGlassNativeNavBar(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            state = state,
            modifier = modifier,
            glass = glass,
            colors = colors,
            haptics = haptics,
            windowInsets = windowInsets,
        )
    }
}
