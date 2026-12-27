package com.mymock.app.domain.model

data class GeoPointModel(
    val latitude: Double,
    val longitude: Double,
    val label: String = "",
    val address: String? = null
)

data class SavedLocation(
    val id: Long = 0L,
    val name: String,
    val address: String? = null,
    val latitude: Double,
    val longitude: Double,
    val isPinned: Boolean = true,
    val pinOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class MockHistoryItem(
    val id: Long = 0L,
    val label: String,
    val address: String? = null,
    val latitude: Double,
    val longitude: Double,
    val usedAt: Long = System.currentTimeMillis(),
    val savedLocationId: Long? = null
)

data class SearchResult(
    val title: String,
    val subtitle: String,
    val latitude: Double,
    val longitude: Double,
    val isDirectCoordinate: Boolean = false
)

data class MockSessionState(
    val isMocking: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val label: String? = null,
    val savedLocationId: Long? = null,
    val accuracyMeters: Float = 5.0f,
    val updateIntervalMs: Long = 1000L,
    val startedAt: Long? = null,
    val errorMessage: String? = null
) {
    fun isMatchingLocation(lat: Double, lng: Double, itemSavedId: Long? = null): Boolean {
        if (!isMocking) return false
        if (itemSavedId != null && savedLocationId != null && itemSavedId == savedLocationId) {
            return true
        }
        val activeLat = latitude ?: return false
        val activeLng = longitude ?: return false
        return kotlin.math.abs(activeLat - lat) < 0.00008 &&
            kotlin.math.abs(activeLng - lng) < 0.00008
    }
}

data class MockEnvironmentStatus(
    val hasLocationPermission: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val isDeveloperOptionsEnabled: Boolean = false,
    val isMockLocationAppSelected: Boolean = false
) {
    val isReady: Boolean
        get() = hasLocationPermission &&
            hasNotificationPermission &&
            isDeveloperOptionsEnabled &&
            isMockLocationAppSelected
}

enum class MapStyle(val id: String, val label: String) {
    MODE_2D("mode_2d", "2D"),
    MODE_3D("mode_3d", "3D");

    companion object {
        fun fromId(id: String?): MapStyle =
            entries.firstOrNull { it.id == id } ?: MODE_2D
    }
}
