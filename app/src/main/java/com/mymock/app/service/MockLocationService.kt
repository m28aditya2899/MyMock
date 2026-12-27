package com.mymock.app.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.location.Criteria
import android.location.Location
import android.location.LocationManager
import android.location.provider.ProviderProperties
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.mymock.app.MainActivity
import com.mymock.app.R
import com.mymock.app.core.CoordinateParser
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MockLocationService : Service() {

    @Inject
    lateinit var mockStateHolder: MockStateHolder

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var injectionJob: Job? = null

    private lateinit var locationManager: LocationManager
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val activeTestProviders = mutableSetOf<String>()

    override fun onCreate() {
        super.onCreate()
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopMockingAndSelf()
                return START_NOT_STICKY
            }

            ACTION_START -> {
                val lat = intent.getDoubleExtra(EXTRA_LAT, Double.NaN)
                val lng = intent.getDoubleExtra(EXTRA_LNG, Double.NaN)
                val label = intent.getStringExtra(EXTRA_LABEL)
                val rawSavedId = intent.getLongExtra(EXTRA_SAVED_ID, -1L)
                val savedId = if (rawSavedId >= 0L) rawSavedId else null
                val accuracy = intent.getFloatExtra(EXTRA_ACCURACY, 5.0f)
                val intervalMs = intent.getLongExtra(EXTRA_INTERVAL_MS, 1000L).coerceAtLeast(300L)

                if (!CoordinateParser.isValid(lat, lng)) {
                    mockStateHolder.setInactive("Koordinat tidak valid.")
                    stopSelf()
                    return START_NOT_STICKY
                }

                startMocking(lat, lng, label, savedId, accuracy, intervalMs)
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        cleanupMockProviders()
        serviceScope.cancel()
        super.onDestroy()
    }

    @SuppressLint("MissingPermission")
    private fun startMocking(
        latitude: Double,
        longitude: Double,
        label: String?,
        savedLocationId: Long?,
        accuracyMeters: Float,
        intervalMs: Long
    ) {
        val displayTitle = label?.takeIf { it.isNotBlank() }
            ?: CoordinateParser.format(latitude, longitude)

        val notification = buildNotification(displayTitle, CoordinateParser.format(latitude, longitude))
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            notification,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            } else {
                0
            }
        )

        val providersReady = setupTestProviders()
        if (!providersReady) {
            mockStateHolder.setInactive(
                "Aplikasi MyMock belum dipilih sebagai aplikasi lokasi palsu di menu Opsi Pengembang."
            )
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return
        }

        try {
            fusedLocationClient.setMockMode(true)
        } catch (_: SecurityException) {
            // LocationManager test provider may still succeed even if Play Services rejects mock mode
        } catch (_: Exception) {
            // Ignore when Play Services is unavailable on device
        }

        mockStateHolder.setActive(
            latitude = latitude,
            longitude = longitude,
            label = displayTitle,
            savedLocationId = savedLocationId,
            accuracyMeters = accuracyMeters,
            updateIntervalMs = intervalMs
        )

        injectionJob?.cancel()
        injectionJob = serviceScope.launch {
            while (isActive) {
                try {
                    pushMockLocation(latitude, longitude, accuracyMeters)
                } catch (_: SecurityException) {
                    mockStateHolder.setInactive(
                        "Akses aplikasi lokasi palsu dinonaktifkan dari Opsi Pengembang."
                    )
                    stopMockingAndSelf(keepError = true)
                    break
                } catch (_: Exception) {
                    // Retry next tick
                }
                delay(intervalMs)
            }
        }
    }

    private fun setupTestProviders(): Boolean {
        val targets = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        var anyRegistered = false

        for (provider in targets) {
            try {
                try {
                    locationManager.removeTestProvider(provider)
                } catch (_: Exception) {
                    // Provider might not exist yet
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val properties = ProviderProperties.Builder()
                        .setHasAltitudeSupport(true)
                        .setHasSpeedSupport(true)
                        .setHasBearingSupport(true)
                        .setPowerUsage(ProviderProperties.POWER_USAGE_LOW)
                        .setAccuracy(ProviderProperties.ACCURACY_FINE)
                        .build()
                    locationManager.addTestProvider(provider, properties)
                } else {
                    @Suppress("DEPRECATION")
                    locationManager.addTestProvider(
                        provider,
                        false,
                        false,
                        false,
                        false,
                        true,
                        true,
                        true,
                        Criteria.POWER_LOW,
                        Criteria.ACCURACY_FINE
                    )
                }

                locationManager.setTestProviderEnabled(provider, true)
                activeTestProviders.add(provider)
                anyRegistered = true
            } catch (_: SecurityException) {
                return false
            } catch (_: Exception) {
                // Skip OEM-restricted provider if another succeeds
            }
        }

        return anyRegistered
    }

    @SuppressLint("MissingPermission")
    private fun pushMockLocation(latitude: Double, longitude: Double, accuracyMeters: Float) {
        val nowMillis = System.currentTimeMillis()
        val elapsedNanos = SystemClock.elapsedRealtimeNanos()

        for (provider in activeTestProviders) {
            val location = Location(provider).apply {
                this.latitude = latitude
                this.longitude = longitude
                this.altitude = 12.0
                this.accuracy = accuracyMeters
                this.bearing = 0f
                this.speed = 0f
                this.time = nowMillis
                this.elapsedRealtimeNanos = elapsedNanos
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    this.verticalAccuracyMeters = 1.0f
                    this.bearingAccuracyDegrees = 1.0f
                    this.speedAccuracyMetersPerSecond = 0.1f
                }
            }
            locationManager.setTestProviderLocation(provider, location)
        }

        try {
            val fusedLoc = Location(LocationManager.GPS_PROVIDER).apply {
                this.latitude = latitude
                this.longitude = longitude
                this.altitude = 12.0
                this.accuracy = accuracyMeters
                this.time = nowMillis
                this.elapsedRealtimeNanos = elapsedNanos
            }
            fusedLocationClient.setMockLocation(fusedLoc)
        } catch (_: Exception) {
            // Optional secondary injection via Play Services
        }
    }

    @SuppressLint("MissingPermission")
    private fun cleanupMockProviders() {
        injectionJob?.cancel()
        injectionJob = null

        try {
            fusedLocationClient.setMockMode(false)
        } catch (_: Exception) {
        }

        for (provider in activeTestProviders.toList()) {
            try {
                locationManager.setTestProviderEnabled(provider, false)
                locationManager.removeTestProvider(provider)
            } catch (_: Exception) {
            }
        }
        activeTestProviders.clear()
    }

    private fun stopMockingAndSelf(keepError: Boolean = false) {
        cleanupMockProviders()
        if (!keepError) {
            mockStateHolder.setInactive(null)
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(title: String, coords: String): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, MockLocationService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("Lokasi Palsu Aktif • $title")
            .setContentText(coords)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openPendingIntent)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                getString(R.string.action_stop_mock),
                stopPendingIntent
            )
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "mymock_active_session"
        private const val NOTIFICATION_ID = 1001

        const val ACTION_START = "com.mymock.app.action.START_MOCK"
        const val ACTION_STOP = "com.mymock.app.action.STOP_MOCK"

        const val EXTRA_LAT = "extra_lat"
        const val EXTRA_LNG = "extra_lng"
        const val EXTRA_LABEL = "extra_label"
        const val EXTRA_SAVED_ID = "extra_saved_id"
        const val EXTRA_ACCURACY = "extra_accuracy"
        const val EXTRA_INTERVAL_MS = "extra_interval_ms"

        fun start(
            context: Context,
            latitude: Double,
            longitude: Double,
            label: String?,
            savedLocationId: Long? = null,
            accuracyMeters: Float = 5.0f,
            intervalMs: Long = 1000L
        ) {
            val intent = Intent(context, MockLocationService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_LAT, latitude)
                putExtra(EXTRA_LNG, longitude)
                putExtra(EXTRA_LABEL, label)
                if (savedLocationId != null) {
                    putExtra(EXTRA_SAVED_ID, savedLocationId)
                }
                putExtra(EXTRA_ACCURACY, accuracyMeters)
                putExtra(EXTRA_INTERVAL_MS, intervalMs)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, MockLocationService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
