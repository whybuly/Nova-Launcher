package com.nova.launcher.download

import android.content.Context
import com.nova.launcher.versions.MinecraftVersion
import org.json.JSONObject
import java.io.File
import java.io.IOException

object VersionInstaller {

    suspend fun install(
        ctx: Context,
        v: MinecraftVersion,
        onProgress: (stage: String, fraction: Float) -> Unit
    ) {
        val root = GameStorage.root(ctx)
        val dir = GameStorage.versionDir(ctx, v.id)
        val jsonFile = File(dir, "${v.id}.json")

        onProgress("Fetching version info", 0f)
        FileDownloader.download(v.url, jsonFile, v.sha1)
        val json = JSONObject(jsonFile.readText())

        val client = json.optJSONObject("downloads")?.optJSONObject("client")
            ?: throw IOException("No client download listed for ${v.id}")
        val assetIndex = json.optJSONObject("assetIndex")
            ?: throw IOException("No asset index listed for ${v.id}")

        val clientSize = client.optLong("size", 0L)
        var done = 0L
        onProgress("Downloading game client", 0.05f)
        FileDownloader.download(
            client.getString("url"),
            File(dir, "${v.id}.jar"),
            client.getString("sha1")
        ) { n ->
            done += n
            if (clientSize > 0) onProgress("Downloading game client", 0.05f + 0.9f * done / clientSize)
        }

        onProgress("Downloading asset index", 0.95f)
        FileDownloader.download(
            assetIndex.getString("url"),
            File(root, "assets/indexes/${assetIndex.getString("id")}.json"),
            assetIndex.getString("sha1")
        )
        onProgress("Done", 1f)
    }
}
