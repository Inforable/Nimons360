package com.k03z2s.nimons360.ui.analytics

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AnalyticsViewModel : ViewModel() {

    private val _recentLocations = MutableLiveData<List<RecentLocation>>()
    val recentLocations: LiveData<List<RecentLocation>> = _recentLocations

    init {
        loadMockData()
    }

    private fun loadMockData() {
        val list = listOf(
            RecentLocation(-6.8913, 107.6101, "2 min ago", "#4CAF50"),
            RecentLocation(-6.8920, 107.6095, "18 min ago", "#2196F3"),
            RecentLocation(-6.8935, 107.6082, "45 min ago", "#2196F3"),
            RecentLocation(-6.8944, 107.6071, "1h 12m ago", "#2196F3"),
            RecentLocation(-6.8951, 107.6058, "2h 05m ago", "#2196F3")
        )
        _recentLocations.value = list
    }

    fun getDailyDistanceData(): List<Float> {
        // Mock data for 30 days
        return listOf(
            2f, 3f, 4.5f, 2.1f, 5f, 1f, 12f, 3.2f, 2.5f, 4f,
            3.5f, 2.2f, 4.8f, 6f, 3f, 5.5f, 2.1f, 4f, 3.8f, 2.9f,
            7f, 6.5f, 4f, 2f, 3f, 4.2f, 5f, 2f, 1.5f, 3f
        )
    }

    fun generateCsvData(): String {
        val sb = java.lang.StringBuilder()
        sb.append("Analytics & Location History Export\n")
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        sb.append("Generated At: ${sdf.format(Date())}\n\n")

        sb.append("--- SUMMARY ---\n")
        sb.append("Metric,Value\n")
        sb.append("This Month Distance (km),42.8\n")
        sb.append("Total Distance (km),42.8\n")
        sb.append("Avg/day (km),1.4\n")
        sb.append("Active Days,28\n\n")

        sb.append("--- DAILY DISTANCES (March 2026) ---\n")
        sb.append("Day,Distance (km)\n")
        val daily = getDailyDistanceData()
        daily.forEachIndexed { index, dist ->
            sb.append("${index + 1},$dist\n")
        }
        sb.append("\n")

        sb.append("--- RECENT LOCATIONS ---\n")
        sb.append("Latitude,Longitude,Time Ago\n")
        _recentLocations.value?.forEach { loc ->
            sb.append("${loc.latitude},${loc.longitude},${loc.timeAgo}\n")
        }

        return sb.toString()
    }
}
