package com.k03z2s.nimons360.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "pinned_families",
    primaryKeys = ["familyId", "userId"]
)
data class PinnedFamilyEntity(
    val familyId: Int,
    val userId: Int,
    val familyName: String,
    val iconUrl: String,
    val pinnedAt: Long = System.currentTimeMillis()
)