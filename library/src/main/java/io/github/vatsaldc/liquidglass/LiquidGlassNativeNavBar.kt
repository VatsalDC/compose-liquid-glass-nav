package io.github.vatsaldc.liquidglass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.glass.hazeGlass
import io.github.vatsaldc.liquidglass.internal.clampIndex
import io.github.vatsaldc.liquidglass.internal.nativeGlassStyle

private val NativeBarHeight = 68.dp

// The pill hugs the glyph only; the label below stays on the bar surface.
private val NativePillWidth = 48.dp
private val NativePillHeight = 30.dp

/**
 * The full-width, edge-to-edge native-style bar.
 *
 * The pill does not slide between tabs. The old one collapses and the new one
 * grows from its own centre, which is how stock Android switches tabs. The
 * active glyph fills bottom-to-top on the painted material; on glass it
 * crossfades, because a hard clip fights the lens.
 *
 * With [glass] on, an opaque plate and a refracting layer are drawn behind the
 * content, including the navigation inset. Below Android 13 the bar draws the
 * painted surface instead, so it is never an invisible strip.
 */
@Composable
fun LiquidGlassNativeNavBar(
    items: List<LiquidGlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    state: LiquidGlassNavState,
    modifier: Modifier = Modifier,
    glass: Boolean = true,
    colors: LiquidGlassNavColors = rememberLiquidGlassNavColors(),
    haptics: LiquidGlassHaptics = LiquidGlassHaptics.None,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
) {
    if (items.isEmpty()) return

    val useGlass = glass && isLiquidGlassSupported
    val selected = clampIndex(selectedIndex, items.size)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentHaptics by rememberUpdatedState(haptics)
    val nativeStyle = remember(colors.nativeGlassAlpha) {
        nativeGlassStyle(colors.nativeGlassAlpha)
    }
    val selectedTint = colors.nativeSelectedTint

    Box(modifier = modifier.fillMaxWidth()) {
        if (useGlass) {
            // Smoked body + refracting glass, covering the navigation inset as
            // well as the 68dp content strip.
            Box(
                Modifier
                    .matchParentSize()
                    .background(colors.plate),
            )
            Box(
                Modifier
                    .matchParentSize()
                    .hazeGlass(
                        input = HazeInput.Sources(state.pageState),
                        style = nativeStyle,
                    ),
            )
        } else {
            Box(
                Modifier
                    .matchParentSize()
                    .background(MaterialTheme.colorScheme.surface),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(windowInsets),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(NativeBarHeight),
            ) {
                // Every tab owns its pill, so it expands in place instead of
                // travelling across the bar.
                Row(Modifier.fillMaxWidth().fillMaxHeight()) {
                    items.forEachIndexed { index, _ ->
                        val active = index == selected
                        val grow = remember {
                            Animatable(if (active) 1f else 0f)
                        }
                        LaunchedEffect(active) {
                            if (active) {
                                grow.snapTo(0f)
                                grow.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(
                                        durationMillis = 240,
                                        easing = FastOutSlowInEasing,
                                    ),
                                )
                            } else {
                                grow.animateTo(
                                    targetValue = 0f,
                                    animationSpec = tween(
                                        durationMillis = 140,
                                        easing = FastOutSlowInEasing,
                                    ),
                                )
                            }
                        }

                        // Centre the pill on the glyph row, not on the whole
                        // tab (icon + label), so the label stays on the surface.
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(bottom = 18.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(
                                        width = NativePillWidth,
                                        height = NativePillHeight,
                                    )
                                    .graphicsLayer {
                                        val scale = 0.6f + 0.4f * grow.value
                                        scaleX = scale
                                        scaleY = scale
                                        alpha = grow.value
                                    }
                                    .background(
                                        colors.pillFill,
                                        RoundedCornerShape(NativePillHeight / 2),
                                    ),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEachIndexed { index, item ->
                        val active = index == selected
                        // Mirrors the pill's animation, so the glyph fills
                        // exactly as the pill grows.
                        val grow = remember {
                            Animatable(if (active) 1f else 0f)
                        }
                        LaunchedEffect(active) {
                            if (active) {
                                grow.snapTo(0f)
                                grow.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(
                                        durationMillis = 240,
                                        easing = FastOutSlowInEasing,
                                    ),
                                )
                            } else {
                                grow.animateTo(
                                    targetValue = 0f,
                                    animationSpec = tween(
                                        durationMillis = 140,
                                        easing = FastOutSlowInEasing,
                                    ),
                                )
                            }
                        }

                        val iconTint by animateColorAsState(
                            targetValue = if (active) selectedTint else colors.glyph,
                            animationSpec = tween(durationMillis = 180),
                            label = "nativeTabTint",
                        )
                        val labelTint by animateColorAsState(
                            targetValue = if (active) selectedTint else colors.label,
                            animationSpec = tween(durationMillis = 180),
                            label = "nativeTabLabelTint",
                        )
                        val interaction = remember { MutableInteractionSource() }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .selectable(
                                    selected = active,
                                    interactionSource = interaction,
                                    indication = null,
                                    role = Role.Tab,
                                    onClick = {
                                        // Only a real change is voiced; tapping
                                        // the current tab stays quiet.
                                        if (!active) {
                                            currentHaptics.destinationChanged()
                                            currentOnSelect(index)
                                        }
                                    },
                                ),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier.size(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .graphicsLayer { alpha = 1f - grow.value },
                                )
                                Icon(
                                    imageVector = item.selectedIcon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .graphicsLayer { alpha = grow.value }
                                        .then(
                                            if (useGlass) {
                                                Modifier
                                            } else {
                                                Modifier
                                                    .drawWithContent {
                                                        val progress = grow.value
                                                        if (progress <= 0.01f) {
                                                            return@drawWithContent
                                                        }
                                                        if (progress >= 0.99f) {
                                                            this@drawWithContent
                                                                .drawContent()
                                                            return@drawWithContent
                                                        }
                                                        // Reveal from the bottom
                                                        // of the glyph up.
                                                        val reveal =
                                                            size.height * progress
                                                        clipRect(
                                                            0f,
                                                            size.height - reveal,
                                                            size.width,
                                                            size.height,
                                                        ) {
                                                            this@drawWithContent
                                                                .drawContent()
                                                        }
                                                    }
                                            },
                                        ),
                                )
                            }
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (active) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Medium
                                },
                                color = labelTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
