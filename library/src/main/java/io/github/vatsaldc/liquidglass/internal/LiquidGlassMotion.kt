package io.github.vatsaldc.liquidglass.internal

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.Color

/** Exact copies of the motion specs the bars were tuned with. */
internal object LiquidGlassMotion {
    val smooth: SpringSpec<Float> = spring(dampingRatio = 0.85f, stiffness = 380f)
    val fast: SpringSpec<Float> = spring(dampingRatio = 0.9f, stiffness = 820f)
    val slow: SpringSpec<Float> = spring(dampingRatio = 0.86f, stiffness = 240f)
    val color: AnimationSpec<Color> = spring(dampingRatio = 0.9f, stiffness = 640f)
    val colorSlow: AnimationSpec<Color> = spring(dampingRatio = 0.86f, stiffness = 320f)
}
