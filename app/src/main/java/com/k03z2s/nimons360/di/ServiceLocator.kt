package com.k03z2s.nimons360.di

import android.content.Context
import com.k03z2s.nimons360.data.local.database.AppDatabase
import com.k03z2s.nimons360.data.remote.RetrofitClient
import com.k03z2s.nimons360.data.repository.AuthRepository
import com.k03z2s.nimons360.data.repository.FamilyRepository
import com.k03z2s.nimons360.data.repository.LocationRepository
import com.k03z2s.nimons360.utils.TokenManager

object ServiceLocator {
    
    private var appDatabase: AppDatabase? = null
    private var familyRepository: FamilyRepository? = null
    private var locationRepository: LocationRepository? = null
    private var authRepository: AuthRepository? = null

    // Database
    fun getAppDatabase(context: Context): AppDatabase {
        return appDatabase ?: AppDatabase.getInstance(context).also {
            appDatabase = it
        }
    }

    // Family Repository
    fun getFamilyRepository(context: Context): FamilyRepository {
        return familyRepository ?: run {
            val apiService = RetrofitClient.instance
            val db = getAppDatabase(context)
            FamilyRepository(apiService, db.pinnedFamilyDao())
        }.also {
            familyRepository = it
        }
    }

    // Location Repository
    fun getLocationRepository(context: Context): LocationRepository {
        return locationRepository ?: run {
            val db = getAppDatabase(context)
            LocationRepository(db.favoriteLocationDao())
        }.also {
            locationRepository = it
        }
    }

    // Auth Repository
    fun getAuthRepository(context: Context): AuthRepository {
        return authRepository ?: run {
            val apiService = RetrofitClient.instance
            val tokenManager = TokenManager(context)
            AuthRepository(apiService, tokenManager)
        }.also {
            authRepository = it
        }
    }

    // Token Manager (singleton)
    private var tokenManager: TokenManager? = null
    fun getTokenManager(context: Context): TokenManager {
        return tokenManager ?: TokenManager(context).also {
            tokenManager = it
        }
    }

    // Reset semua (untuk testing atau logout)
    fun reset() {
        appDatabase = null
        familyRepository = null
        locationRepository = null
        authRepository = null
        tokenManager = null
    }
}
