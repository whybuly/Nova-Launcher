package com.nova.launcher.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.nova.launcher.ui.components.*
import com.nova.launcher.ui.theme.NovaColors

@Composable
fun ProfilesScreen() {
    ScreenContainer("Profiles", "Separate game configurations") {
        NovaCard {
            Text("No profiles yet", style = MaterialTheme.typography.titleMedium, color = NovaColors.TextPrimary)
            Text("Profile creation arrives once versions can be installed.", color = NovaColors.TextSecondary)
            GradientButton("Create profile", enabled = false)
        }
    }
}
