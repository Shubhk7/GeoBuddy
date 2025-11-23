package com.geobuddy.geobuddy.location

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import com.geobuddy.geobuddy.data.FirebaseRepository
import com.google.android.gms.location.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LocationManager(
    private val context: Context,
    private val firebaseRepo: FirebaseRepository,
    private val busId: String
) {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    private val locationRequest: LocationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
        .setMinUpdateIntervalMillis(3000L)
        .setMaxUpdateDelayMillis(2000L)
        .build()

    private var callback: LocationCallback? = null

    @SuppressLint("MissingPermission")
    fun startLocationUpdates(onLocation: (Double, Double) -> Unit) {
        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "Permission not granted, cannot start location updates")
            return
        }
        if (callback != null) return // already started

        callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                val lat = loc.latitude
                val lng = loc.longitude
                onLocation(lat, lng)
                // upload asynchronously
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        firebaseRepo.setBusLocation(busId, lat, lng)
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed uploading: ${e.message}")
                    }
                }
            }
        }

        fusedClient.requestLocationUpdates(locationRequest, callback as LocationCallback, Looper.getMainLooper())
    }

    fun stopLocationUpdates() {
        callback?.let {
            fusedClient.removeLocationUpdates(it)
            callback = null
        }
    }

    companion object {
        private const val TAG = "LocationManager"
    }
}
