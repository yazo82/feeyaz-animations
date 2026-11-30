package com.feeyaz.animations.core.design

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

/**
 * Default timing, spring and colour tokens shared by every animation component.
 *
 * These are sensible defaults, not a theme. Every component accepts its own colour and
 * dimension parameters so the library can be dropped into an application with any design system.
 */
object AnimationDefaults {
    const val FastMillis = 160
    const val MediumMillis = 320
    const val SlowMillis = 640

    /** A controlled spring with a small amount of overshoot, used for press and settle motion. */
    val SnappySpring = spring<Float>(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)

    /** A soft spring that settles without visible bounce. */
    val GentleSpring = spring<Float>(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow)

    /** A playful spring for entrances and confirmation motion. */
    val BouncySpring = spring<Float>(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium)

    val Accent = Color(0xFF8B7CFF)
    val AccentSecondary = Color(0xFF46D6C8)
    val Surface = Color(0xFF191F2B)
    val SurfaceElevated = Color(0xFF202838)
    val ContentPrimary = Color(0xFFF4F5FA)
    val ContentSecondary = Color(0xFF9299AA)
    val Border = Color(0xFF2A3242)
    val Success = Color(0xFF6EE7B7)
    val Danger = Color(0xFFF0738C)
}

/**
 * Playback multiplier for every animation in the library. The playground exposes this as a
 * speed control; host applications can leave it at the default of 1f.
 */
val LocalAnimationSpeed = staticCompositionLocalOf { 1f }

/**
 * When true, components avoid decorative or looping motion and jump to their settled state.
 * Host applications should provide the platform's "remove animations" preference here.
 */
val LocalReducedMotion = staticCompositionLocalOf { false }

/** Converts a base duration into the duration for the current playback speed. */
fun scaledDurationMillis(baseMillis: Int, speed: Float): Int =
    (baseMillis / speed.coerceIn(0.25f, 4f)).roundToInt().coerceAtLeast(1)
