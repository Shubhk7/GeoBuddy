package com.geobuddy.geobuddy.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.geobuddy.geobuddy.MainViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch

@Composable
fun MapScreen(viewModel: MainViewModel) {
    val buses = viewModel.buses
    val firstBus = buses.firstOrNull()

    val cameraPositionState = rememberCameraPositionState()

    // animate / move camera when firstBus changes
    LaunchedEffect(firstBus) {
        if (firstBus != null) {
            // animate to bus location
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(firstBus.lat, firstBus.lng),
                    15f
                )
            )
        } else {
            // move to default if no buses
            cameraPositionState.move(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(28.6139, 77.2090), // Delhi default
                    10f
                )
            )
        }
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .padding(0.dp)
    ) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            // NOTE: some versions of maps-compose no longer accept Marker(position = ...).
            // The portable way is to use Marker(state = MarkerState(LatLng(...))).
            buses.forEach { bus ->
                Marker(
                    state = MarkerState(LatLng(bus.lat, bus.lng)),
                    title = bus.busId,
                    snippet = "Updated: ${bus.updatedAt}"
                )
            }
        }

        if (buses.isEmpty()) {
            Text(
                text = "No live buses found. Waiting for updates...",
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
