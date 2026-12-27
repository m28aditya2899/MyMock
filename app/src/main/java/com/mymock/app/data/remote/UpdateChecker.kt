package com.mymock.app.data.remote

import com.mymock.app.BuildConfig
import com.mymock.app.core.AppVersionComparator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

data class AppReleaseInfo(
    val latestVersion: String,
    val currentVersion: String,
    val title: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val releasePageUrl: String
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val release: AppReleaseInfo) : UpdateCheckResult
    data class UpToDate(val currentVersion: String) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

@Singleton
class UpdateChecker @Inject constructor() {

    suspend fun checkForUpdate(): UpdateCheckResult = withContext(Dispatchers.IO) {
        val currentVersion = BuildConfig.VERSION_NAME
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "MyMock-Android/$currentVersion (${BuildConfig.APPLICATION_ID})")
            }

            when (connection.responseCode) {
                HttpURLConnection.HTTP_NOT_FOUND -> {
                    // Belum ada GitHub Release yang dipublikasikan
                    return@withContext UpdateCheckResult.UpToDate(currentVersion)
                }

                HttpURLConnection.HTTP_OK -> {
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(body)
                    val tagName = json.optString("tag_name").ifBlank { return@withContext UpdateCheckResult.UpToDate(currentVersion) }
                    val latestClean = AppVersionComparator.normalize(tagName)

                    if (!AppVersionComparator.isNewer(latestClean, currentVersion)) {
                        return@withContext UpdateCheckResult.UpToDate(currentVersion)
                    }

                    val htmlUrl = json.optString("html_url").ifBlank { RELEASES_PAGE_URL }
                    val title = json.optString("name").ifBlank { "MyMock v$latestClean" }
                    val notes = json.optString("body").trim().ifBlank {
                        "Pembaruan perbaikan stabilitas dan peningkatan kinerja aplikasi."
                    }

                    var apkUrl: String? = null
                    val assets = json.optJSONArray("assets")
                    if (assets != null) {
                        for (i in 0 until assets.length()) {
                            val asset = assets.getJSONObject(i)
                            val name = asset.optString("name")
                            if (name.endsWith(".apk", ignoreCase = true)) {
                                apkUrl = asset.optString("browser_download_url")
                                break
                            }
                        }
                    }

                    UpdateCheckResult.UpdateAvailable(
                        AppReleaseInfo(
                            latestVersion = latestClean,
                            currentVersion = currentVersion,
                            title = title,
                            releaseNotes = notes,
                            downloadUrl = apkUrl?.takeIf { it.isNotBlank() } ?: htmlUrl,
                            releasePageUrl = htmlUrl
                        )
                    )
                }

                else -> UpdateCheckResult.Error(
                    "Tidak dapat terhubung ke server pembaruan (kode ${connection.responseCode})."
                )
            }
        } catch (_: Exception) {
            UpdateCheckResult.Error("Gagal memeriksa pembaruan. Pastikan koneksi internet aktif.")
        } finally {
            connection?.disconnect()
        }
    }

    companion object {
        const val RELEASES_PAGE_URL = "https://github.com/m28aditya2899/MyMock/releases"
        private const val LATEST_RELEASE_API =
            "https://api.github.com/repos/m28aditya2899/MyMock/releases/latest"
    }
}
