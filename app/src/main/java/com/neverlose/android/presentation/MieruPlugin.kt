package com.neverlose.android.presentation

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.neverlose.android.BuildConfig
import java.io.File

object MieruPlugin {
    const val PACKAGE = "moe.matsuri.exe.mieru"
    private const val ASSET = "mieru/mieru-plugin-3.40.0-arm64-v8a.apk"

    fun isBundled(context: Context): Boolean =
        "arm64-v8a" in android.os.Build.SUPPORTED_ABIS && runCatching {
            context.assets.open(ASSET).use { true }
        }.getOrDefault(false)

    fun isInstalled(context: Context): Boolean = try {
        context.packageManager.getPackageInfo(PACKAGE, 0)
        true
    } catch (_: Exception) {
        false
    }

    fun install(context: Context) {
        val app = context.applicationContext
        val file = File(app.cacheDir, "mieru-plugin-3.40.0-arm64-v8a.apk")
        if (!file.exists()) {
            app.assets.open(ASSET).use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
        }
        val uri = FileProvider.getUriForFile(app, BuildConfig.APPLICATION_ID + ".cache", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        app.startActivity(intent)
    }
}
