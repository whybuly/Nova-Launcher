package com.nova.launcher.download

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

object FileDownloader {

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }

    fun sha1Of(file: File): String {
        val md = MessageDigest.getInstance("SHA-1")
        file.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().toHex()
    }

    /** Downloads [url] to [dest], verifying SHA-1 when given. Skips if a valid file already exists. */
    suspend fun download(
        url: String,
        dest: File,
        sha1: String?,
        onBytes: (Long) -> Unit = {}
    ) = withContext(Dispatchers.IO) {
        if (sha1 != null && dest.exists() && sha1Of(dest).equals(sha1, ignoreCase = true)) {
            return@withContext
        }
        dest.parentFile?.mkdirs()
        val part = File(dest.path + ".part")
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            if (conn.responseCode != 200) throw IOException("HTTP ${conn.responseCode} for ${dest.name}")
            val md = MessageDigest.getInstance("SHA-1")
            conn.inputStream.use { input ->
                part.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        md.update(buf, 0, n)
                        onBytes(n.toLong())
                        ensureActive()
                    }
                }
            }
            if (sha1 != null && !md.digest().toHex().equals(sha1, ignoreCase = true)) {
                part.delete()
                throw IOException("Hash mismatch for ${dest.name}")
            }
            if (dest.exists()) dest.delete()
            if (!part.renameTo(dest)) throw IOException("Could not save ${dest.name}")
        } finally {
            conn.disconnect()
        }
    }
}
