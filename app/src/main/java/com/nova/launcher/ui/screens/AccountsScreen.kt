package com.nova.launcher.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.nova.launcher.ui.components.*
import com.nova.launcher.ui.theme.NovaColors

@Composable
fun AccountsScreen() {
    ScreenContainer("Accounts", "Microsoft account authentication") {
        NovaCard {
            Text("No account signed in", style = MaterialTheme.typography.titleMedium, color = NovaColors.TextPrimary)
            Text("Sign-in is added in Milestone 3.", color = NovaColors.TextSecondary)
            GradientButton("Sign in with Microsoft", enabled = false)
        }
    }
}
