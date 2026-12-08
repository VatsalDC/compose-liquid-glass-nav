package io.github.vatsaldc.liquidglass.internal

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.glass.GlassOptics
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.RefractionProfile

/**
 * The capsule's material: an edge-refracting lens over the opaque plate drawn
 * by the bar.
 *
 * Two rules from the device tuning are worth keeping:
 *
 *  1. Darkness must come from an opaque plate **under** the glass, never from a
 *     tint or `backgroundColor` inside the style. Those are composited behind
 *     the captured content, so they only shift the hue of what the glass shows.
 *  2. [GlassStyle] `alpha` scales how much of the bright refracted page
 *     survives. Lower is darker; it is not an opacity dial.
 */
internal fun capsuleGlassStyle(alpha: Float): GlassStyle = GlassStyle.clear.then {
    shape(RoundedCornerShape(percent = 50))
    optics(
        GlassOptics.clear.copy(
            // The edge band must match the 56dp surface. At 0.14 the height
            // fraction resolved to ~8dp, smaller than the 14dp band, and the
            // two cancelled out, so no refraction was visible at all.
            refractionProfile = RefractionProfile.Edge(20.dp),
            refractionStrength = 0.92f,
            refractionDisplacement = 18.dp,
            refractionHeightFraction = 0.34f,
            refractionFoldStrength = 0f,
            refractionDetailIntensity = 0f,
            blurRadius = OpticalSizeValue.Fixed(0.dp),
            // Deeper than the bubble so the bar sits darker than the bubble.
            depth = OpticalSizeValue.Fixed(0.85f),
        ),
    )
    // No tint, no rim, no border: the darkness is the plate plus depth.
    tint(Color.Transparent)
    backgroundColor(Color.Transparent)
    rimHighlight(intensity = 0f, width = 0.dp, sides = 0f)
    alpha(alpha)
    specularIntensity(0f)
    edgeShadow(Color.Transparent)
    edgeOutline(Color.Transparent, 0.dp)
    ambientResponse(0f)
    edgeSoftness(0.dp)
}

/**
 * The bubble: pure refraction, no added light.
 *
 * `RefractionProfile.Surface` bends the whole surface like a water droplet.
 * `Edge` only bends a rim band and leaves the centre flat, which made the bubble
 * show the capsule straight through.
 *
 * Deliberate divergence from the 2.0.0 app this was extracted from (which runs
 * `specularIntensity = 0.18` and `ambientResponse = 0.06`): those two light
 * terms paint white over the lens, which reads as the bubble flashing whitish
 * on press — badly exaggerated by emulator GPUs. Zeroing them leaves only the
 * bent backdrop, so the bubble tints exactly what it covers and nothing more.
 */
internal val bubbleGlassStyle: GlassStyle = GlassStyle {
    shape(RoundedCornerShape(percent = 50))
    optics(
        GlassOptics.clear.copy(
            refractionProfile = RefractionProfile.Surface,
            refractionStrength = 0.70f,
            refractionDisplacement = 12.dp,
            refractionHeightFraction = 0.35f,
            refractionFoldStrength = 0f,
            refractionDetailIntensity = 0f,
            blurRadius = OpticalSizeValue.Fixed(0.dp),
            depth = OpticalSizeValue.Fixed(0f),
        ),
    )
    tint(Color.Transparent)
    backgroundColor(Color.Transparent)
    // Transparent, like the app: a white fallback would read as a whitish
    // flash when the bubble blooms on press.
    fallbackColor(Color.Transparent)
    // No light terms: no specular, no ambient lift, no rim, no shadow, no
    // border. The lens only refracts.
    specularIntensity(0f)
    rimHighlight(intensity = 0f, width = 0.dp, sides = 0f)
    edgeShadow(Color.Transparent)
    edgeOutline(Color.Transparent, 0.dp)
    ambientResponse(0f)
    edgeSoftness(0.dp)
}

/**
 * Liquid glass for the full-width native bar.
 *
 * The node's measured height includes the navigation inset, so the height
 * fraction is taken against the taller box. Too high a fraction drags a bright
 * strip of page across the top and makes the whole bar read olive.
 */
internal fun nativeGlassStyle(alpha: Float): GlassStyle = GlassStyle.clear.then {
    shape(RoundedCornerShape(0.dp))
    optics(
        GlassOptics.clear.copy(
            refractionProfile = RefractionProfile.Edge(20.dp),
            refractionStrength = 0.92f,
            refractionDisplacement = 18.dp,
            refractionHeightFraction = 0.15f,
            refractionFoldStrength = 0f,
            refractionDetailIntensity = 0f,
            blurRadius = OpticalSizeValue.Fixed(0.dp),
            depth = OpticalSizeValue.Fixed(0.85f),
        ),
    )
    tint(Color.Transparent)
    rimHighlight(intensity = 0f, width = 0.dp, sides = 0f)
    backgroundColor(Color.Transparent)
    // The bar covers far more area than the capsule, so it needs less of the
    // bright page bled in.
    alpha(alpha)
    specularIntensity(0f)
    edgeShadow(Color.Transparent)
    edgeOutline(Color.Transparent, 0.dp)
    ambientResponse(0f)
    edgeSoftness(0.dp)
}
