package com.nova.launcher.download

import android.content.Context
import com.nova.launcher.versions.MinecraftVersion
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

object VersionInstaller {
    private const val ASSET_URL = "https://resources.download.minecraft.net"

    private data class Task(val url: String, val dest: File, val sha1: String)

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

        // Client jar: 0% - 10%
        val clientSize = client.optLong("size", 0L)
        var done = 0L
        FileDownloader.download(
            client.getString("url"),
            File(dir, "${v.id}.jar"),
            client.getString("sha1")
        ) { n ->
            done += n
            if (clientSize > 0) onProgress("Downloading game client", 0.1f * done / clientSize)
        }

        // Asset index: 10%
        onProgress("Downloading asset index", 0.1f)
        val indexFile = File(root, "assets/indexes/${assetIndex.getString("id")}.json")
        FileDownloader.download(assetIndex.getString("url"), indexFile, assetIndex.getString("sha1"))

        // Libraries: 12% - 30%
        downloadAll("Downloading libraries", collectLibraries(json, root), 0.12f, 0.30f, onProgress)

        // Assets: 30% - 100%
        val objects = JSONObject(indexFile.readText()).getJSONObject("objects")
        val assets = objects.keys().asSequence().map { name ->
            val hash = objects.getJSONObject(name).getString("hash")
            val prefix = hash.substring(0, 2)
            Task("$ASSET_URL/$prefix/$hash", File(root, "assets/objects/$prefix/$hash"), hash)
        }.toList()
        downloadAll("Downloading assets", assets, 0.30f, 1f, onProgress)

        GameStorage.markInstalled(ctx, v.id)
        onProgress("Done", 1f)
    }

    private fun collectLibraries(json: JSONObject, root: File): List<Task> {
        val arr = json.optJSONArray("libraries") ?: return emptyList()
        val out = ArrayList<Task>()
        for (i in 0 until arr.length()) {
            val lib = arr.getJSONObject(i)
            if (!allowed(lib.optJSONArray("rules"))) continue
            val art = lib.optJSONObject("downloads")?.optJSONObject("artifact") ?: continue
            val url = art.optString("url")
            val path = art.optString("path")
            if (url.isBlank() || path.isBlank()) continue
            // Desktop native jars are useless on Android; Milestone 4 supplies Android natives.
            if (path.contains("natives-")) continue
            out.add(Task(url, File(root, "libraries/$path"), art.getString("sha1")))
        }
        return out
    }

    /** Mojang library rules, evaluated as if on Linux. */
    private fun allowed(rules: JSONArray?): Boolean {
        if (rules == null || rules.length() == 0) return true
        var ok = false
        for (i in 0 until rules.length()) {
            val r = rules.getJSONObject(i)
            val os = r.optJSONObject("os")
            val applies = os == null || os.optString("name") == "linux"
            if (applies) ok = r.getString("action") == "allow"
        }
        return ok
    }

    private suspend fun downloadAll(
        label: String,
        tasks: List<Task>,
        from: Float,
        to: Float,
        onProgress: (String, Float) -> Unit
    ) {
        if (tasks.isEmpty()) return
        val sem = Semaphore(8)
        val count = AtomicInteger(0)
        coroutineScope {
            tasks.map { t ->
                async {
                    sem.withPermit { FileDownloader.download(t.url, t.dest, t.sha1) }
                    val n = count.incrementAndGet()
                    onProgress("$label ($n/${tasks.size})", from + (to - from) * n / tasks.size)
                }
            }.awaitAll()
        }
    }
}
