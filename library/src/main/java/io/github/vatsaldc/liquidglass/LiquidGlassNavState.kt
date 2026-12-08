package io.github.vatsaldc.liquidglass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

/**
 * Capture state shared by the glass bars and the content behind them.
 *
 * The floating capsule needs two layers:
 *
 *  - the page, so the capsule can refract it; and
 *  - the finished capsule plus glyphs, so the bubble can refract the bar where
 *    it overlaps it and the page where it overhangs.
 *
 * [LiquidGlassScaffold] creates and wires this for you. Use this class directly
 * only when you own the layout.
 */
@Stable
class LiquidGlassNavState internal constructor(
    internal val pageState: HazeState,
    internal val stackState: HazeState,
)

/** Creates the capture state. Remembered across recompositions. */
@Composable
fun rememberLiquidGlassNavState(): LiquidGlassNavState {
    val page = remember { HazeState() }
    val stack = remember { HazeState() }

    return remember(page, stack) {
        LiquidGlassNavState(pageState = page, stackState = stack)
    }
}

/**
 * Registers the content behind the bar as the glass backdrop.
 *
 * Apply this to the screen content, which must be drawn before the bar in z
 * order:
 *
 * ```
 * Box {
 *     Box(Modifier.fillMaxSize().liquidGlassSource(state)) { Screen() }
 *     LiquidGlassNavBar(..., state = state, modifier = Modifier.align(BottomCenter))
 * }
 * ```
 *
 * [LiquidGlassNavStyle.Native] needs one capture; [LiquidGlassNavStyle.Floating]
 * needs two.
 */
fun Modifier.liquidGlassSource(
    state: LiquidGlassNavState,
    style: LiquidGlassNavStyle = LiquidGlassNavStyle.Floating,
): Modifier = when (style) {
    LiquidGlassNavStyle.Floating -> hazeSource(state.pageState).hazeSource(state.stackState)
    LiquidGlassNavStyle.Native -> hazeSource(state.pageState)
}
