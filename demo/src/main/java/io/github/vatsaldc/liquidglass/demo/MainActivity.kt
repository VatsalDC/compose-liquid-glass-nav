package io.github.vatsaldc.liquidglass.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.vatsaldc.liquidglass.LiquidGlassNavBarClearance
import io.github.vatsaldc.liquidglass.LiquidGlassNavItem
import io.github.vatsaldc.liquidglass.LiquidGlassNavStyle
import io.github.vatsaldc.liquidglass.LiquidGlassScaffold
import io.github.vatsaldc.liquidglass.isLiquidGlassSupported
import io.github.vatsaldc.liquidglass.rememberLiquidGlassNavColors
import io.github.vatsaldc.liquidglass.rememberSystemLiquidGlassHaptics

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Demo() }
    }
}

private val Mint = Color(0xFF6EE7B7)

private enum class DemoTheme(val label: String) {
    Dark("dark"),
    Oled("oled"),
    Light("light"),
}

// Matches the 2.0.0 app theme the bars were tuned against: dark pages sit on
// 0xFF080B0A, OLED on pure black, light on 0xFFF2F7F4.
private fun schemeFor(theme: DemoTheme): ColorScheme = when (theme) {
    DemoTheme.Dark -> darkColorScheme(
        primary = Mint,
        background = Color(0xFF080B0A),
        surface = Color(0xFF080B0A),
        onSecondaryContainer = Color(0xFFDCE9E3),
    )

    DemoTheme.Oled -> darkColorScheme(
        primary = Mint,
        background = Color.Black,
        surface = Color.Black,
        onSecondaryContainer = Color(0xFFDCE9E3),
    )

    DemoTheme.Light -> lightColorScheme(
        primary = Color(0xFF087A5C),
        background = Color(0xFFF2F7F4),
        surface = Color(0xFFF2F7F4),
        onSecondaryContainer = Color(0xFF141A22),
    )
}

private fun demoItems(): List<LiquidGlassNavItem> = listOf(
    LiquidGlassNavItem(
        label = "Home",
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Filled.Home,
    ),
    LiquidGlassNavItem(
        label = "Media",
        icon = Icons.Outlined.PlayCircle,
        selectedIcon = Icons.Filled.PlayCircle,
    ),
    LiquidGlassNavItem(
        label = "Devices",
        icon = Icons.Outlined.Devices,
        selectedIcon = Icons.Filled.Devices,
    ),
    LiquidGlassNavItem(
        label = "Settings",
        icon = Icons.Outlined.Settings,
        selectedIcon = Icons.Filled.Settings,
    ),
)

@Composable
private fun Demo() {
    var selected by remember { mutableIntStateOf(0) }
    var style by remember { mutableStateOf(LiquidGlassNavStyle.Floating) }
    var glass by remember { mutableStateOf(true) }
    var theme by remember { mutableStateOf(DemoTheme.Dark) }

    val items = remember { demoItems() }

    val scheme = schemeFor(theme)
    val haptics = rememberSystemLiquidGlassHaptics()

    MaterialTheme(colorScheme = scheme) {
        Box(Modifier.fillMaxSize().background(scheme.background)) {
            LiquidGlassScaffold(
                items = items,
                selectedIndex = selected,
                onSelect = { selected = it },
                style = style,
                glass = glass,
                colors = rememberLiquidGlassNavColors(),
                haptics = haptics,
            ) { index ->
                DemoPage(
                    title = items.getOrNull(index)?.label ?: "",
                    scheme = scheme,
                )
            }

            DemoControls(
                style = style,
                onStyle = { style = it },
                glass = glass,
                onGlass = { glass = it },
                theme = theme,
                onTheme = { theme = it },
                status = buildString {
                    append(items.getOrNull(selected)?.label ?: "")
                    append(" · ")
                    append(if (isLiquidGlassSupported) "live glass" else "painted fallback")
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 34.dp),
            )
        }
    }
}

@Composable
private fun DemoPage(title: String, scheme: ColorScheme) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 250.dp,
            bottom = LiquidGlassNavBarClearance + 40.dp,
            start = 16.dp,
            end = 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = "$title page",
                color = scheme.onBackground,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        items(count = 40) { i ->
            DemoRow(i)
        }
    }
}

@Composable
private fun DemoRow(index: Int) {
    val hue = ((index + 1) * 41) % 360
    Box(
        Modifier
            .fillMaxWidth()
            .height(84.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.hsv(hue.toFloat(), 0.60f, 0.72f),
                        Color.hsv(((hue + 45) % 360).toFloat(), 0.65f, 0.42f),
                    ),
                ),
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            var x = -size.height
            while (x < size.width) {
                drawLine(
                    color = Color.White.copy(alpha = 0.26f),
                    start = Offset(x, size.height),
                    end = Offset(x + size.height, 0f),
                    strokeWidth = 2.dp.toPx(),
                )
                x += 9.dp.toPx()
            }
        }
        Row(
            Modifier.fillMaxSize().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Row ${index + 1}", color = Color.White, fontSize = 17.sp)
            Text(
                "AB CDEF 1234",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
private fun DemoControls(
    style: LiquidGlassNavStyle,
    onStyle: (LiquidGlassNavStyle) -> Unit,
    glass: Boolean,
    onGlass: (Boolean) -> Unit,
    theme: DemoTheme,
    onTheme: (DemoTheme) -> Unit,
    status: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.74f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(status, color = Color.White, fontSize = 11.sp)

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Chip("float", style == LiquidGlassNavStyle.Floating) {
                onStyle(LiquidGlassNavStyle.Floating)
            }
            Chip("native", style == LiquidGlassNavStyle.Native) {
                onStyle(LiquidGlassNavStyle.Native)
            }
            Spacer()
            Chip("glass", glass) { onGlass(true) }
            Chip("painted", !glass) { onGlass(false) }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DemoTheme.entries.forEach { option ->
                Chip(option.label, theme == option) { onTheme(option) }
            }
        }
    }
}

@Composable
private fun Spacer() {
    Box(Modifier.width(6.dp))
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (selected) {
                    Mint.copy(alpha = 0.92f)
                } else {
                    Color.White.copy(alpha = 0.12f)
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp),
    ) {
        Text(
            text = label,
            color = if (selected) Color.Black else Color.White,
            fontSize = 11.sp,
        )
    }
}
