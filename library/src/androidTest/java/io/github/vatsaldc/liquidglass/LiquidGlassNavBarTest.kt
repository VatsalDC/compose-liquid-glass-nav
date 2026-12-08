package io.github.vatsaldc.liquidglass

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LiquidGlassNavBarTest {

    @get:Rule
    val rule = createComposeRule()

    private val four = listOf(
        LiquidGlassNavItem("Home", Icons.Filled.Home),
        LiquidGlassNavItem("Media", Icons.Filled.PlayArrow),
        LiquidGlassNavItem("Features", Icons.Filled.Star),
        LiquidGlassNavItem("Settings", Icons.Filled.Settings),
    )

    @Test
    fun tapping_a_tab_reports_its_index() {
        var selected by mutableIntStateOf(0)

        rule.setContent {
            MaterialTheme {
                LiquidGlassScaffold(
                    items = four,
                    selectedIndex = selected,
                    onSelect = { selected = it },
                    glass = false,
                ) { }
            }
        }

        rule.onNodeWithText("Media").performClick()

        rule.runOnIdle { assertEquals(1, selected) }
        rule.onNodeWithText("Media").assertIsSelected()
        rule.onNodeWithText("Home").assertIsDisplayed()
    }

    @Test
    fun stale_out_of_range_selection_does_not_break_the_bar() {
        rule.setContent {
            MaterialTheme {
                LiquidGlassScaffold(
                    items = four,
                    selectedIndex = 99,
                    onSelect = {},
                    glass = false,
                ) { }
            }
        }

        rule.onNodeWithText("Settings").assertIsSelected()
    }

    @Test
    fun one_destination_and_no_destinations_are_safe() {
        rule.setContent {
            MaterialTheme {
                LiquidGlassScaffold(
                    items = listOf(LiquidGlassNavItem("Home", Icons.Filled.Home)),
                    selectedIndex = 0,
                    onSelect = {},
                    glass = false,
                ) { }
            }
        }

        rule.onNodeWithText("Home").assertIsSelected()
        rule.waitForIdle()

        rule.setContent {
            MaterialTheme {
                LiquidGlassScaffold(
                    items = emptyList(),
                    selectedIndex = 0,
                    onSelect = {},
                    glass = false,
                ) { }
            }
        }

        rule.waitForIdle()
    }

    @Test
    fun glass_material_composes_on_the_test_device() {
        rule.setContent {
            MaterialTheme {
                LiquidGlassScaffold(
                    items = four,
                    selectedIndex = 0,
                    onSelect = {},
                    glass = true,
                ) { }
            }
        }

        rule.onNodeWithText("Home").assertIsSelected()
        rule.onNodeWithText("Features").assertIsDisplayed()
    }

    @Test
    fun native_style_reports_the_same_index() {
        var selected by mutableIntStateOf(0)

        rule.setContent {
            MaterialTheme {
                LiquidGlassScaffold(
                    items = four,
                    selectedIndex = selected,
                    onSelect = { selected = it },
                    style = LiquidGlassNavStyle.Native,
                    glass = false,
                ) { }
            }
        }

        rule.onNodeWithText("Features").performClick()

        rule.runOnIdle { assertEquals(2, selected) }
        rule.onNodeWithText("Features").assertIsSelected()
    }
}
