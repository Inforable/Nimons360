package com.k03z2s.nimons360.di

import android.content.Context
import android.util.Log
import com.k03z2s.nimons360.data.local.database.AppDatabase
import com.k03z2s.nimons360.data.remote.RetrofitClient
import com.k03z2s.nimons360.data.repository.AuthRepository
import com.k03z2s.nimons360.data.repository.FamilyRepository
import com.k03z2s.nimons360.data.repository.LocationRepository
import com.k03z2s.nimons360.data.repository.NotificationRepository
import com.k03z2s.nimons360.utils.TokenManager

object ServiceLocator {
    private const val TAG = "ServiceLocator"
    
    private var appDatabase: AppDatabase? = null
    private var familyRepository: FamilyRepository? = null
    private var locationRepository: LocationRepository? = null
    private var authRepository: AuthRepository? = null
    private var notificationRepository: NotificationRepository? = null
    private var tokenManager: TokenManager? = null

    // Database
    fun getAppDatabase(context: Context): AppDatabase {
        return appDatabase ?: synchronized(this) {
            appDatabase ?: AppDatabase.getInstance(context).also {
                appDatabase = it
            }
        }
    }

    // Family Repository
    fun getFamilyRepository(context: Context): FamilyRepository {
        return familyRepository ?: synchronized(this) {
            familyRepository ?: run {
                Log.d(TAG, "Creating FamilyRepository...")
                if (!RetrofitClient.isInitialized()) {
                    Log.e(TAG, "RetrofitClient not initialized!")
                    throw IllegalStateException(
                        "RetrofitClient must be initialized before accessing FamilyRepository. "
                    )
                }
                Log.d(TAG, "RetrofitClient is initialized, getting instance...")
                val apiService = RetrofitClient.instance
                val db = getAppDatabase(context)
                Log.d(TAG, "FamilyRepository created successfully")
                FamilyRepository(apiService, db.pinnedFamilyDao())
            }.also {
                familyRepository = it
            }
        }
    }

    // Location Repository
    fun getLocationRepository(context: Context): LocationRepository {
        return locationRepository ?: synchronized(this) {
            locationRepository ?: run {
                val db = getAppDatabase(context)
                LocationRepository(db.favoriteLocationDao(), db.locationHistoryDao())
            }.also {
                locationRepository = it
            }
        }
    }

    // Auth Repository
    fun getAuthRepository(context: Context): AuthRepository {
        return authRepository ?: synchronized(this) {
            authRepository ?: run {
                Log.d(TAG, "Creating AuthRepository...")
                if (!RetrofitClient.isInitialized()) {
                    Log.e(TAG, "RetrofitClient not initialized!")
                    throw IllegalStateException(
                        "RetrofitClient must be initialized before accessing AuthRepository. "
                    )
                }
                Log.d(TAG, "RetrofitClient is initialized, getting instance...")
                val apiService = RetrofitClient.instance
                val tokenManager = TokenManager(context)
                val notificationRepo = getNotificationRepository(context)
                val pinnedFamilyDao = getAppDatabase(context).pinnedFamilyDao()
                Log.d(TAG, "AuthRepository created successfully")
                AuthRepository(apiService, tokenManager, notificationRepo, pinnedFamilyDao)
            }.also {
                authRepository = it
            }
        }
    }

    // Notification Repository
    fun getNotificationRepository(context: Context): NotificationRepository {
        return notificationRepository ?: synchronized(this) {
            notificationRepository ?: run {
                Log.d(TAG, "Creating NotificationRepository...")
                if (!RetrofitClient.isInitialized()) {
                    Log.e(TAG, "RetrofitClient not initialized!")
                    throw IllegalStateException(
                        "RetrofitClient must be initialized before accessing NotificationRepository."
                    )
                }
                val apiService = RetrofitClient.instance
                Log.d(TAG, "NotificationRepository created successfully")
                NotificationRepository(apiService)
            }.also {
                notificationRepository = it
            }
        }
    }

    // Token Manager (singleton)
    fun getTokenManager(context: Context): TokenManager {
        return tokenManager ?: synchronized(this) {
            tokenManager ?: TokenManager(context).also {
                tokenManager = it
            }
        }
    }

    // Reset semua (untuk testing atau logout)
    fun reset() {
        appDatabase = null
        familyRepository = null
        locationRepository = null
        authRepository = null
        notificationRepository = null
        tokenManager = null
    }
}
