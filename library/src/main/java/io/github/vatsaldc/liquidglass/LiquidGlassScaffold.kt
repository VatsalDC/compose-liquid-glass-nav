package io.github.vatsaldc.liquidglass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.vatsaldc.liquidglass.internal.clampIndex

/**
 * A complete screen host: content plus a glass bottom bar, with the capture
 * wiring already correct.
 *
 * This is the recommended entry point. The content is registered as the bar's
 * backdrop and the bar floats over it, so the glass always has something real
 * to refract.
 *
 * ```
 * LiquidGlassScaffold(
 *     items = items,
 *     selectedIndex = selected,
 *     onSelect = { selected = it },
 * ) { index ->
 *     Screen(index)
 * }
 * ```
 *
 * Screens that scroll should add [LiquidGlassNavBarClearance] to their bottom
 * content padding so the last item can clear the floating bar.
 */
@Composable
fun LiquidGlassScaffold(
    items: List<LiquidGlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: LiquidGlassNavStyle = LiquidGlassNavStyle.Floating,
    glass: Boolean = true,
    colors: LiquidGlassNavColors = rememberLiquidGlassNavColors(),
    haptics: LiquidGlassHaptics = LiquidGlassHaptics.None,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    content: @Composable (index: Int) -> Unit,
) {
    val state = rememberLiquidGlassNavState()
    val selected = clampIndex(selectedIndex, items.size)
    val useGlass = glass && isLiquidGlassSupported

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (useGlass) {
                        Modifier.liquidGlassSource(state, style)
                    } else {
                        Modifier
                    },
                ),
        ) {
            content(selected)
        }

        LiquidGlassNavBar(
            items = items,
            selectedIndex = selected,
            onSelect = onSelect,
            state = state,
            modifier = Modifier.align(Alignment.BottomCenter),
            style = style,
            glass = glass,
            colors = colors,
            haptics = haptics,
            windowInsets = windowInsets,
        )
    }
}
