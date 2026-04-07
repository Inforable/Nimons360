package com.k03z2s.nimons360.data.remote.model

data class FamilyItem(
    val id: Int,
    val name: String,
    val iconUrl: String
)

data class MyFamilyItem(
    val id: Int,
    val name: String,
    val iconUrl: String,
    val familyCode: String,
    val createdAt: String,
    val updatedAt: String,
    val members: List<FamilyMember>
)

data class FamilyMember(
    val id: Int,
    val fullName: String,
    val email: String,
    val joinedAt: String
)

data class FamilyListResponse(
    val data: List<FamilyItem>
)

data class MyFamilyListResponse(
    val data: List<MyFamilyItem>
)
