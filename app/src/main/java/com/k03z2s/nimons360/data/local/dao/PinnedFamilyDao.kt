package com.k03z2s.nimons360.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.k03z2s.nimons360.data.local.entity.PinnedFamilyEntity

@Dao
interface PinnedFamilyDao {
    @Query("SELECT * FROM pinned_families WHERE userId = :userId")
    fun getAllPinned(userId: Int): LiveData<List<PinnedFamilyEntity>>

    @Query("SELECT familyId FROM pinned_families WHERE userId = :userId")
    suspend fun getPinnedIds(userId: Int): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun pin(family: PinnedFamilyEntity)

    @Query("DELETE FROM pinned_families WHERE familyId = :familyId AND userId = :userId")
    suspend fun unpin(familyId: Int, userId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM pinned_families WHERE familyId = :familyId AND userId = :userId)")
    suspend fun isPinned(familyId: Int, userId: Int): Boolean

    @Query("DELETE FROM pinned_families WHERE userId = :userId")
    suspend fun clearAllPinsForUser(userId: Int)
}
