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
    val accuracyMeters: Float = 5.0f,
    val updateIntervalMs: Long = 1000L,
    val startedAt: Long? = null,
    val errorMessage: String? = null
)

data class MockEnvironmentStatus(
    val hasLocationPermission: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val isMockLocationAppSelected: Boolean = false
) {
    val isReady: Boolean
        get() = hasLocationPermission && hasNotificationPermission && isMockLocationAppSelected
}

enum class MapStyle(val id: String, val label: String) {
    DARK_MODERN("dark_modern", "Gelap"),
    LIGHT_MODERN("light_modern", "Terang"),
    SATELLITE("satellite", "Satelit");

    companion object {
        fun fromId(id: String?): MapStyle =
            entries.firstOrNull { it.id == id } ?: DARK_MODERN
    }
}
