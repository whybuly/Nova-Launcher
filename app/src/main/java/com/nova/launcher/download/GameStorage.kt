package com.nova.launcher.download

import android.content.Context
import java.io.File

object GameStorage {
    /** App-specific storage, so no storage permission is needed. */
    fun root(ctx: Context): File =
        File(ctx.getExternalFilesDir(null) ?: ctx.filesDir, "game")

    fun versionDir(ctx: Context, id: String): File = File(root(ctx), "versions/$id")

    /** True once the version JSON and client jar are on disk (libraries and assets come in Stage 2C). */
    fun isBaseDownloaded(ctx: Context, id: String): Boolean {
        val dir = versionDir(ctx, id)
        return File(dir, "$id.json").exists() && File(dir, "$id.jar").exists()
    }
}
