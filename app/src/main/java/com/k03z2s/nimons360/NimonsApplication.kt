package com.k03z2s.nimons360

import android.app.Application
import android.util.Log
import com.k03z2s.nimons360.di.ServiceLocator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class NimonsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        Log.d("NimonsApplication", "Application created, pre-initializing resources on background thread...")
        
        // Pre-initialize all singletons on background thread to avoid UI freeze
        @Suppress("DelicatedApi")
        GlobalScope.launch(Dispatchers.IO) {
            try {
                Log.d("NimonsApplication", "Pre-initializing AppDatabase...")
                ServiceLocator.getAppDatabase(this@NimonsApplication)
                Log.d("NimonsApplication", "AppDatabase initialized")
                
                Log.d("NimonsApplication", "Pre-initializing FamilyRepository...")
                ServiceLocator.getFamilyRepository(this@NimonsApplication)
                Log.d("NimonsApplication", "FamilyRepository initialized")
                
                Log.d("NimonsApplication", "Pre-initializing LocationRepository...")
                ServiceLocator.getLocationRepository(this@NimonsApplication)
                Log.d("NimonsApplication", "LocationRepository initialized")
                
                Log.d("NimonsApplication", "Pre-initializing AuthRepository...")
                ServiceLocator.getAuthRepository(this@NimonsApplication)
                Log.d("NimonsApplication", "AuthRepository initialized")
                
                Log.d("NimonsApplication", "All resources pre-initialized successfully")
            } catch (e: Exception) {
                Log.e("NimonsApplication", "Failed to pre-initialize resources", e)
            }
        }
    }
}
