package com.k03z2s.nimons360.data.remote.model

// Member
data class FamilyMember(
    val id: Int? = null, // Nullable untuk discover dan non-member
    val fullName: String,
    val email: String,
    val joinedAt: String? = null, // Nullable untuk discover dan non-member
    val profileImageUrl: String? = null
)

// Family

// List semua family 
data class FamilyItem(
    val id: Int,
    val name: String,
    val iconUrl: String
)

// Family milik user
data class MyFamilyItem(
    val id: Int,
    val name: String,
    val iconUrl: String,
    val familyCode: String,
    val createdAt: String,
    val updatedAt: String,
    val members: List<FamilyMember>
)

// Get random families
data class DiscoverFamily(
    val id: Int,
    val name: String,
    val iconUrl: String,
    val createdAt: String,
    val members: List<FamilyMember>
)

// Detail family
data class FamilyDetail(
    val id: Int,
    val name: String,
    val iconUrl: String,
    val isMember: Boolean,
    val familyCode: String? = null, // null jika isMember = false
    val createdAt: String,
    val updatedAt: String,
    val members: List<FamilyMember>
)

// Response wrappers

data class FamilyListResponse(
    val data: List<FamilyItem>
)

data class MyFamilyListResponse(
    val data: List<MyFamilyItem>
)

data class DiscoverFamiliesResponse(
    val data: List<DiscoverFamily>
)

data class FamilyDetailResponse(
    val data: FamilyDetail
)

// Request Bodies

data class CreateFamilyRequest(
    val name: String,
    val iconUrl: String
)

data class JoinFamilyRequest(
    val familyId: Int,
    val familyCode: String
)

data class LeaveFamilyRequest(
    val familyId: Int
)

// Response Bodies

data class JoinResponse(
    val data: JoinData
)

data class JoinData(
    val joined: Boolean
)

data class LeaveResponse(
    val data: LeaveData
)

data class LeaveData(
    val left: Boolean
)