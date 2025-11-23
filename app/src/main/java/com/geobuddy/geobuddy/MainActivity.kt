package com.geobuddy.geobuddy

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.geobuddy.geobuddy.data.FirebaseRepository
import com.geobuddy.geobuddy.location.LocationManager
import com.geobuddy.geobuddy.ui.GeoBuddyAppScaffold

class MainActivity : ComponentActivity() {

    companion object {
        const val FIREBASE_DB_URL: String = "https://YOUR_REALTIME_DB_URL"
        val FIREBASE_AUTH_TOKEN: String? = null
        const val DEFAULT_BUS_ID: String = "driver_phone_001"
    }

    private lateinit var firebaseRepo: FirebaseRepository
    private lateinit var locationManager: LocationManager

    private val requestPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        firebaseRepo = FirebaseRepository(FIREBASE_DB_URL, FIREBASE_AUTH_TOKEN)
        locationManager = LocationManager(this, firebaseRepo, DEFAULT_BUS_ID)

        requestLocationPermissionsIfNeeded()

        setContent {
            Surface(color = MaterialTheme.colorScheme.background) {

                // NO PARAMETERS → THIS FIXES THE ERROR
                val vm = viewModel<MainViewModel>()

                GeoBuddyAppScaffold(
                    viewModel = vm,
                    locationManager = locationManager
                )
            }
        }
    }

    private fun requestLocationPermissionsIfNeeded() {
        val needed = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if (needed.isNotEmpty()) {
            requestPermissions.launch(needed.toTypedArray())
        }
    }
}
