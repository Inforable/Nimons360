package com.k03z2s.nimons360.domain

/**
 * Custom exception hierarchy untuk API errors.
 * Provides type-safe error handling across the app.
 */
sealed class ApiException(message: String, val code: Int? = null) : Exception(message) {
    
    /**
     * Authentication failed (401/409 - token invalid/expired)
     */
    data class AuthException(
        val statusCode: Int,
        val errorMsg: String
    ) : ApiException("Auth failed: $errorMsg", statusCode)
    
    /**
     * Network connectivity issues
     */
    data class NetworkException(
        val throwable: Throwable
    ) : ApiException(throwable.message ?: "Network error")
    
    /**
     * Server-side errors (5xx)
     */
    data class ServerException(
        val statusCode: Int,
        val errorMsg: String
    ) : ApiException("Server error: $errorMsg", statusCode)
    
    /**
     * HTTP client errors (4xx except 401/409)
     */
    data class HttpException(
        val statusCode: Int,
        val errorMsg: String
    ) : ApiException("HTTP error $statusCode: $errorMsg", statusCode)
    
    /**
     * Unknown/unexpected errors
     */
    data class UnknownException(
        val throwable: Throwable
    ) : ApiException(throwable.message ?: "Unknown error")
}
