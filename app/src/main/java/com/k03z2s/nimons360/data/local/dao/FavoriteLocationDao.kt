package com.k03z2s.nimons360.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.k03z2s.nimons360.data.local.entity.FavoriteLocationEntity

@Dao
interface FavoriteLocationDao {
    // Ambil semua favorite location milik user
    @Query("SELECT * FROM favorite_locations WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllFavorites(userId: Int): LiveData<List<FavoriteLocationEntity>>

    // Tambah favorite location baru
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(location: FavoriteLocationEntity)

    // Hapus favorite location berdasarkan id
    @Query("DELETE FROM favorite_locations WHERE id = :id AND userId = :userId")
    suspend fun deleteFavorite(id: Int, userId: Int)

    // Hapus semua favorite location milik user
    @Query("DELETE FROM favorite_locations WHERE userId = :userId")
    suspend fun clearAllFavoritesForUser(userId: Int)
}