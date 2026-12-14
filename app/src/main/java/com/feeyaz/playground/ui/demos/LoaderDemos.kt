package com.feeyaz.playground.ui.demos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.loaders.EchoPulseLoader
import com.feeyaz.animations.loaders.FerrisDotsLoader
import com.feeyaz.animations.loaders.GyroRingsLoader
import com.feeyaz.animations.loaders.OrbitDotsLoader
import com.feeyaz.animations.loaders.PendulumLoader
import com.feeyaz.animations.loaders.PopsicleLoader
import com.feeyaz.animations.loaders.QuadCoreLoader
import com.feeyaz.animations.loaders.RadarSweepLoader
import com.feeyaz.animations.loaders.RainfallLoader
import com.feeyaz.animations.loaders.TriArcLoader
import com.feeyaz.animations.loaders.WaveBarsLoader
import com.feeyaz.playground.ui.theme.PlaygroundTheme

@Composable
fun OrbitDotsLoaderDemo() {
    val colors = PlaygroundTheme.colors
    var dots by remember { mutableIntStateOf(5) }

    DemoColumn {
        OrbitDotsLoader(
            size = 104.dp,
            dotCount = dots,
            color = colors.accent,
            trailColor = colors.accentSecondary,
        )
        DemoCaption("Each dot samples one shared phase, offset by its index around the ring.")
        DemoChipRow(
            options = listOf("3", "4", "5", "6", "7"),
            selectedIndex = dots - 3,
            onSelect = { dots = it + 3 },
        )
    }
}

@Composable
fun WaveBarsLoaderDemo() {
    val colors = PlaygroundTheme.colors
    var bars by remember { mutableIntStateOf(7) }
    var playing by remember { mutableStateOf(true) }

    DemoColumn {
        WaveBarsLoader(
            barCount = bars,
            height = 72.dp,
            barWidth = 7.dp,
            gap = 6.dp,
            color = colors.accent,
            highlightColor = colors.accentSecondary,
            playing = playing,
        )
        DemoCaption("Freeze the wave to inspect a paused loading state.")
        DemoChipRow(
            options = listOf("Playing", "Paused"),
            selectedIndex = if (playing) 0 else 1,
            onSelect = { playing = it == 0 },
        )
        DemoChipRow(
            options = listOf("5 bars", "7 bars", "9 bars"),
            selectedIndex = (bars - 5) / 2,
            onSelect = { bars = 5 + it * 2 },
        )
    }
}

@Composable
fun EchoPulseLoaderDemo() {
    val colors = PlaygroundTheme.colors
    var rings by remember { mutableIntStateOf(2) }

    DemoColumn {
        EchoPulseLoader(
            size = 108.dp,
            ringCount = rings,
            color = colors.accent,
            strokeWidth = 2.dp,
        )
        DemoCaption("Rings share one expansion phase and fade as they grow, so the signal never stops.")
        DemoChipRow(
            options = listOf("1 ring", "2 rings", "3 rings"),
            selectedIndex = rings - 1,
            onSelect = { rings = it + 1 },
        )
    }
}

@Composable
fun RadarSweepLoaderDemo() {
    val colors = PlaygroundTheme.colors
    var spanIndex by remember { mutableIntStateOf(1) }
    val spans = listOf(0.2f, 0.3f, 0.45f)

    DemoColumn {
        RadarSweepLoader(
            size = 116.dp,
            color = colors.accentSecondary,
            sweepFraction = spans[spanIndex],
            strokeWidth = 1.dp,
        )
        DemoCaption("A sweep gradient rotates inside a static ring; the wedge trails off behind the edge.")
        DemoChipRow(
            options = listOf("Narrow", "Default", "Wide"),
            selectedIndex = spanIndex,
            onSelect = { spanIndex = it },
        )
    }
}

@Composable
fun QuadCoreLoaderDemo() {
    val colors = PlaygroundTheme.colors
    var sizeIndex by remember { mutableIntStateOf(1) }
    val sizes = listOf(48, 72, 96)

    DemoColumn {
        QuadCoreLoader(
            size = sizes[sizeIndex].dp,
            color = colors.accent,
            strokeWidth = 3.dp,
            cornerRadius = 10.dp,
        )
        DemoCaption("Four eased quarter turns per cycle give the square its mechanical stepping rhythm.")
        DemoChipRow(
            options = listOf("48", "72", "96"),
            selectedIndex = sizeIndex,
            onSelect = { sizeIndex = it },
        )
    }
}

