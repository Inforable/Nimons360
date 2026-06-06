package com.k03z2s.nimons360.data.remote.api

import retrofit2.Response
import retrofit2.http.*
import com.k03z2s.nimons360.data.remote.model.*
import retrofit2.http.HTTP

interface ApiService {

    // Auth

    // Login dengan email dan password
    @POST("api/login")
    suspend fun login(
        @Body body: LoginRequest
    ): Response<LoginResponse>

    // Ambil profile user yang sedang login
    @GET("api/me")
    suspend fun getMyProfile(): Response<UserResponse>

    // Edit nama user
    @PATCH("api/me")
    suspend fun updateProfile(
        @Body body: UpdateProfileRequest
    ): Response<UserResponse>

    // Upload foto profil
    @Multipart
    @POST("api/me/photo")
    suspend fun uploadProfilePhoto(
        @Part photo: okhttp3.MultipartBody.Part
    ): Response<UserResponse>

    // Families
    
    // Ambil semua family untuk ALL
    @GET("api/families")
    suspend fun getAllFamilies(): Response<FamilyListResponse>

    // Ambil family user
    @GET("api/me/families")
    suspend fun getMyFamilies(): Response<MyFamilyListResponse>

    // Ambil random family
    @GET("api/families/discover")
    suspend fun discoverFamilies(): Response<DiscoverFamiliesResponse>

    // Ambil detail family
    @GET("api/families/{familyId}")
    suspend fun getFamilyDetail(
        @Path("familyId") familyId: Int
    ): Response<FamilyDetailResponse>

    // Create family baru
    @POST("api/families")
    suspend fun createFamily(
        @Body body: CreateFamilyRequest
    ): Response<FamilyDetailResponse>

    // Join ke family denagn family code
    @POST("api/families/join")
    suspend fun joinFamily(
        @Body body: JoinFamilyRequest
    ): Response<JoinResponse>

    // Leave dari family
    @POST("api/families/leave")
    suspend fun leaveFamily(
        @Body body: LeaveFamilyRequest
    ): Response<LeaveResponse>

    // Notifications

    // Daftarkan FCM token device ke server
    @POST("api/notifications/subscribe")
    suspend fun subscribeToken(
        @Body body: FcmSubscribeRequest
    ): Response<NotifDataResponse<SubscribeResponse>>

    // Hapus FCM token device dari server — backend tidak butuh request body,
    // identifikasi dilakukan via auth token
    @HTTP(method = "POST", path = "api/notifications/unsubscribe", hasBody = false)
    suspend fun unsubscribeToken(): Response<NotifDataResponse<UnsubscribeResponse>>

    // Kirim notifikasi broadcast ke semua member dalam satu family
    @POST("api/notifications/send")
    suspend fun sendFamilyNotification(
        @Body body: SendNotificationRequest
    ): Response<NotifDataResponse<SendNotifResponse>>

    // Kirim greeting ke satu member tertentu
    @POST("api/notifications/greeting")
    suspend fun sendGreeting(
        @Body body: SendGreetingRequest
    ): Response<NotifDataResponse<GreetingResponse>>
}
