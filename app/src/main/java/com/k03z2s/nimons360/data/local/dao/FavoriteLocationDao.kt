package com.k03z2s.nimons360.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.k03z2s.nimons360.data.local.entity.FavoriteLocationEntity
import com.k03z2s.nimons360.data.local.entity.LocationPhotoEntity

@Dao
interface FavoriteLocationDao {
    @Query("SELECT * FROM favorite_locations WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllFavorites(userId: Int): LiveData<List<FavoriteLocationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(location: FavoriteLocationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocationPhotos(photo: List<LocationPhotoEntity>)

    @Query("SELECT * FROM favorite_locations WHERE userId = :userId")
    suspend fun getLocationByUser(userId: Int): List<FavoriteLocationEntity>

    @Query("DELETE FROM favorite_locations WHERE id = :id AND userId = :userId")
    suspend fun deleteFavorite(id: Int, userId: Int)

    @Query("DELETE FROM favorite_locations WHERE userId = :userId")
    suspend fun clearAllFavoritesForUser(userId: Int)
}