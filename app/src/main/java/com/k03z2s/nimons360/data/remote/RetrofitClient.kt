package com.k03z2s.nimons360.data.remote

import android.content.Context
import android.content.Intent
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.utils.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton yang menyediakan satu instance ApiService untuk App
 * Biar OkHttpClient dan Retrofit ga dibuat berulang kali
 */
object RetrofitClient {

    private const val BASE_URL = "https://mad.labpro.hmif.dev/"

    private var apiService: ApiService? = null
    private var appContext: Context? = null

    /**
     * Initialize RetrofitClient dengan context aplikasi
     * Harus dipanggil satu kali saat app startup
     */
    fun initialize(context: Context) {
        if (apiService == null) {
            appContext = context.applicationContext
            apiService = create(context)
        }
    }

    /**
     * Ambil instance ApiService
     * Jika belum diinisialisasi, throw exception
     */
    val instance: ApiService
        get() {
            return apiService ?: throw IllegalStateException(
                "RetrofitClient belum diinisialisasi. " +
                "Panggil RetrofitClient.initialize(context) terlebih dahulu di Application atau MainActivity"
            )
        }

    private fun create(context: Context): ApiService {

        val tokenManager = TokenManager(context)

        // Logging Interceptor
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Auth Interceptor
        val authInterceptor = okhttp3.Interceptor { chain ->

            // Ambil token
            val token = tokenManager.getToken()

            // Buat request baru dengan tambahn header authorization
            val request = chain.request().newBuilder()
                .apply {
                    token?.let { addHeader("Authorization", "Bearer $it")}
                }
                .build()

            // Next request to server
            val response = chain.proceed(request)

            if (response.code == 409) {
                tokenManager.clearAll()

                // Broadcasr intent ke app kalo token sudah expired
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
