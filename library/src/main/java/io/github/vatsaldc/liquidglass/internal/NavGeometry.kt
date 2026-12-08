package io.github.vatsaldc.liquidglass.internal

/**
 * Pill maths shared by both bars.
 *
 * All horizontal positions are **logical**: 0 is the first item. In RTL the row
 * draws that item at the right, so [toLogicalX] and [toPhysicalLeft] mirror the
 * coordinate space. Keeping the maths logical is what makes the bubble, the
 * drag target and the painted pill agree in both directions.
 */

internal fun clampIndex(index: Int, size: Int): Int =
    if (size <= 0) 0 else index.coerceIn(0, size - 1)

/** Continuous pill centre, clamped to the first and last half-item. */
internal fun centerFor(x: Float, itemWidth: Float, lastIndex: Int): Float {
    if (lastIndex < 0 || itemWidth <= 0f) return 0.5f
    return (x / itemWidth).coerceIn(0.5f, lastIndex + 0.5f)
}

/** Discrete destination under [x], clamped to a real index. */
internal fun targetFor(x: Float, itemWidth: Float, lastIndex: Int): Int {
    if (lastIndex < 0 || itemWidth <= 0f) return 0
    return (x / itemWidth).toInt().coerceIn(0, lastIndex)
}

/** Mirror a physical x into logical (LTR) space when the row is RTL. */
internal fun toLogicalX(x: Float, width: Float, rtl: Boolean): Float =
    if (rtl) width - x else x

/** Mirror a logical left edge back into physical space when the row is RTL. */
internal fun toPhysicalLeft(
    logicalLeft: Float,
    width: Float,
    pillWidth: Float,
    rtl: Boolean,
): Float = if (rtl) width - logicalLeft - pillWidth else logicalLeft
