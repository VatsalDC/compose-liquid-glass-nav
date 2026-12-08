package io.github.vatsaldc.liquidglass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * One destination in a [LiquidGlassNavBar].
 *
 * @property label the text drawn under the glyph and used as the accessible
 *   name of the tab.
 * @property icon the outline glyph.
 * @property selectedIcon the filled glyph used by the native bar. The floating
 *   capsule tints its one glyph instead of swapping it, so it ignores this.
 */
@Immutable
data class LiquidGlassNavItem(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
)
