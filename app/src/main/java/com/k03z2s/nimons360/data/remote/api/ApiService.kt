package com.k03z2s.nimons360.data.remote.api

import retrofit2.Response
import retrofit2.http.GET
import com.k03z2s.nimons360.data.remote.model.FamilyListResponse
import com.k03z2s.nimons360.data.remote.model.MyFamilyListResponse

interface ApiService {
    // Ambil semua family untuk ALL
    @GET("api/families")
    suspend fun getAllFamilies(): Response<FamilyListResponse>

    // Ambil family user
    @GET("api/me/families")
    suspend fun getMyFamilies(): Response<MyFamilyListResponse>
}
