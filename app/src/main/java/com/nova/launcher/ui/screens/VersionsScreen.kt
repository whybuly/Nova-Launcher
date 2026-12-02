package com.nova.launcher.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nova.launcher.download.GameStorage
import com.nova.launcher.download.VersionInstaller
import com.nova.launcher.ui.components.GradientButton
import com.nova.launcher.ui.components.NovaCard
import com.nova.launcher.ui.theme.NovaColors
import com.nova.launcher.versions.MinecraftVersion
import com.nova.launcher.versions.VersionManifest
import com.nova.launcher.versions.VersionRepository
import kotlinx.coroutines.launch

private enum class VersionFilter(val label: String) {
    Release("Release"), Snapshot("Snapshot"), Old("Old");

    fun matches(v: MinecraftVersion) = when (this) {
        Release -> v.type == "release"
        Snapshot -> v.type == "snapshot"
        Old -> v.type == "old_beta" || v.type == "old_alpha"
    }
}

@Composable
fun VersionsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var manifest by remember { mutableStateOf<VersionManifest?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var reloadKey by remember { mutableIntStateOf(0) }
    var filter by remember { mutableStateOf(VersionFilter.Release) }

    var installingId by remember { mutableStateOf<String?>(null) }
    var stage by remember { mutableStateOf("") }
    var fraction by remember { mutableFloatStateOf(0f) }
    var installError by remember { mutableStateOf<String?>(null) }
    var tick by remember { mutableIntStateOf(0) }

    LaunchedEffect(reloadKey) {
        loading = true
        error = null
        try {
            manifest = VersionRepository.fetchManifest()
        } catch (e: Exception) {
            error = e.message ?: "Network error"
        }
        loading = false
    }

    fun startInstall(v: MinecraftVersion) {
        if (installingId != null) return
        installingId = v.id
        installError = null
        fraction = 0f
        stage = "Starting"
        scope.launch {
            try {
                VersionInstaller.install(context, v) { s, f ->
                    stage = s
                    fraction = f.coerceIn(0f, 1f)
                }
            } catch (e: Exception) {
                installError = "${v.id}: ${e.message ?: "download failed"}"
            }
            installingId = null
            tick++
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Versions", style = MaterialTheme.typography.headlineMedium, color = NovaColors.TextPrimary)
        val m = manifest
        Text(
            if (m != null) "Latest release ${m.latestRelease} · snapshot ${m.latestSnapshot}"
            else "Official Mojang version list",
            color = NovaColors.TextSecondary
        )

        installError?.let {
            Text(it, color = NovaColors.Blue)
        }

        when {
            loading -> Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
                CircularProgressIndicator(color = NovaColors.Purple)
            }
            error != null -> NovaCard {
                Text("Couldn't load versions", style = MaterialTheme.typography.titleMedium, color = NovaColors.TextPrimary)
                Text(error ?: "", color = NovaColors.TextSecondary)
                GradientButton("Retry", onClick = { reloadKey++ })
            }
            m != null -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VersionFilter.values().forEach { f ->
                        FilterChip(
                            selected = filter == f,
                            onClick = { filter = f },
                            label = { Text(f.label) }
                        )
                    }
                }
                val shown = m.versions.filter { filter.matches(it) }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(shown, key = { it.id }) { v ->
                        val downloaded = remember(tick, v.id) { GameStorage.isInstalled(context, v.id) }
                        Box(
                            Modifier.clickable(enabled = installingId == null && !downloaded) {
                                startInstall(v)
                            }
                        ) {
                            NovaCard {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(v.id, style = MaterialTheme.typography.titleMedium, color = NovaColors.TextPrimary)
                                    Text(v.releaseTime.take(10), color = NovaColors.TextSecondary)
                                }
                                if (installingId == v.id) {
                                    LinearProgressIndicator(
                                        progress = { fraction },
                                        modifier = Modifier.fillMaxWidth(),
                                        color = NovaColors.Purple,
                                        trackColor = NovaColors.SurfaceHigh
                                    )
                                    Text(stage, color = NovaColors.TextSecondary)
                                } else if (downloaded) {
                                    val mb = java.io.File(GameStorage.versionDir(context, v.id), "${v.id}.jar").length() / (1024 * 1024) 
                                    Text("Installed · client ${mb} MB", color = NovaColors.Blue)
                                } else {
                                    Text("Tap to download", color = NovaColors.TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
