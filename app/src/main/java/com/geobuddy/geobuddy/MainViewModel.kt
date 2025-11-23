package com.geobuddy.geobuddy

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class MainViewModel : ViewModel() {

    data class BusInfo(
        val busId: String,
        val lat: Double,
        val lng: Double,
        val updatedAt: String
    )

    // tabs
    enum class Tab(val title: String) {
        Tracking("Tracking"),
        TripPlanner("Trip Planner"),
        Booking("Booking"),
        Parental("Parental")
    }

    var currentTab by mutableStateOf(Tab.Tracking)

    fun selectTab(tab: Tab) {
        currentTab = tab
    }

    // Live bus data
    var buses by mutableStateOf<List<BusInfo>>(emptyList())

    // Uploading status
    var isUploading by mutableStateOf(false)

    // No extra setter — REMOVE IT
}
