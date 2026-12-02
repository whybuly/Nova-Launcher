package com.nova.launcher.versions

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class MinecraftVersion(
    val id: String,
    val type: String,
    val url: String,
    val sha1: String,
    val releaseTime: String
)

data class VersionManifest(
    val latestRelease: String,
    val latestSnapshot: String,
    val versions: List<MinecraftVersion>
)

object VersionRepository {
    private const val MANIFEST_URL =
        "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"

    suspend fun fetchManifest(): VersionManifest = withContext(Dispatchers.IO) {
        val conn = URL(MANIFEST_URL).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 15_000
            if (conn.responseCode != 200) throw IOException("HTTP ${conn.responseCode}")
            parse(conn.inputStream.bufferedReader().use { it.readText() })
        } finally {
            conn.disconnect()
        }
    }

    fun parse(json: String): VersionManifest {
        val root = JSONObject(json)
        val latest = root.getJSONObject("latest")
        val arr = root.getJSONArray("versions")
        val list = (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            MinecraftVersion(
                id = o.getString("id"),
                type = o.getString("type"),
                url = o.getString("url"),
                sha1 = o.getString("sha1"),
                releaseTime = o.getString("releaseTime")
            )
        }
        return VersionManifest(latest.getString("release"), latest.getString("snapshot"), list)
    }
}
