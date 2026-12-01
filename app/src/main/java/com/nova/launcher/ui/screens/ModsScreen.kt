package com.nova.launcher.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.nova.launcher.ui.components.*
import com.nova.launcher.ui.theme.NovaColors

@Composable
fun ModsScreen() {
    ScreenContainer("Mods", "Mod loaders and installed mods") {
        NovaCard {
            Text("Mod loaders", style = MaterialTheme.typography.titleMedium, color = NovaColors.TextPrimary)
            InfoRow("Fabric", "Milestone 6")
            InfoRow("Forge", "Milestone 6")
            InfoRow("NeoForge", "Milestone 6")
        }
        NovaCard {
            Text("Installed mods", style = MaterialTheme.typography.titleMedium, color = NovaColors.TextPrimary)
            Text("None", color = NovaColors.TextSecondary)
        }
    }
}
