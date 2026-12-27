package com.mymock.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mymock.app.domain.model.GeoPointModel
import com.mymock.app.domain.model.MapStyle
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.myMockDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mymock_prefs"
)

@Singleton
class PreferencesStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val LAST_LAT = doublePreferencesKey("last_lat")
        val LAST_LNG = doublePreferencesKey("last_lng")
        val ACCURACY_METERS = floatPreferencesKey("accuracy_meters")
        val UPDATE_INTERVAL_MS = longPreferencesKey("update_interval_ms")
        val MAP_STYLE = stringPreferencesKey("map_style")
    }

    val lastPoint: Flow<GeoPointModel> = context.myMockDataStore.data.map { prefs ->
        GeoPointModel(
            latitude = prefs[Keys.LAST_LAT] ?: DEFAULT_LAT,
            longitude = prefs[Keys.LAST_LNG] ?: DEFAULT_LNG
        )
    }

    val accuracyMeters: Flow<Float> = context.myMockDataStore.data.map { prefs ->
        prefs[Keys.ACCURACY_METERS] ?: 5.0f
    }

    val updateIntervalMs: Flow<Long> = context.myMockDataStore.data.map { prefs ->
        prefs[Keys.UPDATE_INTERVAL_MS] ?: 1000L
    }

    val mapStyle: Flow<MapStyle> = context.myMockDataStore.data.map { prefs ->
        MapStyle.fromId(prefs[Keys.MAP_STYLE])
    }

    suspend fun saveLastPoint(latitude: Double, longitude: Double) {
        context.myMockDataStore.edit { prefs ->
            prefs[Keys.LAST_LAT] = latitude
            prefs[Keys.LAST_LNG] = longitude
        }
    }

    suspend fun saveMapStyle(style: MapStyle) {
        context.myMockDataStore.edit { prefs ->
            prefs[Keys.MAP_STYLE] = style.id
        }
    }

    companion object {
        // Default initial map center: Monas, Jakarta
        const val DEFAULT_LAT = -6.175392
        const val DEFAULT_LNG = 106.827153
    }
}
