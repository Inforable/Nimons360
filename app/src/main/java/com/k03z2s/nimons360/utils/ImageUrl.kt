package com.k03z2s.nimons360.utils

/**
 * The API returns profile images as relative paths (e.g. "/uploads/123.png").
 * Glide needs an absolute URL, so prefix the API base when the value isn't already absolute.
 */
object ImageUrl {
    private const val BASE = "https://mad.labpro.hmif.dev/"

    fun toAbsolute(url: String?): String? {
        if (url.isNullOrBlank()) return null
        return if (url.startsWith("http", ignoreCase = true)) url
        else BASE + url.removePrefix("/")
    }
}
