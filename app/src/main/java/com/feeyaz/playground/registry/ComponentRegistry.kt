package com.feeyaz.playground.registry

import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.model.AnimationCategory
import com.feeyaz.playground.ui.demos.AuroraBackgroundDemo
import com.feeyaz.playground.ui.demos.ChromeTextDemo
import com.feeyaz.playground.ui.demos.ConfettiBurstDemo
import com.feeyaz.playground.ui.demos.EchoPulseLoaderDemo
import com.feeyaz.playground.ui.demos.ExpandableTiltCardDemo
import com.feeyaz.playground.ui.demos.ExtrudedTextDemo
import com.feeyaz.playground.ui.demos.FerrisDotsLoaderDemo
import com.feeyaz.playground.ui.demos.FlipRevealCardDemo
import com.feeyaz.playground.ui.demos.GyroRingsLoaderDemo
import com.feeyaz.playground.ui.demos.HoldToConfirmButtonDemo
import com.feeyaz.playground.ui.demos.KineticHeadlineDemo
import com.feeyaz.playground.ui.demos.LongShadowTextDemo
import com.feeyaz.playground.ui.demos.NeonGlowTextDemo
import com.feeyaz.playground.ui.demos.OrbitDotsLoaderDemo
import com.feeyaz.playground.ui.demos.PendulumLoaderDemo
import com.feeyaz.playground.ui.demos.QuadCoreLoaderDemo
import com.feeyaz.playground.ui.demos.RadarSweepLoaderDemo
import com.feeyaz.playground.ui.demos.RainbowTextDemo
import com.feeyaz.playground.ui.demos.RainfallLoaderDemo
import com.feeyaz.playground.ui.demos.ReflectionTextDemo
import com.feeyaz.playground.ui.demos.SakugaCheckboxDemo
import com.feeyaz.playground.ui.demos.SakugaImpactButtonDemo
import com.feeyaz.playground.ui.demos.SakugaProgressDemo
import com.feeyaz.playground.ui.demos.SakugaRadioDemo
import com.feeyaz.playground.ui.demos.SakugaRatingDemo
import com.feeyaz.playground.ui.demos.SakugaSecondaryButtonDemo
import com.feeyaz.playground.ui.demos.SakugaSliderDemo
import com.feeyaz.playground.ui.demos.SakugaTabsDemo
import com.feeyaz.playground.ui.demos.SakugaTextFieldDemo
import com.feeyaz.playground.ui.demos.SakugaToastDemo
import com.feeyaz.playground.ui.demos.SakugaToggleDemo
import com.feeyaz.playground.ui.demos.SakugaTooltipDemo
import com.feeyaz.playground.ui.demos.ScrambleTextDemo
import com.feeyaz.playground.ui.demos.SegmentedTabsDemo
import com.feeyaz.playground.ui.demos.ShimmerSkeletonDemo
import com.feeyaz.playground.ui.demos.ShimmerTextDemo
import com.feeyaz.playground.ui.demos.SpringPressButtonDemo
import com.feeyaz.playground.ui.demos.SuccessCheckDemo
import com.feeyaz.playground.ui.demos.SwipeSnapCardDemo
import com.feeyaz.playground.ui.demos.TriArcLoaderDemo
import com.feeyaz.playground.ui.demos.TypewriterTextDemo
import com.feeyaz.playground.ui.demos.WaveBarsLoaderDemo
import com.feeyaz.playground.ui.demos.WaveTextDemo
import java.time.LocalDate

/**
 * Central registry of every component in the playground.
 *
 * Order is intentional: featured work first, then the rest of the catalogue. Dates drive the
 * "recently added" rail. All lookups are derived, so the registry stays a single edit point.
 */
object ComponentRegistry {

