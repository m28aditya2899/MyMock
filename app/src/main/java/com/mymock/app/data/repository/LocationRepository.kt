package com.mymock.app.data.repository

import com.mymock.app.core.CoordinateParser
import com.mymock.app.data.local.MockHistoryDao
import com.mymock.app.data.local.MockHistoryEntity
import com.mymock.app.data.local.PreferencesStore
import com.mymock.app.data.local.SavedLocationDao
import com.mymock.app.data.local.SavedLocationEntity
import com.mymock.app.data.remote.NominatimGeocoder
import com.mymock.app.domain.model.GeoPointModel
import com.mymock.app.domain.model.MapStyle
import com.mymock.app.domain.model.MockHistoryItem
import com.mymock.app.domain.model.SavedLocation
import com.mymock.app.domain.model.SearchResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class LocationRepository @Inject constructor(
    private val savedLocationDao: SavedLocationDao,
    private val mockHistoryDao: MockHistoryDao,
    private val preferencesStore: PreferencesStore,
    private val geocoder: NominatimGeocoder
) {
    val lastPoint: Flow<GeoPointModel> = preferencesStore.lastPoint
    val mapStyle: Flow<MapStyle> = preferencesStore.mapStyle

    suspend fun saveMapStyle(style: MapStyle) {
        preferencesStore.saveMapStyle(style)
    }

    fun observeSavedLocations(query: String): Flow<List<SavedLocation>> =
        savedLocationDao.observeLocations(query.trim()).map { list ->
            list.map { it.toDomain() }
        }

    fun observeHistory(query: String): Flow<List<MockHistoryItem>> =
        mockHistoryDao.observeHistory(query.trim()).map { list ->
            list.map { it.toDomain() }
        }

    suspend fun saveLastPoint(latitude: Double, longitude: Double) {
        preferencesStore.saveLastPoint(latitude, longitude)
    }

    suspend fun saveLocation(
        name: String,
        address: String?,
        latitude: Double,
        longitude: Double,
        isPinned: Boolean = true
    ): Long {
        val now = System.currentTimeMillis()
        val entity = SavedLocationEntity(
            name = name.trim().ifBlank { CoordinateParser.format(latitude, longitude) },
            address = address,
            latitude = latitude,
            longitude = longitude,
            isPinned = isPinned,
            createdAt = now,
            updatedAt = now
        )
        return savedLocationDao.insert(entity)
    }

    suspend fun togglePin(id: Long, isPinned: Boolean) {
        savedLocationDao.updatePinned(id, isPinned)
    }

    suspend fun renameSavedLocation(id: Long, newName: String) {
        val clean = newName.trim()
        if (clean.isNotEmpty()) {
            savedLocationDao.rename(id, clean)
        }
    }

    suspend fun deleteSavedLocation(id: Long) {
        savedLocationDao.deleteById(id)
    }

    suspend fun recordHistory(
        label: String,
        address: String?,
        latitude: Double,
        longitude: Double,
        savedLocationId: Long? = null
    ) {
        val now = System.currentTimeMillis()
        val cleanLabel = label.trim().ifBlank { CoordinateParser.format(latitude, longitude) }
        val latest = mockHistoryDao.getLatest()
        // Suppress consecutive duplicates by updating timestamp instead of inserting duplicate row
        if (latest != null &&
            abs(latest.latitude - latitude) < 0.00005 &&
            abs(latest.longitude - longitude) < 0.00005
        ) {
            mockHistoryDao.touch(
                id = latest.id,
                usedAt = now,
                label = cleanLabel,
                address = address ?: latest.address
            )
            return
        }

        mockHistoryDao.insert(
            MockHistoryEntity(
                label = cleanLabel,
                address = address,
                latitude = latitude,
                longitude = longitude,
                usedAt = now,
                savedLocationId = savedLocationId
            )
        )
    }

    suspend fun deleteHistoryItem(id: Long) {
        mockHistoryDao.deleteById(id)
    }

    suspend fun clearHistory() {
        mockHistoryDao.clearAll()
    }

    suspend fun searchPlaces(query: String): List<SearchResult> = geocoder.search(query)

    suspend fun reverseGeocode(latitude: Double, longitude: Double): Pair<String, String>? =
        geocoder.reverseGeocode(latitude, longitude)
}
