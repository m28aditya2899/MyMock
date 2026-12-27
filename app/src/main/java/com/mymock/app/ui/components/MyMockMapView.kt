package com.mymock.app.ui.components

import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mymock.app.domain.model.MapStyle
import com.mymock.app.ui.MapCameraCommand
import kotlinx.coroutines.delay
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay

/**
 * Abstraksi penyedia peta (ADR-004).
 * Mendukung 3 gaya peta gratis tanpa API key & tanpa watermark (Esri ArcGIS):
 * Gelap Modern, Terang Modern, dan Satelit HD.
 */
@Composable
fun MyMockMapView(
    mapStyle: MapStyle,
    initialLatitude: Double,
    initialLongitude: Double,
    cameraCommand: MapCameraCommand?,
    onCenterChanged: (latitude: Double, longitude: Double) -> Unit,
    onMapReady: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnCenterChanged by rememberUpdatedState(onCenterChanged)
    val latestOnMapReady by rememberUpdatedState(onMapReady)
    var hasNotifiedReady by remember { mutableStateOf(false) }

    // Matriks True Dark Mode (invert + hue-rotate 180° + dark slate tone)
    // Menjaga air tetap biru tua & taman tetap hijau gelap sementara latar jalan jadi Dark Slate nyaman di mata.
    val darkSlateMapFilter = remember {
        ColorMatrixColorFilter(
            ColorMatrix(
                floatArrayOf(
                    0.50f, -1.25f, -0.12f, 0f, 236f,
                    -0.37f, -0.37f, -0.12f, 0f, 240f,
                    -0.37f, -1.25f, 0.75f, 0f, 248f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    val softLightFilter = remember {
        ColorMatrixColorFilter(
            ColorMatrix(
                floatArrayOf(
                    0.91f, 0f, 0f, 0f, -5f,
                    0f, 0.92f, 0f, 0f, -4f,
                    0f, 0f, 0.94f, 0f, -1f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    fun filterForStyle(style: MapStyle): ColorMatrixColorFilter? = when (style) {
        MapStyle.DARK_MODERN -> darkSlateMapFilter
        MapStyle.LIGHT_MODERN -> softLightFilter
        MapStyle.SATELLITE -> null
    }

    val mapView = remember {
        MapView(context).apply {
            setBackgroundColor(Color.parseColor("#0E131B"))
            isTilesScaledToDpi = true
            setTileSource(MapTileSources.forStyle(mapStyle))
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            minZoomLevel = 3.0
            maxZoomLevel = 19.5

            overlayManager.tilesOverlay.loadingBackgroundColor = Color.parseColor("#151C26")
            overlayManager.tilesOverlay.loadingLineColor = Color.parseColor("#232E3F")
            overlayManager.tilesOverlay.setColorFilter(filterForStyle(mapStyle))

            controller.setZoom(15.5)
            controller.setCenter(GeoPoint(initialLatitude, initialLongitude))

            overlays.add(
                MapEventsOverlay(
                    object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                            if (p != null) {
                                controller.animateTo(p)
                                latestOnCenterChanged(p.latitude, p.longitude)
                            }
                            return true
                        }

                        override fun longPressHelper(p: GeoPoint?): Boolean = false
                    }
                )
            )

            addMapListener(
                object : MapListener {
                    override fun onScroll(event: ScrollEvent?): Boolean {
                        val center = mapCenter
                        latestOnCenterChanged(center.latitude, center.longitude)
                        return false
                    }

                    override fun onZoom(event: ZoomEvent?): Boolean {
                        val center = mapCenter
                        latestOnCenterChanged(center.latitude, center.longitude)
                        return false
                    }
                }
            )
        }
    }

    LaunchedEffect(mapStyle) {
        mapView.setTileSource(MapTileSources.forStyle(mapStyle))
        mapView.overlayManager.tilesOverlay.setColorFilter(filterForStyle(mapStyle))
        mapView.invalidate()
    }

    LaunchedEffect(mapView) {
        if (!hasNotifiedReady) {
            delay(550)
            hasNotifiedReady = true
            latestOnMapReady()
        }
    }

    LaunchedEffect(cameraCommand?.nonce) {
        if (cameraCommand != null) {
            val target = GeoPoint(cameraCommand.latitude, cameraCommand.longitude)
            mapView.controller.setZoom(cameraCommand.zoom)
            if (!hasNotifiedReady) {
                mapView.controller.setCenter(target)
            } else {
                mapView.controller.animateTo(target)
            }
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    )
}