    val all: List<AnimationComponent> = listOf(
        AnimationComponent(
            id = "spring-press-button",
            name = "Spring Press Button",
            category = AnimationCategory.BUTTONS,
            description = "A gradient action button that compresses under a finger and overshoots on release.",
            keywords = listOf("button", "press", "tap", "spring", "cta", "gradient"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 18),
            isFeatured = true,
            explanation = "Press state is read from a MutableInteractionSource. While pressed the button scales down and its elevation drops; on release an overshooting spring returns it to rest. The gradient, elevation, corner radius and leading content are all parameters.",
            techniques = listOf("animateFloatAsState", "spring", "collectIsPressedAsState", "graphicsLayer"),
            preview = { SpringPressButtonDemo() },
        ),
        AnimationComponent(
            id = "expandable-tilt-card",
            name = "Tilt & Expand Card",
            category = AnimationCategory.CARDS,
            description = "A card that tilts toward the touch point, lifts, then expands its body on tap.",
            keywords = listOf("card", "tilt", "expand", "press", "3d", "reveal"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 18),
            isFeatured = true,
            stageHeight = 320.dp,
            explanation = "Two Animatable values drive rotationX and rotationY from the touch offset, with camera distance creating perspective. Releasing springs the card flat. Tapping toggles a body slot with AnimatedVisibility and expand/shrink specs.",
            techniques = listOf("Animatable", "detectTapGestures", "graphicsLayer", "AnimatedVisibility"),
            preview = { ExpandableTiltCardDemo() },
        ),
        AnimationComponent(
            id = "kinetic-headline",
            name = "Kinetic Headline",
            category = AnimationCategory.TEXT,
            description = "A headline whose letters rise into place with a staggered, spring-like entrance.",
            keywords = listOf("text", "headline", "letters", "stagger", "entrance", "typography"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 19),
            isFeatured = true,
            explanation = "The headline is split into words and letters. Each letter animates alpha, vertical offset and a slight X rotation with a delay proportional to its index. FlowRow keeps natural word wrapping, and a playKey replays the sequence.",
            techniques = listOf("animateFloatAsState", "FlowRow", "graphicsLayer", "LaunchedEffect"),
            preview = { KineticHeadlineDemo() },
        ),
        AnimationComponent(
            id = "shimmer-text",
            name = "Shimmer Text",
            category = AnimationCategory.TEXT,
            description = "A highlight band sweeps across live text without affecting layout or accessibility.",
            keywords = listOf("text", "shimmer", "gradient", "loading", "highlight"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 19),
            explanation = "A linear gradient brush with a narrow highlight is attached to the text style. Its start and end offsets move with an infinite transition, so only the glyph paint changes; text measurement and wrapping stay untouched.",
            techniques = listOf("rememberInfiniteTransition", "Brush.linearGradient", "TextStyle.brush"),
            preview = { ShimmerTextDemo() },
        ),
        AnimationComponent(
            id = "neon-glow-text",
            name = "Neon Glow Text",
            category = AnimationCategory.TEXT,
            description = "A neon sign with a layered coloured halo and an unstable tube flicker.",
            keywords = listOf("text", "neon", "glow", "flicker", "sign", "shadow"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "Four text shadows build the sign: a tight core in the text colour plus 11dp, 24dp and 48dp halos in the accent. One linear cycle drives both element opacity and halo strength through the original keyframes, and both are read in the draw and layer phases so the flicker never recomposes the text.",
            techniques = listOf("drawText", "Shadow blur", "graphicsLayer", "infiniteRepeatable"),
            preview = { NeonGlowTextDemo() },
        ),
        AnimationComponent(
            id = "wave-text",
            name = "Wave Text",
            category = AnimationCategory.TEXT,
            description = "Letters ride a rolling sine wave, each one offset from the previous.",
            keywords = listOf("text", "wave", "letters", "sine", "ripple", "typography"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "One linear cycle is sampled by every letter with a phase offset derived from its index. Each letter is its own text node moved only in the layer phase, so the wave wraps naturally and costs no relayout.",
            techniques = listOf("FlowRow", "graphicsLayer", "cosine phase", "infiniteRepeatable"),
            preview = { WaveTextDemo() },
        ),
        AnimationComponent(
            id = "chrome-text",
            name = "Chrome Text",
            category = AnimationCategory.TEXT,
            description = "Brushed-metal letters with a bright sheen that sweeps across and holds.",
            keywords = listOf("text", "chrome", "metal", "gradient", "sheen", "metallic"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "A 260%-wide gradient band with the original stops is attached to TextStyle.brush. The band travels from 130% to -130% of the text width over the first 60% of the cycle, then holds, which reproduces the background-position keyframes without a clip mask.",
            techniques = listOf("Brush.linearGradient", "TextStyle.brush", "keyframes", "onSizeChanged"),
            preview = { ChromeTextDemo() },
        ),
        AnimationComponent(
            id = "scramble-text",
            name = "Scramble Text",
            category = AnimationCategory.TEXT,
            description = "Scrambled glyphs decode left to right, hold, then re-encrypt.",
            keywords = listOf("text", "scramble", "decode", "cipher", "hacker", "reveal"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "A 60ms ticker advances a cycle position. Each character resolves once the cycle passes its own threshold and scrambles again after 82%, with glyphs chosen deterministically from the tick and index. Monospace keeps the block width stable.",
            techniques = listOf("LaunchedEffect", "glyph table", "mutableFloatStateOf", "monospace"),
            preview = { ScrambleTextDemo() },
        ),
        AnimationComponent(
            id = "extruded-text",
            name = "Extruded Text",
            category = AnimationCategory.TEXT,
            description = "Block letters with a six-step extrusion that rock on their axis.",
            keywords = listOf("text", "3d", "extrude", "depth", "shadow", "rock"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "Six offset glyph copies are drawn from farthest to nearest, each mixed further toward black, followed by a blurred ground shadow. The whole canvas rocks between -3.5 and 3.5 degrees on a cosine, applied in the layer phase.",
            techniques = listOf("drawText", "layered offsets", "graphicsLayer rotationZ", "color lerp"),
            preview = { ExtrudedTextDemo() },
        ),
        AnimationComponent(
            id = "long-shadow-text",
            name = "Long Shadow Text",
            category = AnimationCategory.TEXT,
            description = "A long cast shadow circles the letters like a passing sun.",
            keywords = listOf("text", "shadow", "long shadow", "sundial", "rotate", "depth"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "Three shadow copies sit at 4dp, 8dp and 12dp along a direction that rotates once every five seconds. The angle is evaluated directly in the draw pass, so the eight CSS keyframe stops become continuous motion.",
            techniques = listOf("drawText", "trigonometry", "layered alpha", "infiniteRepeatable"),
            preview = { LongShadowTextDemo() },
        ),
        AnimationComponent(
            id = "reflection-text",
            name = "Reflection Text",
            category = AnimationCategory.TEXT,
            description = "A word floats above its own faded, mirrored reflection.",
            keywords = listOf("text", "reflection", "mirror", "water", "float", "depth"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "A flipped copy of the text is painted with a vertical gradient brush, which fades the reflection without a platform reflection API. The pair rises 6dp on a cosine over three seconds.",
            techniques = listOf("graphicsLayer scaleY", "Brush.verticalGradient", "TextStyle.brush", "cosine"),
            preview = { ReflectionTextDemo() },
        ),
        AnimationComponent(
            id = "typewriter-text",
            name = "Typewriter Text",
            category = AnimationCategory.TEXT,
            description = "Characters type themselves out with a blinking caret.",
            keywords = listOf("text", "typewriter", "typing", "caret", "terminal", "reveal"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "A coroutine reveals characters on the original schedule: a short pause, then typing until 55% of the cycle, then a hold. The full string is laid out invisibly underneath so the block never resizes, and the caret blinks on its own faster cycle.",
            techniques = listOf("LaunchedEffect", "delay", "infiniteRepeatable", "reserved layout"),
            preview = { TypewriterTextDemo() },
        ),
        AnimationComponent(
            id = "rainbow-text",
            name = "Rainbow Text",
            category = AnimationCategory.TEXT,
            description = "Each letter refracts a different band of the spectrum, and the bands drift.",
            keywords = listOf("text", "rainbow", "spectrum", "hue", "gradient", "colour"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "Every letter's hue is the base hue plus 42 degrees per index plus a full rotation per cycle, with a 0.1s phase offset per letter. Colours are computed directly with Color.hsv, so no filter layer is needed.",
            techniques = listOf("Color.hsv", "FlowRow", "per-letter phase", "infiniteRepeatable"),
            preview = { RainbowTextDemo() },
        ),
        AnimationComponent(
            id = "orbit-dots-loader",
            name = "Orbit Dots Loader",
            category = AnimationCategory.LOADERS,
            description = "A ring of dots orbits a faint track with trailing alpha and a size pulse.",
            keywords = listOf("loader", "loading", "dots", "orbit", "progress", "spinner"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 20),
            explanation = "A single infinite transition produces one phase value. Each dot samples that phase with an index offset, so dots follow each other around the circle. Position, pulse and alpha are computed in the draw pass; no per-frame allocations occur.",
            techniques = listOf("Canvas", "rememberInfiniteTransition", "trigonometry"),
            preview = { OrbitDotsLoaderDemo() },
        ),
        AnimationComponent(
            id = "wave-bars-loader",
            name = "Wave Bars Loader",
            category = AnimationCategory.LOADERS,
            description = "Rounded bars breathe like an audio meter and can freeze into a still waveform.",
            keywords = listOf("loader", "loading", "bars", "wave", "audio", "equalizer"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 20),
            isFeatured = true,
            explanation = "Every bar samples the same sine phase with a per-bar offset, producing a travelling wave. Heights are drawn as rounded rectangles with a vertical gradient. The playing flag freezes a representative frame for paused states.",
            techniques = listOf("Canvas", "sine wave", "verticalGradient", "infiniteRepeatable"),
            preview = { WaveBarsLoaderDemo() },
        ),
        AnimationComponent(
            id = "echo-pulse-loader",
            name = "Echo Pulse Loader",
            category = AnimationCategory.LOADERS,
            description = "Concentric rings expand from the centre and fade out like sonar echoes.",
            keywords = listOf("loader", "loading", "echo", "pulse", "ripple", "rings", "radar"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "One expansion phase feeds every ring with an index offset, so rings chase each other outward. Radius grows from 15% to the full diameter while alpha falls to zero; the draw pass allocates nothing.",
            techniques = listOf("Canvas", "rememberInfiniteTransition", "LinearOutSlowInEasing", "phase offsets"),
            preview = { EchoPulseLoaderDemo() },
        ),
        AnimationComponent(
            id = "radar-sweep-loader",
            name = "Radar Sweep Loader",
            category = AnimationCategory.LOADERS,
            description = "A conic sweep rotates inside a static ring, trailing off behind a bright leading edge.",
            keywords = listOf("loader", "loading", "radar", "sweep", "scan", "conic", "sonar"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "The disc is filled with a sweep gradient that stays transparent for most of the circle and ramps to full colour at 360 degrees. Rotating that brush produces the scan; a hairline ring and a hub dot anchor it.",
            techniques = listOf("Canvas", "Brush.sweepGradient", "rotate", "linear loop"),
            preview = { RadarSweepLoaderDemo() },
        ),
        AnimationComponent(
            id = "quad-core-loader",
            name = "Quad Core Loader",
            category = AnimationCategory.LOADERS,
            description = "An outlined square rotates in four eased quarter turns, pausing at each step.",
            keywords = listOf("loader", "loading", "square", "rotate", "stepped", "keyframes"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "A keyframed float runs 0 to 360 degrees with a 90 degree keyframe every quarter cycle. Each segment shares the same cubic-bezier easing, which gives the rotation its mechanical, stepping feel.",
            techniques = listOf("keyframes", "CubicBezierEasing", "Canvas", "rotate"),
            preview = { QuadCoreLoaderDemo() },
        ),
        AnimationComponent(
            id = "ferris-dots-loader",
            name = "Ferris Dots Loader",
            category = AnimationCategory.LOADERS,
            description = "Dots on a wheel turn as one body while fading around the rim.",
            keywords = listOf("loader", "loading", "dots", "wheel", "ferris", "rotate", "orbit"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "The canvas is rotated by a single linear angle and the dots are placed on an even angular spread, with alpha ramping down by index. Only the rotation changes per frame, so nothing is re-laid out.",
            techniques = listOf("Canvas", "rotate", "trigonometry", "alpha ramp"),
            preview = { FerrisDotsLoaderDemo() },
        ),
        AnimationComponent(
            id = "pendulum-loader",
            name = "Pendulum Loader",
            category = AnimationCategory.LOADERS,
            description = "A weighted rod swings from a fixed pivot and eases through both ends of its arc.",
            keywords = listOf("loader", "loading", "pendulum", "swing", "physics", "rod"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "The swing angle is the cosine of the cycle progress, so the rod reaches maximum deflection at the ends and slows there naturally. The rod and bob are drawn inside one rotated draw scope.",
            techniques = listOf("Canvas", "rotate", "cosine", "drawLine"),
            preview = { PendulumLoaderDemo() },
        ),
        AnimationComponent(
            id = "tri-arc-loader",
            name = "Tri-Arc Loader",
            category = AnimationCategory.LOADERS,
            description = "Concentric arcs spin at different speeds and in alternating directions.",
            keywords = listOf("loader", "loading", "arcs", "spinner", "concentric", "rings"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "Every ring owns a linear rotation whose duration shrinks and whose direction flips as it moves inward. Because the periods are not multiples of each other, the three arcs never settle into a visible pattern.",
            techniques = listOf("Canvas", "drawArc", "StrokeCap.Round", "per-ring rotation"),
            preview = { TriArcLoaderDemo() },
        ),
        AnimationComponent(
            id = "rainfall-loader",
            name = "Rainfall Loader",
            category = AnimationCategory.LOADERS,
            description = "Short vertical streaks fall through a clipped column, fading in and out.",
            keywords = listOf("loader", "loading", "rain", "drops", "streaks", "falling"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "Drops share one linear progress value offset by index. Each drop's opacity ramps up over the first 15% of the fall and back down over the last 15%, and the canvas is clipped so streaks enter and leave cleanly.",
            techniques = listOf("Canvas", "clipToBounds", "drawRoundRect", "phase offsets"),
            preview = { RainfallLoaderDemo() },
        ),
        AnimationComponent(
            id = "gyro-rings-loader",
            name = "Gyro Rings Loader",
            category = AnimationCategory.LOADERS,
            description = "Two rings tumble on perpendicular 3D axes like a gyroscope gimbal.",
            keywords = listOf("loader", "loading", "gyro", "3d", "rings", "perspective", "tumble"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            explanation = "Each ring is a plain circle on its own graphics layer. One rotates around X and the other around Y with a tightened camera distance, which turns the flat circles into perspective ellipses that cross as they tumble.",
            techniques = listOf("graphicsLayer", "rotationX", "rotationY", "cameraDistance"),
            preview = { GyroRingsLoaderDemo() },
        ),
        AnimationComponent(
            id = "flip-reveal-card",
            name = "Flip Reveal Card",
            category = AnimationCategory.TRANSITIONS,
            description = "A two-sided card that flips around its Y axis to reveal a second composable.",
            keywords = listOf("transition", "flip", "card", "3d", "reveal", "rotate"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 21),
            isFeatured = true,
            explanation = "A single rotation value drives the card's rotationY. The front face is visible below 90 degrees and the back above it; the back is counter-rotated by 180 degrees so its content reads correctly. Both faces are caller-provided slots.",
            techniques = listOf("animateFloatAsState", "graphicsLayer", "cameraDistance", "slot API"),
            preview = { FlipRevealCardDemo() },
        ),
        AnimationComponent(
            id = "swipe-snap-card",
            name = "Swipe Snap Card",
            category = AnimationCategory.GESTURES,
            description = "A draggable card that snaps home below a threshold and dismisses past it.",
            keywords = listOf("gesture", "swipe", "drag", "snap", "dismiss", "card"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 22),
            stageHeight = 280.dp,
            explanation = "Horizontal drag deltas accumulate into an Animatable offset. On release the offset either springs back or animates off-screen, reports a direction, then resets. Rotation and background affordances are derived from the same offset.",
            techniques = listOf("draggable", "Animatable", "onDragStopped", "graphicsLayer"),
            preview = { SwipeSnapCardDemo() },
        ),
        AnimationComponent(
            id = "success-check",
            name = "Success Check",
            category = AnimationCategory.FEEDBACK,
            description = "A progress ring resolves into a hand-drawn check mark with a spring pop.",
            keywords = listOf("feedback", "success", "check", "complete", "progress", "ring"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 22),
            explanation = "One progress value drives two phases: the ring sweeps first, then a check path is revealed by PathMeasure up to an animated fraction. A spring scale gives the finished mark a confident pop.",
            techniques = listOf("Canvas", "PathMeasure", "animateFloatAsState", "drawArc"),
            preview = { SuccessCheckDemo() },
        ),
        AnimationComponent(
            id = "hold-to-confirm",
            name = "Hold to Confirm",
            category = AnimationCategory.FEEDBACK,
            description = "A destructive-action button that fills while held and confirms only on a complete hold.",
            keywords = listOf("feedback", "hold", "confirm", "long press", "button", "haptic"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 23),
            explanation = "Press starts an Animatable that fills the capsule over the hold duration. Releasing early cancels and drains it. Completion triggers haptic feedback and a temporary confirmed label, with a semantics tap action as an accessible equivalent.",
            techniques = listOf("Animatable", "detectTapGestures", "drawBehind", "haptics"),
            preview = { HoldToConfirmButtonDemo() },
        ),
        AnimationComponent(
            id = "segmented-tabs",
            name = "Segmented Tabs",
            category = AnimationCategory.NAVIGATION,
            description = "A segmented selector with a spring-driven pill that glides between options.",
            keywords = listOf("navigation", "tabs", "segmented", "selector", "indicator", "spring"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 23),
            explanation = "Segments share the available width, so the indicator is a single animated offset. The selected label colour crossfades, and each segment exposes a selectable Tab role to accessibility services.",
            techniques = listOf("animateDpAsState", "selectable", "animateColorAsState", "BoxWithConstraints"),
            preview = { SegmentedTabsDemo() },
        ),
        AnimationComponent(
            id = "aurora-background",
            name = "Aurora Background",
            category = AnimationCategory.BACKGROUNDS,
            description = "Generative light blobs drift behind content and shift with a parallax touch.",
            keywords = listOf("background", "aurora", "gradient", "ambient", "parallax", "hero"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 24),
            isFeatured = true,
            stageHeight = 330.dp,
            explanation = "Three radial gradients orbit on independent sine paths over a vignette. Pointer movement feeds a small parallax offset. The effect is entirely procedural, so there are no bitmaps and the palette can be replaced at runtime.",
            techniques = listOf("Canvas", "radialGradient", "awaitEachGesture", "infiniteRepeatable"),
            preview = { AuroraBackgroundDemo() },
        ),
        AnimationComponent(
            id = "shimmer-skeleton",
            name = "Shimmer Skeleton",
            category = AnimationCategory.MISCELLANEOUS,
            description = "A placeholder block with a diagonal shimmer for loading avatars and text lines.",
            keywords = listOf("misc", "skeleton", "shimmer", "loading", "placeholder"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 24),
            stageHeight = 280.dp,
            explanation = "The block paints its base colour once, then a translucent gradient is drawn in drawBehind with an animated offset. Because the state is read in the draw phase, the animation does not trigger recomposition of the surrounding layout.",
            techniques = listOf("drawBehind", "Brush.linearGradient", "rememberInfiniteTransition"),
            preview = { ShimmerSkeletonDemo() },
        ),
        AnimationComponent(
            id = "confetti-burst",
            name = "Confetti Burst",
            category = AnimationCategory.MISCELLANEOUS,
            description = "A one-shot physics-styled particle burst that overlays any content.",
            keywords = listOf("misc", "confetti", "celebration", "particles", "burst"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 25),
            stageHeight = 300.dp,
            explanation = "Each trigger generates a deterministic particle set. A single progress animation evaluates distance, gravity, spin and fade per particle in the draw pass, so the burst allocates nothing per frame and resets cleanly.",
            techniques = listOf("Canvas", "Animatable", "rotate", "deterministic Random"),
            preview = { ConfettiBurstDemo() },
        ),
        AnimationComponent(
            id = "sakuga-impact-button",
            name = "Impact Button",
            category = AnimationCategory.BUTTONS,
            description = "A button that squashes flat, inverts for a frame and detonates a burst with manga lettering.",
            keywords = listOf("button", "anime", "impact", "squash", "burst", "crystals", "manga", "comic"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 30),
            isFeatured = true,
            stageHeight = 320.dp,
            explanation = "Press compresses the layer to half height on a stiff spring while wedges snap above it and both edges wobble. Release snaps a 1.24 scale pop, inverts the fill for 190 ms and spawns a 17-spike burst, crystals, four clouds and ドン! on the shared effects canvas. Three smoke rings follow on 90 ms and 170 ms beats; done() lands a drawn check.",
            techniques = listOf("Animatable", "spring", "graphicsLayer", "Canvas effects", "staggered launches"),
            preview = { SakugaImpactButtonDemo() },
        ),
        AnimationComponent(
            id = "sakuga-secondary-button",
            name = "Secondary Impact Button",
            category = AnimationCategory.BUTTONS,
            description = "The restrained sibling: a small squash and three wedges at the corner.",
            keywords = listOf("button", "secondary", "anime", "squash", "wedges", "quiet"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 30),
            explanation = "A single spring drives both axes with a narrow widening factor, so the button compresses rather than flattens. Each activation snaps the scale back through 0.8 and throws a three-wedge accent fan from the top-right corner, then settles.",
            techniques = listOf("Animatable", "spring", "graphicsLayer", "Canvas ticks"),
            preview = { SakugaSecondaryButtonDemo() },
        ),
        AnimationComponent(
            id = "sakuga-toggle",
            name = "Splash Toggle",
            category = AnimationCategory.MISCELLANEOUS,
            description = "A switch whose knob smears across, slams home and throws up a splash crown.",
            keywords = listOf("toggle", "switch", "anime", "splash", "smear", "flood", "comic"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 30),
            stageHeight = 220.dp,
            explanation = "The knob position is one spring from 0 to 1. Its stretch and torn tail are derived from the remaining distance, while the track flood is clipped to the capsule and overshoots vertically. When the spring settles, a splash crown, chips, a glint and a puff are spawned at the landing edge.",
            techniques = listOf("Animatable", "spring", "clipPath", "Canvas", "derived stretch"),
            preview = { SakugaToggleDemo() },
        ),
        AnimationComponent(
            id = "sakuga-slider",
            name = "Cumulus Slider",
            category = AnimationCategory.GESTURES,
            description = "A slider whose thumb teardrops and drags a bank of cloud with speed lines.",
            keywords = listOf("slider", "range", "drag", "anime", "cloud", "speed lines", "smear"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 30),
            stageHeight = 260.dp,
            explanation = "A drag detector feeds the value while the thumb follows on a heavily damped spring, so it lags and stretches along the travel. Drag velocity drives the teardrop scale, the bubble lean and the puffs and speed lines emitted behind the thumb. Release above the speed threshold fires a crescent ahead with シュッ and leaves two puffs behind.",
            techniques = listOf("detectDragGestures", "detectTapGestures", "Animatable", "velocity-driven emission"),
            preview = { SakugaSliderDemo() },
        ),
        AnimationComponent(
            id = "sakuga-checkbox",
            name = "Slash Checkbox",
            category = AnimationCategory.FEEDBACK,
            description = "A checkbox ticked off with two crescents, crystal chips and dotted ズザッ.",
            keywords = listOf("checkbox", "tick", "anime", "slash", "crystals", "manga"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 30),
            stageHeight = 240.dp,
            explanation = "Checking snaps the box through a 0.68 scale pop with a 20 degree rotation and draws the tick by clipping a stroke path. Two crescents of different thickness, chips, speed lines and dotted lettering are spawned around it; a delayed glint lands 380 ms later. Unchecking only emits a small puff.",
            techniques = listOf("Animatable", "spring", "clipRect", "slash effects", "staggered glint"),
            preview = { SakugaCheckboxDemo() },
        ),
        AnimationComponent(
            id = "sakuga-radio-group",
            name = "Pop Radio Group",
            category = AnimationCategory.FEEDBACK,
            description = "Radio dots that spring in with a fan of wedges and a hollow ポン.",
            keywords = listOf("radio", "option", "anime", "spring", "wedges", "puffs"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 30),
            stageHeight = 240.dp,
            explanation = "Every option owns a spring between 0 and 1 that scales the inner dot. Selecting one fans four wedges beside it, shoots three speed lines below, drifts two puffs away on a 120 ms beat and lands hollow ポン lettering.",
            techniques = listOf("Animatable per option", "spring", "Canvas", "delayed puff"),
            preview = { SakugaRadioDemo() },
        ),
        AnimationComponent(
            id = "sakuga-text-field",
            name = "Dust Text Field",
            category = AnimationCategory.MISCELLANEOUS,
            description = "A text field that kicks up dust from the caret with every keystroke.",
            keywords = listOf("input", "text field", "anime", "dust", "caret", "typing", "focus"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 30),
            stageHeight = 220.dp,
            explanation = "BasicTextField reports its text layout, so the caret's line width places each puff at the insertion point. Every edit snaps the field to 0.985 and springs it back on a stiff spring. Gaining focus throws three wedges off the top-right corner.",
            techniques = listOf("BasicTextField", "onTextLayout", "Animatable", "onFocusChanged"),
            preview = { SakugaTextFieldDemo() },
        ),
        AnimationComponent(
            id = "sakuga-tabs",
            name = "Sakuga Tabs",
            category = AnimationCategory.NAVIGATION,
            description = "A raised tab that slides and stretches between labels, then lands with wedges.",
            keywords = listOf("tabs", "navigation", "anime", "indicator", "spring", "speed lines"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 30),
            stageHeight = 240.dp,
            explanation = "Each tab reports its bounds in the parent. Separate springs animate the indicator's offset and width, so it elongates while travelling, plus a small lift on landing. The landing spawns wedges above the tab, a puff on the side it came from and speed lines behind it.",
            techniques = listOf("onGloballyPositioned", "Animatable", "spring", "Canvas indicator"),
            preview = { SakugaTabsDemo() },
        ),
        AnimationComponent(
            id = "sakuga-progress",
            name = "Storm Progress",
            category = AnimationCategory.LOADERS,
            description = "A loading bar with a storm cloud riding the edge and pebbles lifting off the ground.",
            keywords = listOf("loader", "progress", "bar", "anime", "cloud", "rain", "comic"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 30),
            stageHeight = 300.dp,
            explanation = "The fill is a damped spring; the cloud's radius grows with the square root of progress and its twelve lobes boil and roll on a shared clock. The ground line draws itself to 1.25x progress while pebbles lift as the edge passes. Moving progress tears off wisps and speed lines, ゴゴゴ lands once past 30%, and completion fires a burst, ドン!, a drawn check and two ground clouds.",
            techniques = listOf("Animatable", "infiniteRepeatable", "Canvas", "procedural cloud", "completion sequence"),
            preview = { SakugaProgressDemo() },
        ),
        AnimationComponent(
            id = "sakuga-rating",
            name = "Star Pop Rating",
            category = AnimationCategory.GESTURES,
            description = "Five stars that pop in one by one, the last one spraying wedges and ポン.",
            keywords = listOf("rating", "stars", "anime", "pop", "wedges", "burst"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 30),
            stageHeight = 240.dp,
            explanation = "Each star owns a scale spring kicked to 0.35 and released, staggered 60 ms apart for the stars newly lit. The last one lit fans nine wedges; five stars adds a burst, chips and a larger hollow ポン, with a glint 300 ms behind.",
            techniques = listOf("Animatable per star", "spring", "staggered delay", "Canvas path"),
            preview = { SakugaRatingDemo() },
        ),
        AnimationComponent(
            id = "sakuga-toast",
            name = "Smear Toast",
            category = AnimationCategory.FEEDBACK,
            description = "A toast that streaks in as a smear, lands in dust and wobbles.",
            keywords = listOf("toast", "notification", "anime", "smear", "dust", "comic"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 30),
            stageHeight = 220.dp,
            explanation = "Showing snaps the card off-screen with an initial spring velocity, so it arrives as a stretched smear and settles. Landing spawns nine speed lines, three dust puffs, dotted ズザッ, and an edge wobble. After the duration it shrinks to zero before reporting dismissal.",
            techniques = listOf("Animatable", "initialVelocity", "graphicsLayer stretch", "auto-dismiss"),
            preview = { SakugaToastDemo() },
        ),
        AnimationComponent(
            id = "sakuga-tooltip",
            name = "Speech Bubble Tooltip",
            category = AnimationCategory.MISCELLANEOUS,
            description = "A help button whose hint springs out as a speech bubble with カチッ.",
            keywords = listOf("tooltip", "hint", "anime", "speech bubble", "spring", "popover"),
            version = "0.1.0",
            dateAdded = LocalDate.of(2026, 11, 30),
            stageHeight = 300.dp,
            explanation = "One spring scales and rotates the bubble between 0 and 1 while the pointer triangle follows the same value. On opening, puffs drift off both sides, wedges snap above, a ring expands off the button and hollow カチッ lands 120 ms later.",
            techniques = listOf("Animatable", "spring", "graphicsLayer", "ring and puff effects"),
            preview = { SakugaTooltipDemo() },
        ),
    )

    private val byId = all.associateBy { it.id }

    val featured: List<AnimationComponent> = all.filter { it.isFeatured }

    fun findById(id: String): AnimationComponent? = byId[id]

    fun byCategory(category: AnimationCategory): List<AnimationComponent> =
        all.filter { it.category == category }

    fun countsByCategory(): Map<AnimationCategory, Int> =
        AnimationCategory.entries.associateWith { category ->
            all.count { it.category == category }
        }

    fun search(query: String): List<AnimationComponent> =
        if (query.isBlank()) all else all.filter { it.matches(query) }

    fun recentlyAdded(limit: Int = 4): List<AnimationComponent> =
        all.sortedWith(compareByDescending<AnimationComponent> { it.dateAdded }.thenBy { it.name })
            .take(limit)
}
