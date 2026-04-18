package com.k03z2s.nimons360.data.repository

import android.util.Log
import com.k03z2s.nimons360.data.local.dao.PinnedFamilyDao
import com.k03z2s.nimons360.data.local.entity.PinnedFamilyEntity
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.data.remote.model.*
import com.k03z2s.nimons360.domain.ApiException

class FamilyRepository(
    private val apiService: ApiService,
    private val pinnedFamilyDao: PinnedFamilyDao
) {
    companion object {
        private const val TAG = "FamilyRepository"
    }

    /**
     * Ambil semua family yang tersedia
     */
    suspend fun getAllFamilies(): Result<List<FamilyItem>> {
        return try {
            val response = apiService.getAllFamilies()
            if (response.isSuccessful) {
                val families = response.body()?.data ?: emptyList()
                Result.success(families)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memuat daftar family"
                val exception = if (response.code() >= 500) {
                    ApiException.ServerException(response.code(), errorMsg)
                } else {
                    ApiException.NetworkException(response.code(), errorMsg)
                }
                Result.failure(exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "getAllFamilies error", e)
            Result.failure(ApiException.UnknownException(e.message ?: "Unknown error"))
        }
    }

    /**
     * Ambil family yang sudah diikuti oleh user
     */
    suspend fun getMyFamilies(): Result<List<MyFamilyItem>> {
        return try {
            val response = apiService.getMyFamilies()
            if (response.isSuccessful) {
                val families = response.body()?.data ?: emptyList()
                Result.success(families)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memuat family Anda"
                val exception = if (response.code() >= 500) {
                    ApiException.ServerException(response.code(), errorMsg)
                } else {
                    ApiException.NetworkException(response.code(), errorMsg)
                }
                Result.failure(exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "getMyFamilies error", e)
            Result.failure(ApiException.UnknownException(e.message ?: "Unknown error"))
        }
    }

    /**
     * Ambil 5 random family untuk discover
     */
    suspend fun discoverFamilies(): Result<List<DiscoverFamily>> {
        return try {
            val response = apiService.discoverFamilies()
            if (response.isSuccessful) {
                val families = response.body()?.data ?: emptyList()
                Result.success(families)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memuat discover family"
                val exception = if (response.code() >= 500) {
                    ApiException.ServerException(response.code(), errorMsg)
                } else {
                    ApiException.NetworkException(response.code(), errorMsg)
                }
                Result.failure(exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "discoverFamilies error", e)
            Result.failure(ApiException.UnknownException(e.message ?: "Unknown error"))
        }
    }

    /**
     * Ambil detail family berdasarkan ID
     */
    suspend fun getFamilyDetail(familyId: Int): Result<FamilyDetail> {
        return try {
            val response = apiService.getFamilyDetail(familyId)
            if (response.isSuccessful) {
                val detail = response.body()?.data
                if (detail != null) {
                    Result.success(detail)
                } else {
                    Result.failure(ApiException.ParseException("Family detail response is null"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memuat detail family"
                val exception = if (response.code() >= 500) {
                    ApiException.ServerException(response.code(), errorMsg)
                } else {
                    ApiException.NetworkException(response.code(), errorMsg)
                }
                Result.failure(exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "getFamilyDetail error", e)
            Result.failure(ApiException.UnknownException(e.message ?: "Unknown error"))
        }
    }

    /**
     * Buat family baru
     */
    suspend fun createFamily(name: String, iconUrl: String): Result<FamilyDetail> {
        return try {
            val request = CreateFamilyRequest(name, iconUrl)
            val response = apiService.createFamily(request)
            if (response.isSuccessful) {
                val detail = response.body()?.data
                if (detail != null) {
                    Result.success(detail)
                } else {
                    Result.failure(ApiException.ParseException("Create family response is null"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal membuat family"
                val exception = if (response.code() >= 500) {
                    ApiException.ServerException(response.code(), errorMsg)
                } else {
                    ApiException.NetworkException(response.code(), errorMsg)
                }
                Result.failure(exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "createFamily error", e)
            Result.failure(ApiException.UnknownException(e.message ?: "Unknown error"))
        }
    }

    /**
     * Bergabung ke family dengan code
     */
    suspend fun joinFamily(familyId: Int, code: String): Result<Unit> {
        return try {
            val request = JoinFamilyRequest(familyId, code)
            val response = apiService.joinFamily(request)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal bergabung ke family"
                val exception = if (response.code() >= 500) {
                    ApiException.ServerException(response.code(), errorMsg)
                } else {
                    ApiException.NetworkException(response.code(), errorMsg)
                }
                Result.failure(exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "joinFamily error", e)
            Result.failure(ApiException.UnknownException(e.message ?: "Unknown error"))
        }
    }

    /**
     * Keluar dari family
     */
    suspend fun leaveFamily(familyId: Int): Result<Unit> {
        return try {
            val request = LeaveFamilyRequest(familyId)
            val response = apiService.leaveFamily(request)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal keluar dari family"
                val exception = if (response.code() >= 500) {
                    ApiException.ServerException(response.code(), errorMsg)
                } else {
                    ApiException.NetworkException(response.code(), errorMsg)
                }
                Result.failure(exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "leaveFamily error", e)
            Result.failure(ApiException.UnknownException(e.message ?: "Unknown error"))
        }
    }

    /**
     * Ambil semua ID family yang sudah di-pin oleh user
     */
    suspend fun getPinnedFamilyIds(userId: Int): Result<Set<Int>> {
        return try {
            val ids = pinnedFamilyDao.getPinnedIds(userId)
            Result.success(ids.toSet())
        } catch (e: Exception) {
            Log.e(TAG, "getPinnedFamilyIds error", e)
            Result.failure(ApiException.DatabaseException(e.message ?: "Database error"))
        }
    }

    /**
     * Pin family (simpan ke local database)
     */
    suspend fun pinFamily(
        familyId: Int,
        userId: Int,
        familyName: String,
        iconUrl: String
    ): Result<Unit> {
        return try {
            val entity = PinnedFamilyEntity(
                familyId = familyId,
                userId = userId,
                familyName = familyName,
                iconUrl = iconUrl
            )
            pinnedFamilyDao.pin(entity)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "pinFamily error", e)
            Result.failure(ApiException.DatabaseException(e.message ?: "Failed to pin family"))
        }
    }

    /**
     * Unpin family (hapus dari local database)
     */
    suspend fun unpinFamily(familyId: Int, userId: Int): Result<Unit> {
        return try {
            pinnedFamilyDao.unpin(familyId, userId)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "unpinFamily error", e)
            Result.failure(ApiException.DatabaseException(e.message ?: "Failed to unpin family"))
        }
    }

    /**
     * Cek apakah family sudah di-pin
     */
    suspend fun isFamilyPinned(familyId: Int, userId: Int): Result<Boolean> {
        return try {
            val isPinned = pinnedFamilyDao.isPinned(familyId, userId)
            Result.success(isPinned)
        } catch (e: Exception) {
            Log.e(TAG, "isFamilyPinned error", e)
            Result.failure(ApiException.DatabaseException(e.message ?: "Database error"))
        }
    }
}
