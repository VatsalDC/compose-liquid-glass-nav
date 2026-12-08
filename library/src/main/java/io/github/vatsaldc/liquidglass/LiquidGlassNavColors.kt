package io.github.vatsaldc.liquidglass

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import kotlin.math.pow

/**
 * How [rememberLiquidGlassNavColors] picks a palette.
 *
 * [Auto] reads the rendered `MaterialTheme.colorScheme.background`: a near-black
 * background is treated as OLED, a light one as light, everything else as dark.
 * A translucent background falls back to the system appearance.
 */
enum class LiquidGlassNavAppearance {
    Auto,
    Dark,
    Light,
    Oled,
}

/**
 * Theme-adaptive colours for both glass bars.
 *
 * The defaults are the values the component was designed against, so Dark and
 * OLED keep the exact shipped look. Light is a bright frost with dark ink; OLED
 * lifts the plate slightly off pure black so the bar keeps a silhouette.
 *
 * Every value is a plain `Color`, so an app can override the whole palette
 * without touching the bar internals.
 */
@Immutable
data class LiquidGlassNavColors(
    /** Opaque plate drawn beneath the glass. It supplies the silhouette. */
    val plate: Color,
    /** Vertical sheen over the plate. */
    val washTop: Color,
    val washBottom: Color,
    /** Ink for unselected labels. */
    val label: Color,
    /** Ink for unselected glyphs. */
    val glyph: Color,
    /** Fill behind the active tab on the native bar. */
    val pillFill: Color,
    /** Accent for the selected tab on the floating capsule. */
    val floatingSelectedTint: Color,
    /** Accent for the selected tab on the native bar. */
    val nativeSelectedTint: Color,
    /**
     * Glass opacity for the floating capsule.
     *
     * This is not a bar-transparency dial. It scales how much of the bright,
     * refracted page survives the dark plate: higher means the refraction reads
     * more strongly.
     */
    val capsuleGlassAlpha: Float,
    /** Glass opacity for the full-width native bar. */
    val nativeGlassAlpha: Float,
    /** True on a light page, where the bars need dark ink. */
    val lightSurface: Boolean,
    /** True on a pure-black page, where the plate is lifted off the background. */
    val oled: Boolean,
)

/**
 * Resolves the palette for the current theme.
 *
 * Pass [appearance] to force a look, for example when an app has its own
 * light/OLED switch that is independent of `MaterialTheme`.
 */
@Composable
fun rememberLiquidGlassNavColors(
    appearance: LiquidGlassNavAppearance = LiquidGlassNavAppearance.Auto,
): LiquidGlassNavColors {
    val scheme = MaterialTheme.colorScheme
    val systemDark = isSystemInDarkTheme()

    return remember(scheme, systemDark, appearance) {
        val resolved = if (appearance == LiquidGlassNavAppearance.Auto) {
            resolveLiquidGlassAppearance(scheme.background, systemDark)
        } else {
            appearance
        }
        buildLiquidGlassNavColors(
            appearance = resolved,
            primary = scheme.primary,
            onSecondaryContainer = scheme.onSecondaryContainer,
        )
    }
}

/** The pure part of [rememberLiquidGlassNavColors], kept testable. */
internal fun resolveLiquidGlassAppearance(
    background: Color,
    systemDark: Boolean,
): LiquidGlassNavAppearance {
    if (background.alpha < 0.999f) {
        return if (systemDark) {
            LiquidGlassNavAppearance.Dark
        } else {
            LiquidGlassNavAppearance.Light
        }
    }

    val luminance = relativeLuminance(background)
    return when {
        luminance <= 0.001f -> LiquidGlassNavAppearance.Oled
        luminance >= 0.5f -> LiquidGlassNavAppearance.Light
        else -> LiquidGlassNavAppearance.Dark
    }
}

/** WCAG relative luminance. Uses the sRGB channels, so it needs no Android. */
internal fun relativeLuminance(color: Color): Float {
    fun linear(channel: Float): Float =
        if (channel <= 0.04045f) {
            channel / 12.92f
        } else {
            ((channel + 0.055f) / 1.055f).pow(2.4f)
        }

    return 0.2126f * linear(color.red) +
        0.7152f * linear(color.green) +
        0.0722f * linear(color.blue)
}

internal fun buildLiquidGlassNavColors(
    appearance: LiquidGlassNavAppearance,
    primary: Color,
    onSecondaryContainer: Color,
): LiquidGlassNavColors = when (appearance) {
    // OLED paints the page pure black, so a black plate would disappear.
    // The plate is lifted a hair and the glass keeps full translucency.
    LiquidGlassNavAppearance.Oled -> LiquidGlassNavColors(
        plate = Color(0xFF0E1512),
        washTop = Color.White.copy(alpha = 0.06f),
        washBottom = Color.Black.copy(alpha = 0.10f),
        label = Color(0xFFE8E8E8),
        glyph = Color(0xFFE8E8E8),
        pillFill = primary.copy(alpha = 0.20f),
        floatingSelectedTint = primary,
        nativeSelectedTint = onSecondaryContainer,
        capsuleGlassAlpha = 0.55f,
        nativeGlassAlpha = 0.45f,
        lightSurface = false,
        oled = true,
    )

    // Light: a bright frost with dark ink, tuned a touch below white so the
    // bar still separates from a near-white page. The plate stays fully
    // opaque, like dark/OLED: the glass above it supplies the translucency,
    // so page content never shows through sharply underneath.
    LiquidGlassNavAppearance.Light -> LiquidGlassNavColors(
        plate = Color(0xFFEFF3F1),
        washTop = Color.White.copy(alpha = 0.45f),
        washBottom = Color.Black.copy(alpha = 0.06f),
        label = Color(0xFF1A2420),
        glyph = Color(0xFF1A2420),
        pillFill = primary.copy(alpha = 0.16f),
        floatingSelectedTint = primary,
        nativeSelectedTint = primary,
        capsuleGlassAlpha = 0.30f,
        nativeGlassAlpha = 0.20f,
        lightSurface = true,
        oled = false,
    )

    // Dark is the original hand-tuned recipe. Keep these values exactly: this
    // is the appearance the glass was designed and measured against.
    LiquidGlassNavAppearance.Dark,
    LiquidGlassNavAppearance.Auto,
    -> LiquidGlassNavColors(
        plate = Color(0xFF0B0F14),
        washTop = Color.White.copy(alpha = 0.10f),
        washBottom = Color.Black.copy(alpha = 0.06f),
        label = Color(0xFFE8E8E8),
        glyph = Color(0xFFE8E8E8),
        pillFill = primary.copy(alpha = 0.18f),
        floatingSelectedTint = primary,
        nativeSelectedTint = onSecondaryContainer,
        capsuleGlassAlpha = 0.55f,
        nativeGlassAlpha = 0.45f,
        lightSurface = false,
        oled = false,
    )
}
