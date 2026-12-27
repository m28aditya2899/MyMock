package com.mymock.app.ui.components

import com.mymock.app.domain.model.MapStyle
import org.osmdroid.tileprovider.tilesource.ITileSource
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.MapTileIndex

/**
 * Penyedia gaya peta modern 100% gratis tanpa API key & tanpa watermark (Esri ArcGIS Public Basemaps):
 * - Gelap  : Esri World Street Map + matriks Dark Mode pelindung hue (full detail s.d. zoom 19)
 * - Terang : Esri World Street Map modern
 * - Satelit: Esri World Imagery HD
 */
object MapTileSources {

    private val ESRI_STREET_DARK = object : OnlineTileSourceBase(
        "EsriWorldStreetDark",
        1,
        19,
        256,
        "",
        arrayOf(
            "https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/"
        )
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            return baseUrl +
                MapTileIndex.getZoom(pMapTileIndex) + "/" +
                MapTileIndex.getY(pMapTileIndex) + "/" +
                MapTileIndex.getX(pMapTileIndex)
        }
    }

    private val ESRI_STREET_LIGHT = object : OnlineTileSourceBase(
        "EsriWorldStreetLight",
        1,
        19,
        256,
        "",
        arrayOf(
            "https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/"
        )
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            return baseUrl +
                MapTileIndex.getZoom(pMapTileIndex) + "/" +
                MapTileIndex.getY(pMapTileIndex) + "/" +
                MapTileIndex.getX(pMapTileIndex)
        }
    }

    private val ESRI_SATELLITE = object : OnlineTileSourceBase(
        "EsriWorldImagery",
        1,
        19,
        256,
        "",
        arrayOf(
            "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/"
        )
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            return baseUrl +
                MapTileIndex.getZoom(pMapTileIndex) + "/" +
                MapTileIndex.getY(pMapTileIndex) + "/" +
                MapTileIndex.getX(pMapTileIndex)
        }
    }

    fun forStyle(style: MapStyle): ITileSource = when (style) {
        MapStyle.DARK_MODERN -> ESRI_STREET_DARK
        MapStyle.LIGHT_MODERN -> ESRI_STREET_LIGHT
        MapStyle.SATELLITE -> ESRI_SATELLITE
    }
}
