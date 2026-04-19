package com.k03z2s.nimons360

import android.app.Application
import android.util.Log

class NimonsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Log.d("NimonsApplication", "Application created")
    }
}
