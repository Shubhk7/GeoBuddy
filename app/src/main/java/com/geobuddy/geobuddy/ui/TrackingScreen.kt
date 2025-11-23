package com.geobuddy.geobuddy.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.geobuddy.geobuddy.MainViewModel
import com.geobuddy.geobuddy.location.LocationManager

@Composable
fun TrackingScreen(viewModel: MainViewModel, locationManager: LocationManager) {

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Text("Tracking", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))

        Row {

            Button(
                onClick = {
                    locationManager.startLocationUpdates { _, _ -> }
                    viewModel.isUploading = true     // FIXED
                },
                enabled = !viewModel.isUploading
            ) {
                Text("Start Uploading")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    locationManager.stopLocationUpdates()
                    viewModel.isUploading = false     // FIXED
                },
                enabled = viewModel.isUploading
            ) {
                Text("Stop")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Live Buses", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(10.dp))

        viewModel.buses.forEach { bus ->
            Card(modifier = Modifier.fillMaxWidth().padding(6.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Bus ID: ${bus.busId}")
                    Text("Lat: ${bus.lat}, Lng: ${bus.lng}")
                    Text("Updated: ${bus.updatedAt}")
                }
            }
        }
    }
}
