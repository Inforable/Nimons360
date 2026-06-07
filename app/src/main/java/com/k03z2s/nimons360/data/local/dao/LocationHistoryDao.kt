package com.k03z2s.nimons360.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.k03z2s.nimons360.data.local.entity.LocationHistoryEntity

@Dao
interface LocationHistoryDao {
    @Insert
    suspend fun insertLocationHistory(locationHistory: LocationHistoryEntity)

    @Query("SELECT * FROM location_history ORDER BY timestamp ASC")
    suspend fun getAllLocationHistory(): List<LocationHistoryEntity>
}
