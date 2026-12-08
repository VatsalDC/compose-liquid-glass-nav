package io.github.vatsaldc.liquidglass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.glass.hazeGlass
import dev.chrisbanes.haze.hazeSource
import io.github.vatsaldc.liquidglass.internal.LiquidGlassMotion
import io.github.vatsaldc.liquidglass.internal.bubbleGlassStyle
import io.github.vatsaldc.liquidglass.internal.capsuleGlassStyle
import io.github.vatsaldc.liquidglass.internal.centerFor
import io.github.vatsaldc.liquidglass.internal.clampIndex
import io.github.vatsaldc.liquidglass.internal.targetFor
import io.github.vatsaldc.liquidglass.internal.toLogicalX
import io.github.vatsaldc.liquidglass.internal.toPhysicalLeft
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * The floating glass capsule.
 *
 * Geometry, motion and interaction match the bar this was extracted from:
 *
 *  - touch-down previews the destination, and the pill springs to the finger;
 *  - holding grows the pill and melts the painted pill into glass;
 *  - dragging hands the pill to the finger and commits the nearest destination
 *    on release, including outside the capsule;
 *  - an interrupted gesture springs back to the current tab;
 *  - the bubble refracts the page, the capsule and the glyphs underneath it.
 *
 * On Android 12 and below the refractive renderer is unavailable, so the bar
 * draws its shipped painted material instead. Same geometry, no invisible
 * bubble.
 */
