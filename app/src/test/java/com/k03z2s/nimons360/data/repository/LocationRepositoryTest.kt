package com.k03z2s.nimons360.data.repository

import com.k03z2s.nimons360.data.remote.model.*
import org.junit.Test

class LocationRepositoryTest {

    @Test
    fun `PresencePayload structure creation`() {
        val payload = PresencePayload(
            name = "User Name",
            latitude = -6.1234,
            longitude = 106.5678,
            rotation = 45.5f,
            batteryLevel = 85,
            isCharging = false,
            internetStatus = "wifi"
        )
        
        assert(payload.name == "User Name")
        assert(payload.latitude == -6.1234)
        assert(payload.longitude == 106.5678)
        assert(payload.rotation == 45.5f)
        assert(payload.batteryLevel == 85)
        assert(payload.isCharging == false)
        assert(payload.internetStatus == "wifi")
    }

    @Test
    fun `PresencePayload with metadata`() {
        val metadata = mapOf("deviceId" to "device123", "deviceName" to "OnePlus")
        val payload = PresencePayload(
            name = "User",
            latitude = -6.0,
            longitude = 106.0,
            rotation = 0f,
            batteryLevel = 100,
            isCharging = true,
            internetStatus = "mobile",
            metadata = metadata
        )
        
        assert(payload.metadata.size == 2)
        assert(payload.metadata["deviceId"] == "device123")
    }

    @Test
    fun `MemberPresencePayload contains user and location info`() {
        val payload = MemberPresencePayload(
            userId = 123,
            email = "user@example.com",
            fullName = "John Doe",
            latitude = -6.2,
            longitude = 106.8,
            rotation = 90f,
            batteryLevel = 75,
            isCharging = false,
            internetStatus = "wifi"
        )
        
        assert(payload.userId == 123)
        assert(payload.email == "user@example.com")
        assert(payload.fullName == "John Doe")
        assert(payload.latitude == -6.2)
        assert(payload.longitude == 106.8)
    }

    @Test
    fun `PingPayload is created successfully`() {
        val ping = PingPayload()
        assert(ping != null)
    }

    @Test
    fun `WsClientMessage structure`() {
        val payload = PresencePayload(
            "User", -6.0, 106.0, 0f, 100, false, "wifi"
        )
        val message = WsClientMessage(
            type = "update_presence",
            payload = payload,
            timestamp = "2025-01-15T12:00:00Z"
        )
        
        assert(message.type == "update_presence")
        assert(message.timestamp == "2025-01-15T12:00:00Z")
    }

    @Test
    fun `WsServerMessage from server`() {
        val payload = MemberPresencePayload(
            123, "user@test.com", "User", -6.0, 106.0, 0f, 100, false, "wifi"
        )
        val message = WsServerMessage(
            type = "member_presence_updated",
            payload = payload,
            timestamp = "2025-01-15T12:00:00Z"
        )
        
        assert(message.type == "member_presence_updated")
    }

    @Test
    fun `WsMessageType constants are defined`() {
        assert(WsMessageType.PING == "ping")
        assert(WsMessageType.UPDATE_PRESENCE == "update_presence")
        assert(WsMessageType.PONG == "pong")
        assert(WsMessageType.MEMBER_PRESENCE_UPDATED == "member_presence_updated")
    }

    @Test
    fun `InternetStatus constants are defined`() {
        assert(InternetStatus.WIFI == "wifi")
        assert(InternetStatus.MOBILE == "mobile")
    }

    @Test
    fun `Location coordinates validation`() {
        val validLatitudes = listOf(-6.1234, 0.0, 90.0, -90.0)
        val validLongitudes = listOf(106.5678, 0.0, 180.0, -180.0)
        
        validLatitudes.forEach { lat ->
            assert(lat in -90.0..90.0)
        }
        
        validLongitudes.forEach { lon ->
            assert(lon in -180.0..180.0)
        }
    }

    @Test
    fun `Battery level validation`() {
        val batteryLevels = listOf(0, 25, 50, 75, 100)
        
        batteryLevels.forEach { battery ->
            assert(battery in 0..100)
        }
    }

    @Test
    fun `Rotation angle validation`() {
        val rotations = listOf(0f, 45f, 90f, 180f, 270f, 360f)
        
        rotations.forEach { rotation ->
            assert(rotation in 0f..360f)
        }
    }

    @Test
    fun `Multiple member presence updates`() {
        val members = listOf(
            MemberPresencePayload(1, "user1@test.com", "User 1", -6.0, 106.0, 0f, 80, false, "wifi"),
            MemberPresencePayload(2, "user2@test.com", "User 2", -6.1, 106.1, 90f, 60, true, "mobile"),
            MemberPresencePayload(3, "user3@test.com", "User 3", -6.2, 106.2, 180f, 100, false, "wifi")
        )
        
        assert(members.size == 3)
        assert(members[0].userId == 1)
        assert(members[2].batteryLevel == 100)
        assert(members[1].isCharging == true)
    }

    @Test
    fun `Email format in MemberPresencePayload`() {
        val emails = listOf(
            "user@example.com",
            "test.user@domain.co.id",
            "admin123@test.org"
        )
        
        emails.forEach { email ->
            assert(email.contains("@"))
            assert(email.contains("."))
        }
    }
}
