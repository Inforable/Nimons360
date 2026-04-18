package com.k03z2s.nimons360.domain

// Custom exception untuk API errors
sealed class ApiException(message: String, val code: Int? = null) : Exception(message) {
    
    // Authentication failed (401/409 - token invalid/expired)
    data class AuthException(
        val statusCode: Int,
        val errorMsg: String
    ) : ApiException("Auth failed: $errorMsg", statusCode)
    
    // Network HTTP errors
    data class NetworkException(
        val statusCode: Int,
        val errorMsg: String
    ) : ApiException("Network error: $errorMsg", statusCode)
    
    // Server errors (5xx)
    data class ServerException(
        val statusCode: Int,
        val errorMsg: String
    ) : ApiException("Server error: $errorMsg", statusCode)
    
    // HTTP client errors (4xx except 401/409)
    data class HttpException(
        val statusCode: Int,
        val errorMsg: String
    ) : ApiException("HTTP error $statusCode: $errorMsg", statusCode)
    
    // JSON parsing errors
    data class ParseException(
        val errorMsg: String
    ) : ApiException("Parse error: $errorMsg")
    
    // Database errors
    data class DatabaseException(
        val errorMsg: String
    ) : ApiException("Database error: $errorMsg")
    
    // WebSocket errors
    data class WebSocketException(
        val errorMsg: String
    ) : ApiException("WebSocket error: $errorMsg")
    
    // Unexpected exceptions (e.g. null pointer, etc.)
    data class UnknownException(
        val errorMsg: String
    ) : ApiException("Unknown error: $errorMsg")
}
