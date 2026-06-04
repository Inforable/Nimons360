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

    @androidx.room.Update
    suspend fun updateFavorite(location: FavoriteLocationEntity)

    @Query("SELECT * FROM favorite_locations WHERE id = :id")
    suspend fun getFavoriteById(id: Int): FavoriteLocationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocationPhotos(photo: List<LocationPhotoEntity>)

    @Query("SELECT * FROM favorite_locations WHERE userId = :userId")
    suspend fun getLocationByUser(userId: Int): List<FavoriteLocationEntity>

    @Query("SELECT * FROM location_photos WHERE locationId = :locationId")
    suspend fun getPhotosByLocationId(locationId: Int): List<LocationPhotoEntity>

    @Query("DELETE FROM favorite_locations WHERE id = :id AND userId = :userId")
    suspend fun deleteFavorite(id: Int, userId: Int)

    @Query("DELETE FROM favorite_locations WHERE userId = :userId")
    suspend fun clearAllFavoritesForUser(userId: Int)
}