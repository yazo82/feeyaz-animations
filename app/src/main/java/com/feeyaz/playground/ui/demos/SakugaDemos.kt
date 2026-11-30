package com.feeyaz.playground.ui.demos

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.buttons.SakugaImpactButton
import com.feeyaz.animations.buttons.SakugaSecondaryButton
import com.feeyaz.animations.feedback.SakugaCheckbox
import com.feeyaz.animations.feedback.SakugaRadioGroup
import com.feeyaz.animations.feedback.SakugaToast
import com.feeyaz.animations.gestures.SakugaRating
import com.feeyaz.animations.gestures.SakugaSlider
import com.feeyaz.animations.loaders.SakugaProgress
import com.feeyaz.animations.misc.SakugaTextField
import com.feeyaz.animations.misc.SakugaToggle
import com.feeyaz.animations.misc.SakugaTooltip
import com.feeyaz.animations.navigation.SakugaTabs
import com.feeyaz.playground.ui.theme.PlaygroundTheme
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import kotlinx.coroutines.delay

@Composable
fun SakugaImpactButtonDemo() {
    val colors = PlaygroundTheme.colors
    var taps by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }

    LaunchedEffect(taps) {
        if (taps == 0) return@LaunchedEffect
        delay(760)
        done = true
        delay(1800)
        done = false
    }

    DemoColumn {
        SakugaImpactButton(
            text = if (taps == 0) "Confirm" else "Pressed ${taps}×",
            onClick = {
                taps++
                done = false
            },
            done = done,
        )
        DemoCaption("Press it: the button squashes flat, then inverts for a frame and throws a burst, crystals, clouds and ドン!")
        Text(
            text = "A check lands 0.76 s after the press, the way a real page confirms.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
    }
}

@Composable
fun SakugaSecondaryButtonDemo() {
    val colors = PlaygroundTheme.colors
    var taps by remember { mutableIntStateOf(0) }

    DemoColumn {
        SakugaSecondaryButton(
            text = if (taps == 0) "Cancel" else "Tapped ${taps}×",
            onClick = { taps++ },
        )
        DemoCaption("A small squash and three accent wedges at the corner. Quiet enough to sit beside the big button.")
        Text(
            text = "Try it a few times; the wedges fan off the top-right corner each tap.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
    }
}

@Composable
fun SakugaToggleDemo() {
    var checked by remember { mutableStateOf(false) }

    DemoColumn {
        SakugaToggle(
            checked = checked,
            onCheckedChange = { checked = it },
        )
        DemoCaption(if (checked) "Track flooded, knob slammed into the end, splash crown landed." else "Off. Flip it again to replay the drawing backwards.")
    }
}

@Composable
fun SakugaSliderDemo() {
    var value by remember { mutableStateOf(0.35f) }

    DemoColumn {
        SakugaSlider(
            value = value,
            onValueChange = { value = it },
            modifier = Modifier.fillMaxWidth(),
        )
        DemoCaption("Drag it fast and let go while it is moving: cumulus rolls up behind the thumb and a crescent flies ahead.")
    }
}

@Composable
fun SakugaCheckboxDemo() {
    var checked by remember { mutableStateOf(false) }

    DemoColumn {
        SakugaCheckbox(
            checked = checked,
            onCheckedChange = { checked = it },
            label = "Remember me",
        )
        DemoCaption(if (checked) "Two crescents, crystal chips, a drawn tick and ズザッ in dotted letters." else "Tick it. Unticking goes out in a small puff.")
    }
}

@Composable
fun SakugaRadioDemo() {
    var selected by remember { mutableIntStateOf(0) }
    val options = listOf("Option A", "Option B")

    DemoColumn {
        SakugaRadioGroup(
            options = options,
            selectedIndex = selected,
            onSelect = { selected = it },
        )
        DemoCaption("Picked dot springs in with a fan of wedges, two puffs and a hollow ポン.")
    }
}

@Composable
fun SakugaTextFieldDemo() {
    var text by remember { mutableStateOf("") }

    DemoColumn {
        SakugaTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = "Type something",
            modifier = Modifier.fillMaxWidth(),
        )
        DemoCaption("Focus it for wedges, then type: every key kicks dust off the caret and the box gives a little.")
    }
}

@Composable
fun SakugaTabsDemo() {
    var selected by remember { mutableIntStateOf(0) }

    DemoColumn {
        SakugaTabs(
            tabs = listOf("Home", "Profile", "Settings"),
            selectedIndex = selected,
            onSelect = { selected = it },
        )
        DemoCaption("The raised tab slides and stretches to the one you pick, then lands with wedges, a puff and speed lines.")
    }
}

@Composable
fun SakugaProgressDemo() {
    DemoColumn {
        SakugaProgress(
            progress = 0f,
            autoPlay = true,
            modifier = Modifier.fillMaxWidth(),
        )
        DemoCaption("A storm cloud rides the leading edge. Tap the stage to restart the load after it settles.")
    }
}

@Composable
fun SakugaRatingDemo() {
    var rating by remember { mutableIntStateOf(0) }

    DemoColumn {
        SakugaRating(
            value = rating,
            onValueChange = { rating = it },
        )
        DemoCaption(
            if (rating == 0) "Give it five."
            else "$rating of 5. Tap the lit star again to clear it.",
        )
    }
}

@Composable
fun SakugaToastDemo() {
    var visible by remember { mutableStateOf(false) }
    var saves by remember { mutableIntStateOf(0) }

    DemoColumn {
        DemoChipRow(
            options = listOf("Save changes"),
            selectedIndex = 0,
            onSelect = {
                saves++
                visible = true
            },
        )
        SakugaToast(
            message = if (saves == 0) "Saved successfully!" else "Saved successfully! ($saves)",
            visible = visible,
            onDismiss = { visible = false },
            modifier = Modifier.fillMaxWidth(),
        )
        DemoCaption("The toast streaks in as a smear, lands in dust with ズザッ, wobbles, then shrinks away.")
    }
}

@Composable
fun SakugaTooltipDemo() {
    DemoColumn {
        SakugaTooltip(hint = "Tap the ? for a hint")
        DemoCaption("The hint springs out like a speech bubble with puffs either side, a ring and a hollow カチッ.")
    }
}
