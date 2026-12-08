package io.github.vatsaldc.liquidglass

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Haptic hooks for the bars.
 *
 * The bars never vibrate on their own. A host that wants the shipped feel
 * supplies [rememberSystemLiquidGlassHaptics], or its own implementation using
 * the app's haptic vocabulary.
 */
interface LiquidGlassHaptics {
    /** A tap landed on a destination and it became the selection. */
    fun destinationChanged() = Unit

    /** A drag crossed from one destination into the next. */
    fun thresholdCrossed() = Unit

    companion object {
        /** Silent. The default, so the library never buzzes an app unexpectedly. */
        val None: LiquidGlassHaptics = object : LiquidGlassHaptics {}
    }
}

/**
 * A ready-made [LiquidGlassHaptics] backed by Compose's platform feedback.
 *
 * Ticks are deliberately light: a virtual key on selection and a segment tick
 * when a drag crosses a boundary. Both are no-ops on hardware without a
 * vibrator, and Compose handles API-level differences.
 */
@Composable
fun rememberSystemLiquidGlassHaptics(enabled: Boolean = true): LiquidGlassHaptics {
    val feedback = LocalHapticFeedback.current

    return remember(feedback, enabled) {
        if (!enabled) {
            LiquidGlassHaptics.None
        } else {
            object : LiquidGlassHaptics {
                override fun destinationChanged() {
                    feedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                }

                override fun thresholdCrossed() {
                    feedback.performHapticFeedback(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            HapticFeedbackType.TextHandleMove
                        } else {
                            // TextHandleMove is API 27. On 26, a segment tick is
                            // the closest lightweight boundary feedback.
                            HapticFeedbackType.LongPress
                        },
                    )
                }
            }
        }
    }
}
