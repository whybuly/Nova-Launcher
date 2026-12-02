package com.nova.launcher.download

import android.content.Context
import java.io.File

object GameStorage {
    /** App-specific storage, so no storage permission is needed. */
    fun root(ctx: Context): File =
        File(ctx.getExternalFilesDir(null) ?: ctx.filesDir, "game")

    fun versionDir(ctx: Context, id: String): File = File(root(ctx), "versions/$id")

    private fun marker(ctx: Context, id: String) = File(versionDir(ctx, id), "installed.marker")

    /** True only after every file (client, libraries, assets) finished downloading. */
    fun isInstalled(ctx: Context, id: String): Boolean = marker(ctx, id).exists()

    fun markInstalled(ctx: Context, id: String) {
        marker(ctx, id).writeText("ok")
    }
}
