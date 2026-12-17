package com.example.infrastructure

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.util.Locale

data class AppReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val releasePageUrl: String,
    val apkDownloadUrl: String,
    val publishedAt: String,
    val apkFileName: String = "",
    val apkSizeBytes: Long? = null,
    val checksumsUrl: String = ""
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val release: AppReleaseInfo) : UpdateCheckResult
    data class UpToDate(val latestVersion: String) : UpdateCheckResult
    data object RepoNotConfigured : UpdateCheckResult
    data object Offline : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

object AppUpdateChecker {

    private val repoSlugRegex = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")
    private val trustedGitHubHosts = setOf(
        "github.com",
        "www.github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com"
    )

    internal data class ReleaseAssetMeta(
        val name: String,
        val downloadUrl: String,
        val sizeBytes: Long?
    )

    /**
     * Accepts either "owner/repo" or a full GitHub URL like "https://github.com/owner/repo(.git)".
     * Returns normalized "owner/repo" or null if invalid.
     */
    fun normalizeGitHubRepo(rawInput: String): String? {
        val trimmed = rawInput.trim().trimEnd('/')
        if (trimmed.isEmpty()) return null

        val withoutPrefix = trimmed
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .removePrefix("www.github.com/")
            .removeSuffix(".git")
            .trim('/')

        val parts = withoutPrefix.split('/').filter { it.isNotBlank() }
        if (parts.size < 2) return null
        val slug = "${parts[0]}/${parts[1]}"
        return if (repoSlugRegex.matches(slug)) slug else null
    }

