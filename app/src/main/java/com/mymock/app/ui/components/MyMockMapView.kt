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
import com.mymock.app.ui.MapCameraCommand
import kotlinx.coroutines.delay
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay

/**
 * Abstraksi penyedia peta (ADR-004).
 * Menggunakan OpenStreetMap (OSMDroid) dengan warna dasar gelap & pre-centering
 * agar tidak terjadi kilatan putih/blink saat pertama kali dibuka.
 */
@Composable
fun MyMockMapView(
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

    val mapView = remember {
        MapView(context).apply {
            setBackgroundColor(Color.parseColor("#0E131B"))
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            minZoomLevel = 3.0
            maxZoomLevel = 20.0

            // Samakan warna grid loading tile dengan Dark Slate agar bebas blink terang
            overlayManager.tilesOverlay.loadingBackgroundColor = Color.parseColor("#151C26")
            overlayManager.tilesOverlay.loadingLineColor = Color.parseColor("#232E3F")

            // Redupkan sedikit kecerahan tile peta agar nyaman di mata tanpa merusak keterbacaan jalan
            val softDimMatrix = ColorMatrix(
                floatArrayOf(
                    0.82f, 0f, 0f, 0f, -8f,
                    0f, 0.84f, 0f, 0f, -6f,
                    0f, 0f, 0.88f, 0f, -2f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            overlayManager.tilesOverlay.setColorFilter(ColorMatrixColorFilter(softDimMatrix))

            // Langsung posisikan kamera ke titik awal sebelum frame pertama dirender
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

    LaunchedEffect(mapView) {
        if (!hasNotifiedReady) {
            // Beri jeda singkat agar layout awal & tile pertama mulai tergambar mulus sebelum fade-out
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
