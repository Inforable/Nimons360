package com.k03z2s.nimons360.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.data.repository.LocationRepository
import com.k03z2s.nimons360.di.ServiceLocator
import com.k03z2s.nimons360.utils.NetworkMonitor
import com.k03z2s.nimons360.utils.TokenManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LocationService : Service() {

    private val batteryReceiver = BatteryReceiver()
    private lateinit var tokenManager: TokenManager
    private lateinit var locationRepository: LocationRepository
    
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback

    private var lastSavedLocation: android.location.Location? = null
    private var lastSavedTime: Long = 0L

    override fun onCreate() {
        super.onCreate()
        tokenManager = TokenManager(this)
        locationRepository = ServiceLocator.getLocationRepository(this)
        createNotificationChannel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                1001,
                buildForegroundNotification(),
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(1001, buildForegroundNotification())
        }

        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        registerReceiver(batteryReceiver, filter)

        setupLocationUpdates()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "location_service_channel"
            val channel = NotificationChannel(
                channelId, "Background Location Service", NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    @SuppressLint("MissingPermission")
    private fun setupLocationUpdates() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
            .setMinUpdateIntervalMillis(2000L)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { loc ->
                    updatePresencePayload(loc.latitude, loc.longitude)
                    checkAndSaveLocationHistory(loc)
                }
            }
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
        }
    }

    private fun updatePresencePayload(lat: Double, lon: Double) {
        val token = tokenManager.getToken() ?: return
        val userName = tokenManager.getUserName() ?: "Unknown"
        val internet = NetworkMonitor.getCurrentInternetStatus()

        locationRepository.getPresencePayload(
            name = userName,
            latitude = lat,
            longitude = lon,
            rotation = 0f,
            batteryLevel = batteryReceiver.batteryLevel,
            isCharging = batteryReceiver.isCharging,
            internetStatus = internet
        )

        if (!locationRepository.isWebSocketConnected()) {
            locationRepository.connectWebSocket(token)
        }
    }

    private fun checkAndSaveLocationHistory(loc: android.location.Location) {
        val currentTime = System.currentTimeMillis()
        val timeElapsed = currentTime - lastSavedTime
        
        var distance = 0f
        if (lastSavedLocation != null) {
            distance = loc.distanceTo(lastSavedLocation!!)
        }

        // Save if distance > 10 meters OR time > 1 minute (60000 ms)
        if (lastSavedLocation == null || distance > 10f || timeElapsed > 60000L) {
            lastSavedLocation = loc
            lastSavedTime = currentTime

            CoroutineScope(Dispatchers.IO).launch {
                locationRepository.insertLocationHistory(loc.latitude, loc.longitude)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(batteryReceiver)
        if (::fusedLocationClient.isInitialized) {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildForegroundNotification(): Notification {
        val channelId = "location_service_channel"
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Nimons360")
            .setContentText("Aplikasi membagikan lokasi di background")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setAutoCancel(false)
            .build()
    }
}