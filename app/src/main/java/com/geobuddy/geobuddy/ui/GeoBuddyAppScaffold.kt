package com.geobuddy.geobuddy.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.geobuddy.geobuddy.MainViewModel
import com.geobuddy.geobuddy.location.LocationManager
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp


/**
 * App scaffold with bottom navigation.
 *
 * Note: This function expects a LocationManager and a MainViewModel.
 * Make sure MainActivity calls GeoBuddyAppScaffold(viewModel, locationManager).
 */
@Composable
fun GeoBuddyAppScaffold(
    viewModel: MainViewModel,
    locationManager: LocationManager
) {
    val tabs = listOf(
        MainViewModel.Tab.Tracking,
        MainViewModel.Tab.TripPlanner,
        MainViewModel.Tab.Booking,
        MainViewModel.Tab.Parental
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = (viewModel.currentTab == tab),
                        onClick = { viewModel.selectTab(tab) },
                        icon = { /* add icons if you want */ },
                        label = { Text(tab.title) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (viewModel.currentTab) {
                MainViewModel.Tab.Tracking -> TrackingScreen(viewModel = viewModel, locationManager = locationManager)
                MainViewModel.Tab.TripPlanner -> PlaceholderScreen("Trip Planner")
                MainViewModel.Tab.Booking -> PlaceholderScreen("Booking")
                MainViewModel.Tab.Parental -> PlaceholderScreen("Parental Tracking")
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.padding(16.dp)) {
        Text(text = title)
    }
}
