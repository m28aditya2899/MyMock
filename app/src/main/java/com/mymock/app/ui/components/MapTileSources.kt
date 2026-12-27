package com.mymock.app.ui.components

import com.mymock.app.domain.model.MapStyle
import org.osmdroid.tileprovider.tilesource.ITileSource
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.MapTileIndex

/**
 * Penyedia gaya peta HD 100% gratis tanpa API key:
 * - CartoDB Dark Matter (@2x) : Mode Gelap Modern
 * - CartoDB Voyager (@2x)     : Mode Terang Modern
 * - Esri World Imagery        : Citra Satelit Asli ({z}/{y}/{x})
 */
object MapTileSources {

    private val CARTO_DARK_MATTER = object : OnlineTileSourceBase(
        "CartoDarkMatterHD",
        1,
        20,
        256,
        "@2x.png",
        arrayOf(
            "https://a.basemaps.cartocdn.com/dark_all/",
            "https://b.basemaps.cartocdn.com/dark_all/",
            "https://c.basemaps.cartocdn.com/dark_all/",
            "https://d.basemaps.cartocdn.com/dark_all/"
        )
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            return baseUrl +
                MapTileIndex.getZoom(pMapTileIndex) + "/" +
                MapTileIndex.getX(pMapTileIndex) + "/" +
                MapTileIndex.getY(pMapTileIndex) + mImageFilenameEnding
        }
    }

    private val CARTO_VOYAGER = object : OnlineTileSourceBase(
        "CartoVoyagerHD",
        1,
        20,
        256,
        "@2x.png",
        arrayOf(
            "https://a.basemaps.cartocdn.com/rastertiles/voyager/",
            "https://b.basemaps.cartocdn.com/rastertiles/voyager/",
            "https://c.basemaps.cartocdn.com/rastertiles/voyager/",
            "https://d.basemaps.cartocdn.com/rastertiles/voyager/"
        )
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            return baseUrl +
                MapTileIndex.getZoom(pMapTileIndex) + "/" +
                MapTileIndex.getX(pMapTileIndex) + "/" +
                MapTileIndex.getY(pMapTileIndex) + mImageFilenameEnding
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
            // ArcGIS REST menggunakan urutan {z}/{y}/{x}
            return baseUrl +
                MapTileIndex.getZoom(pMapTileIndex) + "/" +
                MapTileIndex.getY(pMapTileIndex) + "/" +
                MapTileIndex.getX(pMapTileIndex)
        }
    }

    fun forStyle(style: MapStyle): ITileSource = when (style) {
        MapStyle.DARK_MODERN -> CARTO_DARK_MATTER
        MapStyle.LIGHT_MODERN -> CARTO_VOYAGER
        MapStyle.SATELLITE -> ESRI_SATELLITE
    }
}
