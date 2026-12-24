package com.example.heroapp.util

import java.util.Locale

enum class HeroImageSize(val path: String) {
    XS("xs"),
    SM("sm"),
    MD("md"),
    LG("lg")
}

/**
 * Resolves hero portrait URLs away from superherodb.com (which now returns HTTP 403)
 * to the public jsDelivr CDN mirror of akabab/superhero-api.
 */
object HeroImageUrlResolver {
    const val CDN_BASE_URL = "https://cdn.jsdelivr.net/gh/akabab/superhero-api@0.3.0/api/images"
    private const val BLOCKED_HOST = "superherodb.com"
    private val INVALID_SLUG_CHARS = Regex("[^a-z0-9!.]+")

    fun resolve(
        id: String,
        name: String,
        rawUrl: String?,
        size: HeroImageSize = HeroImageSize.MD
    ): String {
        val trimmedUrl = rawUrl?.trim().orEmpty()
        if (trimmedUrl.isNotEmpty() && !isBlockedSource(trimmedUrl)) {
            return if (trimmedUrl.startsWith("http://", ignoreCase = true)) {
                "https://" + trimmedUrl.removePrefix("http://").removePrefix("HTTP://")
            } else {
                trimmedUrl
            }
        }
        return buildCdnUrl(id = id, name = name, size = size)
    }

    fun buildCdnUrl(
        id: String,
        name: String,
        size: HeroImageSize = HeroImageSize.MD
    ): String {
        val cleanId = id.trim()
        val slug = buildSlug(name)
        if (cleanId.isEmpty() || slug.isEmpty()) return ""
        return "$CDN_BASE_URL/${size.path}/$cleanId-$slug.jpg"
    }

    fun buildSlug(name: String): String {
        return name.trim()
            .lowercase(Locale.ROOT)
            .replace("'", "")
            .replace(INVALID_SLUG_CHARS, "-")
            .trim('-')
    }

    fun isBlockedSource(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        return url.contains(BLOCKED_HOST, ignoreCase = true)
    }
}
