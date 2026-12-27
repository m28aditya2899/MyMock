package com.mymock.app.ui.components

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
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

private const val OPENFREEMAP_LIBERTY_STYLE = "https://tiles.openfreemap.org/styles/liberty"

/**
 * Abstraksi penyedia peta berbasis MapLibre Vector SDK + OpenFreeMap Liberty (100% gratis, tanpa API key).
 * - MODE_2D : Peta vektor modern datar (tilt 0°) dengan nama jalan & warna kontemporer.
 * - MODE_3D : Peta vektor 3D (tilt 52°) dengan gedung 3D timbul + nama jalan tajam & rotasi 360°.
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
    val latestMapStyle by rememberUpdatedState(mapStyle)

    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var hasNotifiedReady by remember { mutableStateOf(false) }

    val mapView = remember {
        val options = MapLibreMapOptions.createFromAttributes(context)
            .textureMode(true)
            .compassEnabled(false)
            .logoEnabled(false)
            .attributionEnabled(false)
            .camera(
                CameraPosition.Builder()
                    .target(LatLng(initialLatitude, initialLongitude))
                    .zoom(if (mapStyle == MapStyle.MODE_3D) 16.5 else 15.5)
                    .tilt(if (mapStyle == MapStyle.MODE_3D) 52.0 else 0.0)
                    .bearing(0.0)
                    .build()
            )

        MapView(context, options).apply {
            onCreate(null)
            getMapAsync { map ->
                mapLibreMap = map
                map.setMinZoomPreference(2.5)
                map.setMaxZoomPreference(20.0)
                map.uiSettings.apply {
                    isRotateGesturesEnabled = true
                    isTiltGesturesEnabled = true
                    isCompassEnabled = false
                    isLogoEnabled = false
                    isAttributionEnabled = false
                }

                map.addOnCameraMoveListener {
                    val target = map.cameraPosition.target
                    if (target != null) {
                        latestOnCenterChanged(target.latitude, target.longitude)
                    }
                }

                map.addOnCameraIdleListener {
                    val target = map.cameraPosition.target
                    if (target != null) {
                        latestOnCenterChanged(target.latitude, target.longitude)
                    }
                }

                map.addOnMapClickListener { latLng ->
                    val current = map.cameraPosition
                    val nextCam = CameraPosition.Builder(current)
                        .target(latLng)
                        .build()
                    map.animateCamera(CameraUpdateFactory.newCameraPosition(nextCam), 350)
                    latestOnCenterChanged(latLng.latitude, latLng.longitude)
                    true
                }

                map.setStyle(Style.Builder().fromUri(OPENFREEMAP_LIBERTY_STYLE)) {
                    val targetTilt = if (latestMapStyle == MapStyle.MODE_3D) 52.0 else 0.0
                    val targetZoom = if (latestMapStyle == MapStyle.MODE_3D) 16.5 else 15.5
                    map.moveCamera(
                        CameraUpdateFactory.newCameraPosition(
                            CameraPosition.Builder()
                                .target(LatLng(initialLatitude, initialLongitude))
                                .zoom(targetZoom)
                                .tilt(targetTilt)
                                .bearing(0.0)
                                .build()
                        )
                    )
                    if (!hasNotifiedReady) {
                        hasNotifiedReady = true
                        latestOnMapReady()
                    }
                }
            }
        }
    }

    // Fallback safety jika style lambat termuat karena jaringan lambat
    LaunchedEffect(mapView) {
        delay(2200)
        if (!hasNotifiedReady) {
            hasNotifiedReady = true
            latestOnMapReady()
        }
    }

    // Animasi halus saat berganti antara mode 2D dan 3D
    LaunchedEffect(mapStyle, mapLibreMap) {
        val map = mapLibreMap ?: return@LaunchedEffect
        val current = map.cameraPosition
        val targetTilt = if (mapStyle == MapStyle.MODE_3D) 52.0 else 0.0
        val targetZoom = if (mapStyle == MapStyle.MODE_3D) {
            maxOf(current.zoom, 16.5)
        } else {
            current.zoom
        }
        val targetBearing = if (mapStyle == MapStyle.MODE_2D) 0.0 else current.bearing

        val updatedCamera = CameraPosition.Builder(current)
            .zoom(targetZoom)
            .tilt(targetTilt)
            .bearing(targetBearing)
            .build()
        map.animateCamera(CameraUpdateFactory.newCameraPosition(updatedCamera), 550)
    }

    // Lompat kamera saat user memilih hasil Search / Tersimpan / Riwayat
    LaunchedEffect(cameraCommand?.nonce, mapLibreMap) {
        val map = mapLibreMap ?: return@LaunchedEffect
        val cmd = cameraCommand ?: return@LaunchedEffect
        val targetTilt = if (latestMapStyle == MapStyle.MODE_3D) 52.0 else 0.0
        val targetZoom = if (latestMapStyle == MapStyle.MODE_3D) maxOf(cmd.zoom, 16.5) else cmd.zoom
        val pos = CameraPosition.Builder()
            .target(LatLng(cmd.latitude, cmd.longitude))
            .zoom(targetZoom)
            .tilt(targetTilt)
            .build()
        if (!hasNotifiedReady) {
            map.moveCamera(CameraUpdateFactory.newCameraPosition(pos))
        } else {
            map.animateCamera(CameraUpdateFactory.newCameraPosition(pos), 500)
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    )
}
