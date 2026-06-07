package com.k03z2s.nimons360.ui.analytics

import android.location.Location
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k03z2s.nimons360.data.local.entity.LocationHistoryEntity
import com.k03z2s.nimons360.data.repository.LocationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AnalyticsViewModel(private val repository: LocationRepository) : ViewModel() {

    private val _recentLocations = MutableLiveData<List<RecentLocation>>()
    val recentLocations: LiveData<List<RecentLocation>> = _recentLocations

    private val _dailyDistanceData = MutableLiveData<List<Float>>()
    val dailyDistanceData: LiveData<List<Float>> = _dailyDistanceData

    private val _totalDistance = MutableLiveData<Float>()
    val totalDistance: LiveData<Float> = _totalDistance

    private val _monthlyDistance = MutableLiveData<Float>()
    val monthlyDistance: LiveData<Float> = _monthlyDistance

    private val _dailyAverage = MutableLiveData<Float>()
    val dailyAverage: LiveData<Float> = _dailyAverage

    private val _activeDays = MutableLiveData<Int>()
    val activeDays: LiveData<Int> = _activeDays

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch(Dispatchers.IO) {
            val history = repository.getAllLocationHistory()
            
            // Calculate metrics
            val metrics = calculateMetrics(history)
            
            _totalDistance.postValue(metrics.totalDist)
            _monthlyDistance.postValue(metrics.monthlyDist)
            _activeDays.postValue(metrics.activeDays)
            _dailyAverage.postValue(if (metrics.activeDays > 0) metrics.totalDist / metrics.activeDays else 0f)
            _dailyDistanceData.postValue(metrics.dailyDataList)

            // Map RecentLocations (Top 20)
            val recentList = history.sortedByDescending { it.timestamp }.take(20).map {
                RecentLocation(it.latitude, it.longitude, formatTimeAgo(it.timestamp), "#2196F3")
            }
            _recentLocations.postValue(recentList)
        }
    }

    private fun formatTimeAgo(timestamp: Long): String {
        val diff = System.currentTimeMillis() - timestamp
        val minutes = diff / (1000 * 60)
        return when {
            minutes < 60 -> "$minutes min ago"
            minutes < 24 * 60 -> "${minutes / 60}h ${minutes % 60}m ago"
            else -> "${minutes / (24 * 60)}d ago"
        }
    }

    private fun calculateMetrics(history: List<LocationHistoryEntity>): MetricsResult {
        if (history.isEmpty()) return MetricsResult(0f, 0f, 0, List(30) { 0f })

        var totalDist = 0f
        var monthlyDist = 0f
        
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)
        
        val activeDaysSet = mutableSetOf<String>()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val dailyDistMap = mutableMapOf<Int, Float>()

        var lastValidLocForDistance: Location? = null
        for (record in history) {
            val loc = Location("").apply {
                latitude = record.latitude
                longitude = record.longitude
            }

            if (lastValidLocForDistance != null) {
                val dist = lastValidLocForDistance.distanceTo(loc)
                
                // Abaikan pergerakan di bawah 20 meter untuk menghindari penambahan jarak palsu akibat GPS drift / jitter
                if (dist > 20f) {
                    val distKm = dist / 1000f
                    totalDist += distKm

                    calendar.timeInMillis = record.timestamp
                    if (calendar.get(Calendar.MONTH) == currentMonth && calendar.get(Calendar.YEAR) == currentYear) {
                        monthlyDist += distKm
                        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
                        dailyDistMap[dayOfMonth] = (dailyDistMap[dayOfMonth] ?: 0f) + distKm
                    }
                    // Update acuan titik terakhir HANYA jika jarak melewati ambang batas (bergerak beneran)
                    lastValidLocForDistance = loc
                }
            } else {
                // Inisialisasi awal
                lastValidLocForDistance = loc
            }
            activeDaysSet.add(dateFormat.format(Date(record.timestamp)))
        }

        val dailyDataList = MutableList(30) { 0f }
        calendar.timeInMillis = System.currentTimeMillis()
        val today = calendar.get(Calendar.DAY_OF_MONTH)
        for (i in 0 until 30) {
            val day = today - 29 + i
            if (day > 0) {
                dailyDataList[i] = dailyDistMap[day] ?: 0f
            }
        }

        return MetricsResult(totalDist, monthlyDist, activeDaysSet.size, dailyDataList)
    }

    suspend fun generateCsvData(): String {
        val history = repository.getAllLocationHistory()
        val metrics = calculateMetrics(history)
        
        val sb = java.lang.StringBuilder()
        sb.append("Analytics & Location History Export\n")
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        sb.append("Generated At: ${sdf.format(Date())}\n\n")

        sb.append("--- SUMMARY ---\n")
        sb.append("Metric,Value\n")
        sb.append("This Month Distance (km),${String.format(Locale.US, "%.2f", metrics.monthlyDist)}\n")
        sb.append("Total Distance (km),${String.format(Locale.US, "%.2f", metrics.totalDist)}\n")
        val avg = if (metrics.activeDays > 0) metrics.totalDist / metrics.activeDays else 0f
        sb.append("Avg/day (km),${String.format(Locale.US, "%.2f", avg)}\n")
        sb.append("Active Days,${metrics.activeDays}\n\n")

        sb.append("--- DAILY DISTANCES (Last 30 Days) ---\n")
        sb.append("Day,Distance (km)\n")
        metrics.dailyDataList.forEachIndexed { index, dist ->
            sb.append("${index + 1},${String.format(Locale.US, "%.2f", dist)}\n")
        }
        sb.append("\n")

        sb.append("--- RECENT LOCATIONS ---\n")
        sb.append("Latitude,Longitude,Timestamp\n")
        history.sortedByDescending { it.timestamp }.forEach { loc ->
            sb.append("${loc.latitude},${loc.longitude},${sdf.format(Date(loc.timestamp))}\n")
        }

        return sb.toString()
    }
    
    data class MetricsResult(
        val totalDist: Float,
        val monthlyDist: Float,
        val activeDays: Int,
        val dailyDataList: List<Float>
    )
}
