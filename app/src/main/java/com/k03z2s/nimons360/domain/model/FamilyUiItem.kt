package com.k03z2s.nimons360.domain.model

data class FamilyUiItem(
    val id: Int,
    val name: String,
    val iconUrl: String,
    val isPinned: Boolean = false,
    val isMyFamily: Boolean = false,
    val memberCount: Int = 0,
    val memberNames: List<String> = emptyList() 
)