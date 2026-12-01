package com.nova.launcher.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.nova.launcher.ui.components.*
import com.nova.launcher.ui.theme.NovaColors

@Composable
fun HomeScreen() {
    ScreenContainer("Nova", "Your Minecraft Java launcher") {
        NovaCard {
            Text("Ready to play", style = MaterialTheme.typography.titleMedium, color = NovaColors.TextPrimary)
            Text("No version installed yet", color = NovaColors.TextSecondary)
            GradientButton("Launch", enabled = false)
            Text("Game launching arrives in Milestone 5.", color = NovaColors.TextSecondary)
        }
        NovaCard {
            Text("Recently played", style = MaterialTheme.typography.titleMedium, color = NovaColors.TextPrimary)
            Text("Nothing played yet", color = NovaColors.TextSecondary)
        }
    }
}
