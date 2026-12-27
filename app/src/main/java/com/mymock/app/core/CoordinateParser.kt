package com.mymock.app.core

import com.mymock.app.domain.model.GeoPointModel
import java.util.Locale
import kotlin.math.abs

object CoordinateParser {

    private val COORD_REGEX = Regex(
        """^\s*([+-]?\d{1,2}(?:\.\d+)?)\s*[,;\s]\s*([+-]?\d{1,3}(?:\.\d+)?)\s*$"""
    )

    fun parse(input: String): GeoPointModel? {
        val match = COORD_REGEX.matchEntire(input.trim()) ?: return null
        val lat = match.groupValues[1].toDoubleOrNull() ?: return null
        val lng = match.groupValues[2].toDoubleOrNull() ?: return null
        if (!isValid(lat, lng)) return null
        return GeoPointModel(
            latitude = lat,
            longitude = lng,
            label = format(lat, lng),
            address = "Koordinat langsung"
        )
    }

    fun isValid(latitude: Double, longitude: Double): Boolean {
        return !latitude.isNaN() &&
            !longitude.isNaN() &&
            abs(latitude) <= 90.0 &&
            abs(longitude) <= 180.0
    }

    fun format(latitude: Double, longitude: Double): String {
        return String.format(Locale.US, "%.6f, %.6f", latitude, longitude)
    }
}
