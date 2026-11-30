package com.feeyaz.playground.ui.demos

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.text.ChromeText
import com.feeyaz.animations.text.ExtrudedText
import com.feeyaz.animations.text.KineticHeadline
import com.feeyaz.animations.text.LongShadowText
import com.feeyaz.animations.text.NeonGlowText
import com.feeyaz.animations.text.RainbowText
import com.feeyaz.animations.text.ReflectionText
import com.feeyaz.animations.text.ScrambleText
import com.feeyaz.animations.text.ShimmerText
import com.feeyaz.animations.text.TypewriterText
import com.feeyaz.animations.text.WaveText
import com.feeyaz.playground.ui.theme.PlaygroundTheme

@Composable
fun KineticHeadlineDemo() {
    val colors = PlaygroundTheme.colors
    var text by rememberSaveable { mutableStateOf("Motion, tuned.") }
    var playKey by remember { mutableIntStateOf(0) }

    DemoColumn {
        KineticHeadline(
            text = text.ifBlank { "Motion, tuned." },
            playKey = playKey,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = text,
            onValueChange = { text = it.take(28) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Headline") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            textStyle = MaterialTheme.typography.bodyMedium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.border,
                focusedLabelColor = colors.accent,
                unfocusedLabelColor = colors.textSecondary,
                cursorColor = colors.accent,
                focusedContainerColor = colors.surfaceElevated,
                unfocusedContainerColor = colors.surfaceElevated,
            ),
        )
        DemoChipRow(
            options = listOf("Replay", "Feeyaz", "Spring it"),
            selectedIndex = 0,
            onSelect = {
                if (it == 0) playKey++ else text = if (it == 1) "Feeyaz" else "Spring it"
            },
        )
    }
}

@Composable
fun ShimmerTextDemo() {
    val colors = PlaygroundTheme.colors
    var index by remember { mutableIntStateOf(0) }
    val samples = listOf("Ship the motion.", "Native by default.", "Feeyaz")

    DemoColumn {
        ShimmerText(
            text = samples[index],
            style = MaterialTheme.typography.displayMedium.copy(
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
            ),
            baseColor = colors.textSecondary,
            highlightColor = colors.textPrimary,
        )
        DemoCaption("A gradient band sweeps the glyphs while the layout stays completely still.")
        DemoChipRow(
            options = listOf("Ship", "Native", "Feeyaz"),
            selectedIndex = index,
            onSelect = { index = it },
        )
    }
}

@Composable
fun NeonGlowTextDemo() {
    var index by remember { mutableIntStateOf(0) }
    val samples = listOf("NEON", "OPEN", "Feeyaz")

    DemoColumn {
        NeonGlowText(text = samples[index])
        DemoCaption("Four shadow layers build the tube and halo; two short dropouts keep the sign buzzing.")
        DemoChipRow(
            options = listOf("Neon", "Open", "Feeyaz"),
            selectedIndex = index,
            onSelect = { index = it },
        )
    }
}

@Composable
fun WaveTextDemo() {
    var index by remember { mutableIntStateOf(0) }
    val samples = listOf("WAVE", "Tidal", "Feeyaz")

    DemoColumn {
        WaveText(text = samples[index], amplitude = 8.dp)
        DemoCaption("Each letter samples the same cycle with a small phase offset, so the motion ripples.")
        DemoChipRow(
            options = listOf("Wave", "Tidal", "Feeyaz"),
            selectedIndex = index,
            onSelect = { index = it },
        )
    }
}

@Composable
fun ChromeTextDemo() {
    var index by remember { mutableIntStateOf(0) }
    val samples = listOf("CHROME", "METAL", "Feeyaz")

    DemoColumn {
        ChromeText(text = samples[index])
        DemoCaption("A 260%-wide gradient band slides across the glyphs, then holds before the next pass.")
        DemoChipRow(
            options = listOf("Chrome", "Metal", "Feeyaz"),
            selectedIndex = index,
            onSelect = { index = it },
        )
    }
}

@Composable
fun ScrambleTextDemo() {
    var index by remember { mutableIntStateOf(0) }
    val samples = listOf("DECODER", "CIPHER", "Feeyaz")

    DemoColumn {
        ScrambleText(text = samples[index])
        DemoCaption("Characters resolve left to right, hold while the word is readable, then scramble again.")
        DemoChipRow(
            options = listOf("Decoder", "Cipher", "Feeyaz"),
            selectedIndex = index,
            onSelect = { index = it },
        )
    }
}

@Composable
fun ExtrudedTextDemo() {
    var index by remember { mutableIntStateOf(0) }
    val samples = listOf("DEPTH", "BLOCK", "Feeyaz")

    DemoColumn {
        ExtrudedText(text = samples[index])
        DemoCaption("Six offset copies darken away from the face while the whole word rocks on its axis.")
        DemoChipRow(
            options = listOf("Depth", "Block", "Feeyaz"),
            selectedIndex = index,
            onSelect = { index = it },
        )
    }
}

@Composable
fun LongShadowTextDemo() {
    var index by remember { mutableIntStateOf(0) }
    val samples = listOf("SHADOW", "SUNDIAL", "Feeyaz")

    DemoColumn {
        LongShadowText(text = samples[index])
        DemoCaption("Three shadow copies rotate around the letters once every five seconds.")
        DemoChipRow(
            options = listOf("Shadow", "Sundial", "Feeyaz"),
            selectedIndex = index,
            onSelect = { index = it },
        )
    }
}

@Composable
fun ReflectionTextDemo() {
    var index by remember { mutableIntStateOf(0) }
    val samples = listOf("MIRROR", "STILL", "Feeyaz")

    DemoColumn {
        ReflectionText(text = samples[index])
        DemoCaption("A flipped copy fades through a gradient brush while the pair floats on a slow cosine.")
        DemoChipRow(
            options = listOf("Mirror", "Still", "Feeyaz"),
            selectedIndex = index,
            onSelect = { index = it },
        )
    }
}

@Composable
fun TypewriterTextDemo() {
    var index by remember { mutableIntStateOf(0) }
    val samples = listOf("TYPEWRITER", "Native motion.", "Feeyaz")

    DemoColumn {
        TypewriterText(text = samples[index])
        DemoCaption("Characters reveal on a stepped schedule while the caret blinks on its own faster cycle.")
        DemoChipRow(
            options = listOf("Typewriter", "Sentence", "Feeyaz"),
            selectedIndex = index,
            onSelect = { index = it },
        )
    }
}

@Composable
fun RainbowTextDemo() {
    var index by remember { mutableIntStateOf(0) }
    val samples = listOf("SPECTRUM", "PRISMA", "Feeyaz")

    DemoColumn {
        RainbowText(text = samples[index])
        DemoCaption("Every letter starts 42° further around the spectrum and the whole set drifts a full turn.")
        DemoChipRow(
            options = listOf("Spectrum", "Prisma", "Feeyaz"),
            selectedIndex = index,
            onSelect = { index = it },
        )
    }
}
