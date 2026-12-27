package com.mymock.app.data.remote

import com.mymock.app.BuildConfig
import com.mymock.app.core.CoordinateParser
import com.mymock.app.domain.model.SearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NominatimGeocoder @Inject constructor() {

    suspend fun search(query: String): List<SearchResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        // 1. Instant direct coordinate parsing (works even offline)
        CoordinateParser.parse(trimmed)?.let { point ->
            return@withContext listOf(
                SearchResult(
                    title = point.label,
                    subtitle = "Arahkan peta ke titik koordinat ini",
                    latitude = point.latitude,
                    longitude = point.longitude,
                    isDirectCoordinate = true
                )
            )
        }

        if (trimmed.length < 2) return@withContext emptyList()

        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val endpoint = "https://nominatim.openstreetmap.org/search?q=$encoded&format=jsonv2&limit=8&addressdetails=1"
        val body = fetchJson(endpoint) ?: return@withContext emptyList()

        try {
            val array = JSONArray(body)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                    val lon = obj.optString("lon").toDoubleOrNull() ?: continue
                    val displayName = obj.optString("display_name")
                    val shortName = obj.optString("name").ifBlank {
                        displayName.substringBefore(",").trim()
                    }
                    val subtitle = displayName.removePrefix(shortName).trimStart(',', ' ')
                        .ifBlank { CoordinateParser.format(lat, lon) }
                    add(
                        SearchResult(
                            title = shortName.ifBlank { CoordinateParser.format(lat, lon) },
                            subtitle = subtitle,
                            latitude = lat,
                            longitude = lon
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun reverseGeocode(latitude: Double, longitude: Double): Pair<String, String>? =
        withContext(Dispatchers.IO) {
            val latStr = String.format(Locale.US, "%.6f", latitude)
            val lonStr = String.format(Locale.US, "%.6f", longitude)
            val endpoint = "https://nominatim.openstreetmap.org/reverse?lat=$latStr&lon=$lonStr&format=jsonv2&zoom=16"
            val body = fetchJson(endpoint) ?: return@withContext null

            try {
                val obj = JSONObject(body)
                val displayName = obj.optString("display_name")
                if (displayName.isBlank()) return@withContext null
                val name = obj.optString("name").ifBlank {
                    displayName.substringBefore(",").trim()
                }
                name to displayName
            } catch (_: Exception) {
                null
            }
        }

    private fun fetchJson(urlString: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("User-Agent", "MyMock-Android/${BuildConfig.VERSION_NAME} (${BuildConfig.APPLICATION_ID})")
                setRequestProperty("Accept-Language", "id,en;q=0.8")
            }
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
