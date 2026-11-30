package com.feeyaz.playground.ui.demos

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.feedback.HoldToConfirmButton
import com.feeyaz.animations.feedback.SuccessCheck
import com.feeyaz.playground.ui.theme.PlaygroundTheme

@Composable
fun SuccessCheckDemo() {
    val colors = PlaygroundTheme.colors
    var checked by remember { mutableStateOf(false) }

    DemoColumn {
        SuccessCheck(
            checked = checked,
            onCheckedChange = { checked = it },
            size = 108.dp,
            accent = colors.success,
            trackColor = colors.border,
        )
        Text(
            text = if (checked) "Complete" else "Tap the ring to complete",
            style = MaterialTheme.typography.titleMedium,
            color = if (checked) colors.success else colors.textSecondary,
        )
        DemoChipRow(
            options = listOf("Reset", "Complete"),
            selectedIndex = if (checked) 1 else 0,
            onSelect = { checked = it == 1 },
        )
    }
}

@Composable
fun HoldToConfirmButtonDemo() {
    val colors = PlaygroundTheme.colors
    var confirmations by remember { mutableIntStateOf(0) }

    DemoColumn {
        HoldToConfirmButton(
            text = if (confirmations == 0) "Hold to confirm" else "Confirmed ${confirmations}×",
            holdDurationMillis = 1200,
            accent = colors.accentSecondary,
            onConfirmed = { confirmations++ },
        )
        DemoCaption("Press and hold for 1.2 seconds. Releasing early drains the progress.")
        DemoChipRow(
            options = listOf("1.2s", "0.8s", "2.0s"),
            selectedIndex = 0,
            onSelect = { },
        )
    }
}