@Composable
fun FerrisDotsLoaderDemo() {
    val colors = PlaygroundTheme.colors
    var dots by remember { mutableIntStateOf(4) }

    DemoColumn {
        FerrisDotsLoader(
            size = 108.dp,
            dotCount = dots,
            dotSize = 14.dp,
            color = colors.accent,
        )
        DemoCaption("The wheel turns as one body while the dots fade around the rim.")
        DemoChipRow(
            options = listOf("3", "4", "5", "6"),
            selectedIndex = dots - 3,
            onSelect = { dots = it + 3 },
        )
    }
}

@Composable
fun PendulumLoaderDemo() {
    val colors = PlaygroundTheme.colors
    var swingIndex by remember { mutableIntStateOf(1) }
    val swings = listOf(14f, 28f, 45f)

    DemoColumn {
        PendulumLoader(
            height = 96.dp,
            bobRadius = 8.dp,
            swingDegrees = swings[swingIndex],
            color = colors.accentSecondary,
        )
        DemoCaption("The angle follows a cosine, so the bob slows at both ends of the arc.")
        DemoChipRow(
            options = listOf("14°", "28°", "45°"),
            selectedIndex = swingIndex,
            onSelect = { swingIndex = it },
        )
    }
}

@Composable
fun TriArcLoaderDemo() {
    val colors = PlaygroundTheme.colors
    var rings by remember { mutableIntStateOf(3) }

    DemoColumn {
        TriArcLoader(
            size = 108.dp,
            ringCount = rings,
            color = colors.accent,
            strokeWidth = 3.dp,
        )
        DemoCaption("Inner rings run faster and in the opposite direction, so the arcs never line up.")
        DemoChipRow(
            options = listOf("1 arc", "2 arcs", "3 arcs"),
            selectedIndex = rings - 1,
            onSelect = { rings = it + 1 },
        )
    }
}

@Composable
fun RainfallLoaderDemo() {
    val colors = PlaygroundTheme.colors
    var drops by remember { mutableIntStateOf(3) }

    DemoColumn {
        RainfallLoader(
            width = 72.dp,
            height = 76.dp,
            dropCount = drops,
            dropWidth = 3.dp,
            dropLength = 18.dp,
            color = colors.accentSecondary,
        )
        DemoCaption("Streaks fade in over the first 15% of the fall and out over the last 15%.")
        DemoChipRow(
            options = listOf("3", "5", "7"),
            selectedIndex = (drops - 3) / 2,
            onSelect = { drops = 3 + it * 2 },
        )
    }
}

@Composable
fun PopsicleLoaderDemo() {
    var sizeIndex by remember { mutableIntStateOf(1) }
    val widths = listOf(45, 64, 90)

    DemoColumn {
        PopsicleLoader(width = widths[sizeIndex].dp)
        DemoCaption("Bites eat the popsicle from the top corner in steps, then the stick fades and the loop restarts.")
        DemoChipRow(
            options = listOf("45", "64", "90"),
            selectedIndex = sizeIndex,
            onSelect = { sizeIndex = it },
        )
    }
}

@Composable
fun GyroRingsLoaderDemo() {
    val colors = PlaygroundTheme.colors
    var perspectiveIndex by remember { mutableIntStateOf(1) }
    val perspectives = listOf(20f, 12f, 6f)

    DemoColumn {
        GyroRingsLoader(
            size = 112.dp,
            color = colors.accent,
            strokeWidth = 2.dp,
            perspective = perspectives[perspectiveIndex],
        )
        DemoCaption("One ring tumbles on X, the other on Y; a tighter camera distance deepens the ellipse.")
        DemoChipRow(
            options = listOf("Flat", "Default", "Deep"),
            selectedIndex = perspectiveIndex,
            onSelect = { perspectiveIndex = it },
        )
    }
}
