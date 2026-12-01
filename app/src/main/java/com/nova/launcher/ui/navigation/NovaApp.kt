package com.nova.launcher.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nova.launcher.ui.screens.*
import com.nova.launcher.ui.theme.NovaColors

private data class Dest(val route: String, val label: String, val icon: ImageVector)

private val destinations = listOf(
    Dest("home", "Home", Icons.Filled.Home),
    Dest("versions", "Versions", Icons.Filled.Download),
    Dest("accounts", "Accounts", Icons.Filled.Person),
    Dest("mods", "Mods", Icons.Filled.Extension),
    Dest("settings", "Settings", Icons.Filled.Settings),
    Dest("profiles", "Profiles", Icons.Filled.Folder)
)

@Composable
fun NovaApp() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val current = entry?.destination?.route

    Scaffold(
        containerColor = NovaColors.Background,
        bottomBar = {
            NavigationBar(containerColor = NovaColors.Surface) {
                destinations.forEach { d ->
                    NavigationBarItem(
                        selected = current == d.route,
                        onClick = {
                            nav.navigate(d.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(d.icon, contentDescription = d.label) },
                        label = { Text(d.label, maxLines = 1) },
                        alwaysShowLabel = false,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NovaColors.Purple,
                            selectedTextColor = NovaColors.Purple,
                            indicatorColor = NovaColors.SurfaceHigh,
                            unselectedIconColor = NovaColors.TextSecondary,
                            unselectedTextColor = NovaColors.TextSecondary
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn(tween(220)) },
            exitTransition = { fadeOut(tween(220)) }
        ) {
            composable("home") { HomeScreen() }
            composable("versions") { VersionsScreen() }
            composable("accounts") { AccountsScreen() }
            composable("mods") { ModsScreen() }
            composable("settings") { SettingsScreen() }
            composable("profiles") { ProfilesScreen() }
        }
    }
}
