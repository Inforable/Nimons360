package com.k03z2s.nimons360.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pinned_families")
data class PinnedFamilyEntity(
    @PrimaryKey val familyId: Int,
    val userId: Int,
    val familyName: String,
    val iconUrl: String
)