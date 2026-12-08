package io.github.vatsaldc.liquidglass

import androidx.compose.ui.graphics.Color
import io.github.vatsaldc.liquidglass.internal.centerFor
import io.github.vatsaldc.liquidglass.internal.clampIndex
import io.github.vatsaldc.liquidglass.internal.targetFor
import io.github.vatsaldc.liquidglass.internal.toLogicalX
import io.github.vatsaldc.liquidglass.internal.toPhysicalLeft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The pill maths is the part that silently breaks in RTL, with one item, or
 * when a host passes a stale selection. These pin it down.
 */
class NavGeometryTest {

    private val width = 320f
    private val itemCount = 4
    private val itemWidth = width / itemCount
    private val lastIndex = itemCount - 1

    @Test
    fun `centre sits on the middle of the first and last item`() {
        assertEquals(0.5f, centerFor(0f, itemWidth, lastIndex), 0.0001f)
        assertEquals(0.5f, centerFor(itemWidth / 2f, itemWidth, lastIndex), 0.0001f)
        assertEquals(2.5f, centerFor(itemWidth * 2.5f, itemWidth, lastIndex), 0.0001f)
        assertEquals(3.5f, centerFor(width, itemWidth, lastIndex), 0.0001f)
    }

    @Test
    fun `centre clamps instead of following the finger outside the bar`() {
        assertEquals(0.5f, centerFor(-500f, itemWidth, lastIndex), 0.0001f)
        assertEquals(3.5f, centerFor(width + 500f, itemWidth, lastIndex), 0.0001f)
    }

    @Test
    fun `target clamps to a real destination`() {
        assertEquals(0, targetFor(-40f, itemWidth, lastIndex))
        assertEquals(0, targetFor(0f, itemWidth, lastIndex))
        assertEquals(1, targetFor(itemWidth * 1.01f, itemWidth, lastIndex))
        assertEquals(lastIndex, targetFor(width, itemWidth, lastIndex))
        assertEquals(lastIndex, targetFor(width + 40f, itemWidth, lastIndex))
    }

    @Test
    fun `degenerate sizes never divide by zero`() {
        assertEquals(0.5f, centerFor(120f, 0f, lastIndex), 0.0001f)
        assertEquals(0, targetFor(120f, 0f, lastIndex))
        assertEquals(0.5f, centerFor(120f, itemWidth, -1), 0.0001f)
        assertEquals(0, targetFor(120f, itemWidth, -1))
    }

    @Test
    fun `rtl mirrors the pointer into logical space`() {
        assertEquals(40f, toLogicalX(280f, width, rtl = true), 0.0001f)
        assertEquals(40f, toLogicalX(40f, width, rtl = false), 0.0001f)
    }

    @Test
    fun `rtl mirrors the pill back to the same visual centre`() {
        val pillWidth = 80f
        val logicalCentre = 0.5f * itemWidth
        val logicalLeft = logicalCentre - pillWidth / 2f

        val physicalLeft = toPhysicalLeft(
            logicalLeft = logicalLeft,
            width = width,
            pillWidth = pillWidth,
            rtl = true,
        )
        val physicalCentre = physicalLeft + pillWidth / 2f

        assertEquals(width - logicalCentre, physicalCentre, 0.0001f)
    }

    @Test
    fun `single item keeps the pill centred`() {
        assertEquals(0.5f, centerFor(24f, width, 0), 0.0001f)
        assertEquals(0, targetFor(width, width, 0))
    }

    @Test
    fun `selection is clamped for hosts with stale state`() {
        assertEquals(0, clampIndex(-1, 4))
        assertEquals(0, clampIndex(0, 4))
        assertEquals(3, clampIndex(3, 4))
        assertEquals(3, clampIndex(99, 4))
        assertEquals(0, clampIndex(5, 0))
    }

    @Test
    fun `appearance follows the rendered background, not a guess`() {
        assertEquals(
            LiquidGlassNavAppearance.Dark,
            resolveLiquidGlassAppearance(Color(0xFF0B0F14), systemDark = false),
        )
        assertEquals(
            LiquidGlassNavAppearance.Oled,
            resolveLiquidGlassAppearance(Color.Black, systemDark = false),
        )
        assertEquals(
            LiquidGlassNavAppearance.Light,
            resolveLiquidGlassAppearance(Color.White, systemDark = true),
        )
        assertEquals(
            LiquidGlassNavAppearance.Dark,
            resolveLiquidGlassAppearance(Color(0x800B0F14), systemDark = true),
        )
        assertEquals(
            LiquidGlassNavAppearance.Light,
            resolveLiquidGlassAppearance(Color(0x800B0F14), systemDark = false),
        )
    }

    @Test
    fun `dark palette keeps the measured values`() {
        val colors = buildLiquidGlassNavColors(
            appearance = LiquidGlassNavAppearance.Dark,
            primary = Color(0xFF6EE7B7),
            onSecondaryContainer = Color.White,
        )

        assertEquals(Color(0xFF0B0F14), colors.plate)
        assertEquals(0.55f, colors.capsuleGlassAlpha, 0.0001f)
        assertEquals(0.45f, colors.nativeGlassAlpha, 0.0001f)
        assertFalse(colors.lightSurface)
        assertFalse(colors.oled)
        // Compose packs sRGB alpha into 8 bits, so compare at 1/255 precision.
        assertEquals(0.18f, colors.pillFill.alpha, 1f / 255f)
    }

    @Test
    fun `oled palette lifts the plate off pure black`() {
        val colors = buildLiquidGlassNavColors(
            appearance = LiquidGlassNavAppearance.Oled,
            primary = Color(0xFF6EE7B7),
            onSecondaryContainer = Color.White,
        )

        assertEquals(Color(0xFF0E1512), colors.plate)
        assertTrue(colors.oled)
        assertFalse(colors.lightSurface)
        assertTrue(relativeLuminance(colors.plate) > 0f)
    }

    @Test
    fun `light palette uses dark ink and a frost`() {
        val colors = buildLiquidGlassNavColors(
            appearance = LiquidGlassNavAppearance.Light,
            primary = Color(0xFF006B5B),
            onSecondaryContainer = Color(0xFF00382F),
        )

        assertTrue(colors.lightSurface)
        assertFalse(colors.oled)
        assertEquals(1f, colors.plate.alpha, 1f / 255f)
        assertEquals(Color(0xFFEFF3F1), colors.plate.copy(alpha = 1f))
        assertEquals(Color(0xFF1A2420), colors.label)
        assertEquals(Color(0xFF006B5B), colors.nativeSelectedTint)
    }
}