@Composable
fun LiquidGlassFloatingNavBar(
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
    val primary = MaterialTheme.colorScheme.primary
    val dense = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    var dragging by remember { mutableStateOf(false) }
    var pressed by remember { mutableStateOf(false) }
    var pressedCenter by remember { mutableFloatStateOf(selected + 0.5f) }
    var bubbleTargetIndex by remember(selected) { mutableIntStateOf(selected) }
    var pillCenter by remember { mutableFloatStateOf(selected + 0.5f) }
    var navWidthPx by remember { mutableFloatStateOf(0f) }
    val pressProgress = remember { Animatable(0f) }

    val currentSelected by rememberUpdatedState(selected)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentHaptics by rememberUpdatedState(haptics)

    LaunchedEffect(selected) {
        bubbleTargetIndex = selected
    }

    LaunchedEffect(bubbleTargetIndex, dragging, pressed, pressedCenter) {
        if (dragging) return@LaunchedEffect
        animate(
            initialValue = pillCenter,
            targetValue = if (pressed) pressedCenter else bubbleTargetIndex + 0.5f,
            animationSpec = LiquidGlassMotion.smooth,
        ) { value, _ -> pillCenter = value }
    }

    LaunchedEffect(pressed) {
        pressProgress.animateTo(
            targetValue = if (pressed) 1f else 0f,
            animationSpec = LiquidGlassMotion.fast,
        )
    }

    val capsuleStyle = remember(colors.capsuleGlassAlpha) {
        capsuleGlassStyle(colors.capsuleGlassAlpha)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(windowInsets)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        val navShape = RoundedCornerShape(28.dp)

        Box(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .height(56.dp)
                .onSizeChanged { navWidthPx = it.width.toFloat() }
                .pointerInput(items.size, rtl) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val width = size.width.toFloat()
                        val itemWidth = width / items.size.toFloat()
                        var currentPosition = down.position
                        var dragStarted = false
                        var finished = false

                        pressed = true
                        pressedCenter = centerFor(
                            toLogicalX(down.position.x, width, rtl),
                            itemWidth,
                            items.lastIndex,
                        )

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                                ?: break
                            currentPosition = change.position

                            if (!dragStarted && change.positionChanged() &&
                                abs(change.position.x - down.position.x) >
                                viewConfiguration.touchSlop
                            ) {
                                dragStarted = true
                                pillCenter = centerFor(
                                    toLogicalX(currentPosition.x, width, rtl),
                                    itemWidth,
                                    items.lastIndex,
                                )
                                dragging = true
                            }

                            if (dragStarted) {
                                val newCenter = centerFor(
                                    toLogicalX(currentPosition.x, width, rtl),
                                    itemWidth,
                                    items.lastIndex,
                                )
                                val oldIndex = (pillCenter - 0.5f).roundToInt()
                                val newIndex = (newCenter - 0.5f).roundToInt()
                                if (newIndex != oldIndex) currentHaptics.thresholdCrossed()
                                pillCenter = newCenter
                                change.consume()
                            }

                            if (!change.pressed) {
                                finished = true
                                break
                            }
                        }

                        val target = targetFor(
                            toLogicalX(currentPosition.x, width, rtl),
                            itemWidth,
                            items.lastIndex,
                        )

                        if (dragStarted) {
                            bubbleTargetIndex =
                                if (finished) target else currentSelected
                            pressed = false
                            dragging = false
                            if (finished && target != currentSelected) {
                                currentOnSelect(target)
                            }
                        } else if (finished &&
                            currentPosition.x in 0f..width &&
                            currentPosition.y in 0f..size.height.toFloat()
                        ) {
                            bubbleTargetIndex = target
                            pressed = false
                            currentHaptics.destinationChanged()
                            if (target != currentSelected) currentOnSelect(target)
                        } else {
                            bubbleTargetIndex = currentSelected
                            pressed = false
                        }
                    }
                },
        ) {
            // The capsule and its wash are captured together when glass is on,
            // so the bubble refracts the bar where it overlaps it. This wrapper
            // must be sized explicitly: matchParentSize-only children measure
            // the source node to zero.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (useGlass) {
                            Modifier.hazeSource(state.stackState, zIndex = 1f)
                        } else {
                            Modifier
                        },
                    ),
            ) {
                if (useGlass) {
                    // 1. An opaque plate supplies the silhouette and contrast.
                    // 2. Glass over it refracts the page.
                    // 3. The wash gives the surface its top-light/bottom-shade.
                    Box(
                        Modifier
                            .matchParentSize()
                            .clip(navShape)
                            .background(colors.plate),
                    )
                    Box(
                        Modifier
                            .matchParentSize()
                            .hazeGlass(
                                // Page only. Never the stack: this node is inside
                                // the stack source, so sampling it would refract
                                // the plate underneath and flatten to black.
                                input = HazeInput.Sources(state.pageState),
                                style = capsuleStyle,
                            ),
                    )
                    Box(
                        Modifier
                            .matchParentSize()
                            .clip(navShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        colors.washTop,
                                        Color.Transparent,
                                        colors.washBottom,
                                    ),
                                ),
                            ),
                    )
                } else {
                    PaintedCapsule(Modifier.matchParentSize(), navShape)
                    Box(
                        Modifier
                            .matchParentSize()
                            .clip(navShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        colors.washTop,
                                        Color.Transparent,
                                        colors.washBottom,
                                    ),
                                ),
                            ),
                    )
                }
            }

            // Painted pill for the non-glass material. It is drawn behind the
            // glyphs, so it only ever has to move and grow — no refraction.
            if (!useGlass) {
                Canvas(Modifier.fillMaxSize()) {
                    val insetPx = 4.dp.toPx()
                    val progress = pressProgress.value
                    val center = pillCenter.coerceIn(0.5f, items.lastIndex + 0.5f)
                    val itemWidth = size.width / items.size
                    val pillWidth = ((itemWidth - insetPx * 2f) *
                        (0.98f + 0.34f * progress)).coerceAtLeast(1f)
                    val logicalLeft = center * itemWidth - pillWidth / 2f
                    val left = toPhysicalLeft(logicalLeft, size.width, pillWidth, rtl)
                    val pillHeight = (size.height - insetPx * 2f) *
                        (1f + 0.35f * progress)
                    val top = (size.height - pillHeight) / 2f
                    val corner = pillHeight / 2f
                    val fade = 1f - 0.45f * progress

                    drawRoundRect(
                        color = primary.copy(alpha = 0.10f * fade),
                        topLeft = Offset(left - 3.dp.toPx(), top - 3.dp.toPx()),
                        size = Size(pillWidth + 6.dp.toPx(), pillHeight + 6.dp.toPx()),
                        cornerRadius = CornerRadius(corner + 3.dp.toPx()),
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(
                                primary.copy(alpha = 0.26f * fade),
                                primary.copy(alpha = 0.12f * fade),
                            ),
                        ),
                        topLeft = Offset(left, top),
                        size = Size(pillWidth, pillHeight),
                        cornerRadius = CornerRadius(corner),
                    )
                    drawRoundRect(
                        color = primary.copy(alpha = 0.34f * (1f - 0.35f * progress)),
                        topLeft = Offset(left, top),
                        size = Size(pillWidth, pillHeight),
                        cornerRadius = CornerRadius(corner),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }

            // Glyphs. With glass they are captured into the stack so the bubble
            // refracts them too; without it they are just clipped so a long
            // label cannot bleed outside the capsule.
            Row(
                Modifier
                    .fillMaxSize()
                    .then(
                        if (useGlass) {
                            Modifier.hazeSource(state.stackState, zIndex = 2f)
                        } else {
                            Modifier
                        },
                    )
                    .clipToBounds()
                    .padding(horizontal = 3.dp, vertical = 4.dp),
            ) {
                items.forEachIndexed { index, item ->
                    val selectedTab = index == selected
                    val tint by animateColorAsState(
                        targetValue = if (selectedTab && !pressed) {
                            primary
                        } else {
                            colors.label
                        },
                        animationSpec = LiquidGlassMotion.color,
                        label = "navTint",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selectedTab && !pressed) 1.08f else 1f,
                        animationSpec = LiquidGlassMotion.fast,
                        label = "navScale",
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics(mergeDescendants = true) {
                                role = Role.Tab
                                this.selected = selectedTab
                                onClick(label = item.label) {
                                    if (!selectedTab) onSelect(index)
                                    true
                                }
                            },
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                },
                        )
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }

            // The bubble is drawn last, over the glyphs, so its backdrop holds
            // the capsule, the wash and the icons. It is painted at rest and
            // becomes glass only while the finger is on it: glass is expensive
            // and it is also an interaction cue.
            if (useGlass && navWidthPx > 0f) {
                val engaged = pressed || dragging
                val glassAmount by animateFloatAsState(
                    targetValue = if (engaged) 1f else 0f,
                    animationSpec = tween(160, easing = FastOutSlowInEasing),
                    label = "bubbleGlass",
                )

                val progress = pressProgress.value
                val center = pillCenter.coerceIn(0.5f, items.lastIndex + 0.5f)
                val itemWidthDp = with(dense) {
                    (navWidthPx / items.size).toDp()
                }
                val pillWidthDp = (itemWidthDp - 8.dp) * (0.98f + 0.46f * progress)
                val pillHeightDp = 48.dp * (1f + 0.50f * progress)
                val logicalLeftDp = itemWidthDp * center - pillWidthDp / 2f
                val pillLeftPx = with(dense) {
                    toPhysicalLeft(
                        logicalLeft = logicalLeftDp.toPx(),
                        width = navWidthPx,
                        pillWidth = pillWidthDp.toPx(),
                        rtl = rtl,
                    ).roundToInt()
                }

                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .offset { IntOffset(pillLeftPx, 0) }
                        .requiredSize(pillWidthDp, pillHeightDp),
                ) {
                    // The painted pill stays underneath while the glass blooms
                    // in over ~160ms, so the material swap is eased rather than
                    // snapped.
                    if (glassAmount < 1f) {
                        Box(
                            Modifier
                                .matchParentSize()
                                .graphicsLayer { alpha = 1f - glassAmount }
                                .drawWithCache {
                                    val brush = Brush.horizontalGradient(
                                        listOf(
                                            primary.copy(alpha = 0.26f),
                                            primary.copy(alpha = 0.12f),
                                        ),
                                    )
                                    onDrawBehind {
                                        drawRoundRect(
                                            brush = brush,
                                            cornerRadius = CornerRadius(size.height / 2f),
                                        )
                                        drawRoundRect(
                                            color = primary.copy(alpha = 0.34f),
                                            cornerRadius = CornerRadius(size.height / 2f),
                                            style = Stroke(width = 1.dp.toPx()),
                                        )
                                    }
                                },
                        )
                    }

                    if (glassAmount > 0f) {
                        // The glass alone does not occlude the page where the
                        // pill overhangs the capsule; without this backing plate
                        // the real content and its refracted copy are both
                        // visible. The plate hides the sharp one.
                        Box(
                            Modifier
                                .matchParentSize()
                                .graphicsLayer { alpha = glassAmount }
                                .drawWithCache {
                                    onDrawBehind {
                                        drawRoundRect(
                                            color = colors.plate,
                                            cornerRadius = CornerRadius(size.height / 2f),
                                        )
                                    }
                                },
                        )
                        Box(
                            Modifier
                                .matchParentSize()
                                .graphicsLayer { alpha = glassAmount }
                                .hazeGlass(
                                    input = HazeInput.Sources(state.stackState),
                                    style = bubbleGlassStyle,
                                    // The bloom overflows the layout bounds; a
                                    // layer clipped to those bounds would cut
                                    // its bottom edge off.
                                    expandLayerBounds = true,
                                ),
                        )
                    }
                }
            }
        }
    }
}

/**
 * The shipped painted capsule: opaque theme background, hairline accent border
 * and a soft top-left inner wash. Used when glass is off or unavailable.
 */
@Composable
private fun PaintedCapsule(modifier: Modifier, shape: Shape) {
    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.background, shape)
            .border(width = 1.dp, color = primary.copy(alpha = 0.38f), shape = shape),
    ) {
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.18f),
                            primary.copy(alpha = 0.04f),
                            Color.Transparent,
                        ),
                        center = Offset.Zero,
                    ),
                ),
        )
    }
}
