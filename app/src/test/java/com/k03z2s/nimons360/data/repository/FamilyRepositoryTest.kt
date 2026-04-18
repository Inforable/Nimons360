package com.k03z2s.nimons360.data.repository

import com.k03z2s.nimons360.data.remote.model.*
import org.junit.Test

class FamilyRepositoryTest {

    @Test
    fun `FamilyItem data class creation`() {
        val family = FamilyItem(id = 1, name = "Test Family", iconUrl = "url1")
        
        assert(family.id == 1)
        assert(family.name == "Test Family")
        assert(family.iconUrl == "url1")
    }

    @Test
    fun `MyFamilyItem data class with members`() {
        val members = listOf(
            FamilyMember(id = 1, fullName = "Member 1", email = "member1@test.com")
        )
        val family = MyFamilyItem(
            id = 1,
            name = "My Family",
            iconUrl = "url",
            familyCode = "CODE123",
            createdAt = "2025-01-01",
            updatedAt = "2025-01-02",
            members = members
        )
        
        assert(family.familyCode == "CODE123")
        assert(family.members.size == 1)
    }

    @Test
    fun `FamilyDetail with isMember flag`() {
        val detail = FamilyDetail(
            id = 1,
            name = "Family",
            iconUrl = "url",
            isMember = true,
            familyCode = "CODE",
            createdAt = "2025-01-01",
            updatedAt = "2025-01-01",
            members = emptyList()
        )
        
        assert(detail.isMember == true)
        assert(detail.familyCode == "CODE")
    }

    @Test
    fun `FamilyListResponse wraps families`() {
        val families = listOf(
            FamilyItem(1, "Family 1", "url1"),
            FamilyItem(2, "Family 2", "url2")
        )
        val response = FamilyListResponse(data = families)
        
        assert(response.data.size == 2)
        assert(response.data[0].id == 1)
    }

    @Test
    fun `CreateFamilyRequest structure`() {
        val request = CreateFamilyRequest(
            name = "New Family",
            iconUrl = "file:///android_asset/icon.png"
        )
        
        assert(request.name == "New Family")
        assert(request.iconUrl.contains("icon.png"))
    }

    @Test
    fun `JoinFamilyRequest with familyCode`() {
        val request = JoinFamilyRequest(
            familyId = 1,
            familyCode = "VALID_CODE"
        )
        
        assert(request.familyId == 1)
        assert(request.familyCode == "VALID_CODE")
    }

    @Test
    fun `LeaveFamilyRequest structure`() {
        val request = LeaveFamilyRequest(familyId = 1)
        
        assert(request.familyId == 1)
    }

    @Test
    fun `JoinResponse wraps boolean result`() {
        val response = JoinResponse(data = JoinData(data = true))
        
        assert(response.data.data == true)
    }

    @Test
    fun `LeaveResponse wraps boolean result`() {
        val response = LeaveResponse(data = LeaveData(data = true))
        
        assert(response.data.data == true)
    }

    @Test
    fun `FamilyMember with optional fields`() {
        val memberWithData = FamilyMember(
            id = 1,
            fullName = "User Name",
            email = "user@example.com",
            joinedAt = "2025-01-01"
        )
        
        assert(memberWithData.id == 1)
        assert(memberWithData.joinedAt != null)
    }

    @Test
    fun `FamilyMember without optional fields`() {
        val memberWithoutData = FamilyMember(
            fullName = "User Name",
            email = "user@example.com"
        )
        
        assert(memberWithoutData.id == null)
        assert(memberWithoutData.joinedAt == null)
    }
}
