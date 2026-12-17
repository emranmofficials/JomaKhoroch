package com.example.infrastructure

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * In-app APK update download + install for GitHub-distributed builds.
 *
 * Flow: stream-download the release APK to cache/updates while computing its
 * SHA-256, optionally verify against the published SHA256SUMS.txt, then hand
 * the file to the system installer via FileProvider. Requires the user to
 * grant "install unknown apps" for this app on Android 8+.
 *
 * Note: this deliberately bypasses the Google Play self-update path; it is
 * intended for GitHub/direct distribution builds only.
 */
object AppUpdateInstaller {

    fun canInstallPackages(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()

    fun openInstallPermissionSettings(context: Context): Boolean {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    /**
     * Fetches the expected SHA-256 hex for [apkFileName] from the release's
     * SHA256SUMS.txt asset. Returns null when unavailable or unparsable.
     */
    suspend fun fetchExpectedChecksum(checksumsUrl: String, apkFileName: String): String? =
        withContext(Dispatchers.IO) {
            if (checksumsUrl.isBlank() || !AppUpdateChecker.isTrustedGitHubHttpsUrl(checksumsUrl)) {
                return@withContext null
            }
            runCatching {
                val connection = (URL(checksumsUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    setRequestProperty("User-Agent", "JomaKhoroch-Android")
                }
                try {
                    if (connection.responseCode != HttpURLConnection.HTTP_OK) return@runCatching null
                    connection.inputStream.bufferedReader().useLines { lines ->
                        lines.firstNotNullOfOrNull { line ->
                            val parts = line.trim().split(Regex("\\s+"))
                            if (parts.size >= 2) {
                                val hash = parts[0]
                                val name = parts[1].trimStart('*')
                                val nameMatches = apkFileName.isBlank() ||
                                    name.equals(apkFileName, ignoreCase = true) ||
                                    name.endsWith(apkFileName, ignoreCase = true)
                                if (hash.length == 64 && nameMatches) hash.lowercase() else null
                            } else null
                        }
                    }
                } finally {
                    connection.disconnect()
                }
            }.getOrNull()
        }

    /**
     * Downloads [url] into cache/updates, reporting whole-percent progress
     * ([onProgress] receives -1 while the total size is unknown).
     * Returns the finished file together with its lowercase SHA-256 hex.
     */
    suspend fun downloadApk(
        context: Context,
        url: String,
        fileName: String,
        onProgress: (Int) -> Unit
    ): Result<Pair<File, String>> = withContext(Dispatchers.IO) {
        if (!AppUpdateChecker.isTrustedGitHubHttpsUrl(url)) {
            return@withContext Result.failure(IllegalArgumentException("Untrusted download URL"))
        }
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val safeName = fileName.ifBlank { "jomakhoroch-update.apk" }
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
        val target = File(dir, safeName)
        val temp = File(dir, "$safeName.tmp")
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 60_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "JomaKhoroch-Android")
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IllegalStateException("HTTP_$code"))
            }
            val total = connection.contentLengthLong
            val digest = MessageDigest.getInstance("SHA-256")
            var downloaded = 0L
            var lastPercent = -1
            connection.inputStream.use { input ->
                temp.outputStream().use { out ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        out.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        downloaded += read
                        if (total > 0L) {
                            val percent = ((downloaded * 100L) / total).toInt()
                            if (percent != lastPercent) {
                                lastPercent = percent
                                onProgress(percent)
                            }
                        } else if (lastPercent != -1) {
                            lastPercent = -1
                            onProgress(-1)
                        }
                    }
                }
            }
            if (target.exists()) target.delete()
            temp.renameTo(target)
            onProgress(100)
            val shaHex = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xFF) }
            Result.success(target to shaHex)
        } catch (e: Exception) {
            temp.delete()
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    /** Hands [file] to the Android system installer. Returns false if no handler/permission. */
    fun installApk(context: Context, file: File): Boolean {
        if (!file.exists()) return false
        val uri = runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }.getOrNull() ?: return false
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
