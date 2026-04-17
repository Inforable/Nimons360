package com.k03z2s.nimons360.utils

import com.k03z2s.nimons360.domain.ApiException
import java.io.IOException
import java.net.SocketTimeoutException

// Helper untuk mengkonversi exception ke user-friendly message
object ErrorMessageHelper {
    
    fun getErrorMessage(exception: Exception): String {
        return when (exception) {
            // API Exceptions
            is ApiException.AuthException -> 
                "Sesi Anda telah berakhir. Silakan login kembali."
            
            is ApiException.ServerException -> 
                "Server sedang mengalami gangguan. Coba lagi nanti."
            
            is ApiException.HttpException -> {
                when (exception.statusCode) {
                    400 -> "Input tidak valid. Periksa kembali data Anda."
                    404 -> "Data tidak ditemukan."
                    else -> "Terjadi kesalahan (${exception.statusCode}). Coba lagi."
                }
            }
            
            is ApiException.NetworkException -> 
                "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
            
            is ApiException.UnknownException -> 
                "Terjadi kesalahan yang tidak terduga. Coba lagi nanti."
            
            // Network Exceptions
            is SocketTimeoutException -> 
                "Koneksi timeout. Silakan coba lagi dengan koneksi yang lebih stabil."
            
            is java.net.ConnectException -> 
                "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
            
            is IOException -> 
                "Terjadi masalah jaringan. Silakan coba lagi."
            
            // Default
            else -> exception.message?.takeIf { it.isNotEmpty() } 
                ?: "Terjadi kesalahan. Silakan coba lagi."
        }
    }
    
    // Get detailed error message with cause
    fun getDetailedErrorMessage(exception: Exception): String {
        val basicMessage = getErrorMessage(exception)
        val cause = exception.cause?.message ?: ""
        return if (cause.isNotEmpty()) "$basicMessage\nCause: $cause" else basicMessage
    }
}
