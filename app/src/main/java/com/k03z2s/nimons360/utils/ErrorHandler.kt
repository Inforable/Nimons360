package com.k03z2s.nimons360.utils

import com.k03z2s.nimons360.domain.ApiException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ErrorHandler {
    
    fun getUserFriendlyMessage(exception: Throwable): String {
        return when (exception) {
            is ApiException.AuthException -> {
                // 401 - Invalid credentials
                when (exception.statusCode) {
                    401 -> "Email atau password salah"
                    409 -> "Akun sudah terdaftar atau data tidak valid"
                    else -> "Autentikasi gagal, coba lagi"
                }
            }
            
            is ApiException.NetworkException -> {
                // 4xx HTTP errors (kecuali 401/409)
                when (exception.statusCode) {
                    400 -> "Data tidak valid, periksa kembali"
                    403 -> "Anda tidak memiliki akses"
                    404 -> "Data tidak ditemukan"
                    408 -> "Koneksi timeout, coba lagi"
                    422 -> "Data tidak valid"
                    429 -> "Terlalu banyak permintaan, tunggu sebentar"
                    else -> "Permintaan gagal, coba lagi"
                }
            }
            
            // 5xx Server errors
            is ApiException.ServerException -> {
                "Server sedang bermasalah, coba lagi nanti"
            }
            
            is ApiException.ParseException -> {
                "Data dari server tidak valid"
            }
            
            is ApiException.DatabaseException -> {
                "Gagal mengakses data lokal"
            }
            
            is ApiException.WebSocketException -> {
                "Koneksi real-time terputus"
            }
            
            is ApiException.HttpException -> {
                "Terjadi kesalahan HTTP"
            }
            
            is ApiException.UnknownException -> {
                "Terjadi kesalahan yang tidak terduga"
            }
            
            // Network connectivity issues
            is UnknownHostException -> "Tidak ada koneksi internet"
            is SocketTimeoutException -> "Koneksi timeout, periksa jaringan Anda"
            is IOException -> "Koneksi jaringan gagal"
            
            // Other exceptions
            else -> exception.message ?: "Terjadi kesalahan, coba lagi"
        }
    }
    
    fun getFieldErrorMessage(fieldError: String): String? {
        return when {
            fieldError.contains("email", ignoreCase = true) -> "Email tidak valid"
            fieldError.contains("password", ignoreCase = true) -> "Password minimal 6 karakter"
            fieldError.contains("name", ignoreCase = true) -> "Nama tidak boleh kosong"
            fieldError.contains("required", ignoreCase = true) -> "Field ini wajib diisi"
            else -> null
        }
    }
}
