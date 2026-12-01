package com.nova.launcher.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import com.nova.launcher.ui.components.*
import com.nova.launcher.ui.theme.NovaColors

@Composable
fun SettingsScreen() {
    var ramGb by remember { mutableFloatStateOf(4f) }

    ScreenContainer("Settings", "RAM, Java and graphics") {
        NovaCard {
            Text("RAM allocation", style = MaterialTheme.typography.titleMedium, color = NovaColors.TextPrimary)
            Text("${ramGb.toInt()} GB", color = NovaColors.Blue)
            Slider(
                value = ramGb,
                onValueChange = { ramGb = it },
                valueRange = 1f..8f,
                steps = 6,
                colors = SliderDefaults.colors(
                    thumbColor = NovaColors.Purple,
                    activeTrackColor = NovaColors.Purple,
                    inactiveTrackColor = NovaColors.SurfaceHigh
                )
            )
            Text("Not saved yet. Persistence comes with the config module.", color = NovaColors.TextSecondary)
        }
        NovaCard {
            Text("Java", style = MaterialTheme.typography.titleMedium, color = NovaColors.TextPrimary)
            InfoRow("Runtime", "Milestone 4")
        }
        NovaCard {
            Text("Graphics", style = MaterialTheme.typography.titleMedium, color = NovaColors.TextPrimary)
            InfoRow("Renderer", "Milestone 4")
        }
    }
}
