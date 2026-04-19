package com.k03z2s.nimons360.data.remote

import android.content.Context
import android.content.Intent
import android.util.Log
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.utils.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Wrapper untuk Retrofit with ApiService dan OkHttpClient dengan Interceptor untuk auth dan logging
object RetrofitClient {

    private const val BASE_URL = "https://mad.labpro.hmif.dev/"
    private const val TAG = "RetrofitClient"

    private var apiService: ApiService? = null
    private var appContext: Context? = null
    private val initLock = java.util.concurrent.CountDownLatch(1)
    private var initError: Exception? = null

    // Inisialisasi RetrofitClient dengan Context (untuk akses TokenManager dan broadcast)
    fun initialize(context: Context) {
        try {
            synchronized(this) {
                if (apiService == null) {
                    appContext = context.applicationContext
                    apiService = create(context)
                    android.util.Log.d(TAG, "RetrofitClient initialized successfully")
                }
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "RetrofitClient initialization failed", e)
            initError = e
        } finally {
            initLock.countDown()
        }
    }
    
    fun isInitialized(): Boolean {
        return apiService != null
    }

    // Mendapatkan instance ApiService
    val instance: ApiService
        get() {
            try {
                if (!initLock.await(10, java.util.concurrent.TimeUnit.SECONDS)) {
                    throw IllegalStateException("RetrofitClient initialization timeout (>10s)")
                }
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
                throw IllegalStateException("RetrofitClient initialization interrupted", e)
            }
            
            // Throw error jika initialization gagal
            if (initError != null) {
                throw IllegalStateException("RetrofitClient initialization failed", initError)
            }
            
            // Return instance
            if (apiService == null) {
                throw IllegalStateException(
                    "RetrofitClient.instance is null! " +
                    "Ensure RetrofitClient.initialize(context) was called successfully in MainActivity.onCreate()"
                )
            }
            
            return apiService!!
        }

    private fun create(context: Context): ApiService {

        val tokenManager = TokenManager(context)

        // Logging Interceptor
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (Log.isLoggable(TAG, Log.DEBUG)) 
                HttpLoggingInterceptor.Level.BODY 
            else 
                HttpLoggingInterceptor.Level.NONE
        }

        // Auth Interceptor
        val authInterceptor = okhttp3.Interceptor { chain ->

            // Ambil token dari secure storage
            val token = tokenManager.getToken()

            // Buat request baru dengan tambahan header authorization
            val request = chain.request().newBuilder()
                .apply {
                    token?.let { addHeader("Authorization", "Bearer $it") }
                }
                .build()

            // Proceed dengan request
            val response = chain.proceed(request)

            // Handle token expiration (401 atau 409)
            if (response.code == 401 || response.code == 409) {
                Log.w(TAG, "Token expired (${response.code}). Clearing and redirecting to login.")
                tokenManager.clearAll()

                // Broadcast intent untuk redirect ke login
                val intent = Intent("com.k03z2s.nimons360.TOKEN_EXPIRED")
                context.sendBroadcast(intent)
            }
            response
        }

        // OkHttpClient
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        // Retrofit
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
