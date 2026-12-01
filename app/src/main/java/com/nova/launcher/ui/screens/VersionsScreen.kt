package com.nova.launcher.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.nova.launcher.ui.components.*
import com.nova.launcher.ui.theme.NovaColors

@Composable
fun VersionsScreen() {
    ScreenContainer("Versions", "Browse and install Minecraft Java versions") {
        NovaCard {
            Text("Version list unavailable", style = MaterialTheme.typography.titleMedium, color = NovaColors.TextPrimary)
            Text(
                "Versions will load from Mojang's official manifest in Milestone 2.",
                color = NovaColors.TextSecondary
            )
        }
    }
}