    /**
     * Strict HTTPS allowlist check for GitHub release and asset download URLs.
     */
    fun isTrustedGitHubHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (!trimmed.startsWith("https://")) return false
        return runCatching {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase(Locale.ROOT)
            val host = uri.host?.lowercase(Locale.ROOT)
            scheme == "https" && host != null && host in trustedGitHubHosts
        }.getOrDefault(false)
    }

    /**
     * Compares semantic versions like "v1.0.2" vs "1.0.0" or "1.10.0" vs "1.2.9".
     * Returns true strictly when [latest] is newer than [current].
     */
    fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = parseVersionParts(latest)
        val currentParts = parseVersionParts(current)
        if (latestParts.isEmpty() || currentParts.isEmpty()) return false

        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }

    internal fun cleanVersionName(raw: String): String {
        return raw.trim().removePrefix("v").removePrefix("V").trim()
    }

    private fun parseVersionParts(version: String): List<Int> {
        val cleaned = cleanVersionName(version)
            .substringBefore('-')
            .substringBefore('+')
        if (cleaned.isBlank()) return emptyList()
        return cleaned.split('.').mapNotNull { segment ->
            segment.takeWhile { it.isDigit() }.toIntOrNull()
        }
    }

    internal fun selectBestDownloadUrl(
        assets: List<Pair<String, String>>,
        releasePageUrl: String
    ): String? {
        val meta = assets.map { (name, url) -> ReleaseAssetMeta(name, url, null) }
        return selectBestAsset(meta, releasePageUrl)?.downloadUrl
    }

    internal fun selectBestAsset(
        assets: List<ReleaseAssetMeta>,
        releasePageUrl: String
    ): ReleaseAssetMeta? {
        var preferredReleaseApk: ReleaseAssetMeta? = null
        var nonDebugApk: ReleaseAssetMeta? = null
        var anyApk: ReleaseAssetMeta? = null

        for (asset in assets) {
            val name = asset.name.lowercase(Locale.ROOT)
            val downloadUrl = asset.downloadUrl.trim()
            if (!isTrustedGitHubHttpsUrl(downloadUrl)) continue
            val sanitized = asset.copy(downloadUrl = downloadUrl)
            when {
                name.endsWith("-release.apk") -> {
                    preferredReleaseApk = sanitized
                    break
                }
                name.endsWith(".apk") && !name.contains("debug") && nonDebugApk == null -> {
                    nonDebugApk = sanitized
                }
                name.endsWith(".apk") && anyApk == null -> {
                    anyApk = sanitized
                }
            }
        }

        val selected = preferredReleaseApk ?: nonDebugApk ?: anyApk
        if (selected != null) return selected

        val safePage = releasePageUrl.trim()
        return if (isTrustedGitHubHttpsUrl(safePage)) {
            ReleaseAssetMeta(name = "", downloadUrl = safePage, sizeBytes = null)
        } else {
            null
        }
    }

    /**
     * Converts raw GitHub release markdown into concise, readable bullet points.
     */
    fun parseReleaseNotesBullets(rawNotes: String, maxItems: Int = 8): List<String> {
        if (rawNotes.isBlank()) return emptyList()
        return rawNotes
            .lineSequence()
            .map { it.trim() }
            .filter { line ->
                line.isNotBlank() &&
                    !line.startsWith("---") &&
                    !line.startsWith("```") &&
                    !line.startsWith("<!--")
            }
            .map { line ->
                line
                    .replace(Regex("^#+\\s*"), "")
                    .replace(Regex("^[-*•+]\\s*"), "")
                    .replace(Regex("^\\d+[.)]\\s*"), "")
                    .replace("**", "")
                    .replace("__", "")
                    .replace("`", "")
                    .trim()
            }
            .filter { it.isNotBlank() && it.length >= 2 }
            .distinct()
            .take(maxItems)
            .map { if (it.length > 180) it.take(177).trimEnd() + "…" else it }
            .toList()
    }

    fun formatFileSize(bytes: Long?): String? {
        if (bytes == null || bytes <= 0L) return null
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) {
            String.format(Locale.US, "%.1f MB", mb)
        } else {
            val kb = (bytes / 1024.0).coerceAtLeast(1.0)
            String.format(Locale.US, "%.0f KB", kb)
        }
    }

    fun formatPublishedDateShort(isoPublishedAt: String): String? {
        val datePart = isoPublishedAt.trim().take(10)
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(datePart)) return null
        val parts = datePart.split('-')
        val year = parts[0]
        val monthIdx = parts[1].toIntOrNull()?.minus(1) ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val monthName = months.getOrNull(monthIdx) ?: return null
        return "$day $monthName $year"
    }

    internal fun parseReleaseJson(jsonBody: String): AppReleaseInfo? {
        val root = JSONObject(jsonBody)
        val tagName = root.optString("tag_name").trim()
        if (tagName.isBlank()) return null

        val versionName = cleanVersionName(tagName)
        val releaseTitle = root.optString("name").trim().ifBlank { "JomaKhoroch $tagName" }
        val releaseNotes = root.optString("body").trim()
        val releasePageUrl = root.optString("html_url").trim()
        val publishedAt = root.optString("published_at").trim()

        val assetMetas = mutableListOf<ReleaseAssetMeta>()
        val assets = root.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val rawSize = asset.optLong("size", -1L)
                assetMetas.add(
                    ReleaseAssetMeta(
                        name = asset.optString("name"),
                        downloadUrl = asset.optString("browser_download_url"),
                        sizeBytes = rawSize.takeIf { it > 0L }
                    )
                )
            }
        }

        val selectedAsset = selectBestAsset(assetMetas, releasePageUrl) ?: return null
        val safePageUrl = releasePageUrl.takeIf { isTrustedGitHubHttpsUrl(it) } ?: selectedAsset.downloadUrl
        val checksumsUrl = assetMetas.firstOrNull {
            it.name.equals("SHA256SUMS.txt", ignoreCase = true) ||
                it.name.endsWith("sha256sums.txt", ignoreCase = true)
        }?.downloadUrl?.takeIf { isTrustedGitHubHttpsUrl(it) } ?: ""

        return AppReleaseInfo(
            tagName = tagName,
            versionName = versionName,
            releaseTitle = releaseTitle,
            releaseNotes = releaseNotes,
            releasePageUrl = safePageUrl,
            apkDownloadUrl = selectedAsset.downloadUrl,
            publishedAt = publishedAt,
            apkFileName = selectedAsset.name,
            apkSizeBytes = selectedAsset.sizeBytes,
            checksumsUrl = checksumsUrl
        )
    }

    suspend fun checkLatestGitHubRelease(
        repoInput: String,
        currentVersion: String
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val slug = normalizeGitHubRepo(repoInput) ?: return@withContext UpdateCheckResult.RepoNotConfigured
        val endpoint = "https://api.github.com/repos/$slug/releases/latest"

        var connection: HttpURLConnection? = null
        try {
            connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "JomaKhoroch-Android/$currentVersion")
            }

            val responseCode = connection.responseCode
            when (responseCode) {
                HttpURLConnection.HTTP_OK -> {
                    val body = BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
                    val release = parseReleaseJson(body)
                        ?: return@withContext UpdateCheckResult.Error("Invalid release metadata")
                    if (isNewerVersion(release.versionName, currentVersion)) {
                        UpdateCheckResult.UpdateAvailable(release)
                    } else {
                        UpdateCheckResult.UpToDate(release.versionName)
                    }
                }
                HttpURLConnection.HTTP_NOT_FOUND -> {
                    UpdateCheckResult.Error("NO_RELEASE_FOUND")
                }
                403 -> {
                    UpdateCheckResult.Error("RATE_LIMITED")
                }
                else -> {
                    UpdateCheckResult.Error("HTTP_$responseCode")
                }
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.localizedMessage ?: "NETWORK_ERROR")
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Google Play policy-compliant update handoff:
     * Opens the verified HTTPS GitHub release or APK download URL in the system browser
     * without declaring REQUEST_INSTALL_PACKAGES or executing external binaries inside the app.
     */
    fun openUpdateInBrowser(context: Context, url: String): Boolean {
        val sanitized = url.trim()
        if (!isTrustedGitHubHttpsUrl(sanitized)) return false
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(sanitized)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
