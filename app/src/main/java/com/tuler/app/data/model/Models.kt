package com.tuler.app.data.model

/**
 * Supported content sources. Domains are used both for detecting pasted links
 * and for scoping WebView cookies when signing out of a platform.
 */
enum class Platform(
    val key: String,
    val label: String,
    val homeUrl: String,
    val domains: List<String>,
    val accentHex: Long,
) {
    INSTAGRAM(
        key = "instagram",
        label = "Instagram",
        homeUrl = "https://www.instagram.com/reels/",
        domains = listOf("instagram.com", "cdninstagram.com"),
        accentHex = 0xFFE1306CL,
    ),
    YOUTUBE(
        key = "youtube",
        label = "YouTube",
        homeUrl = "https://www.youtube.com/shorts",
        domains = listOf("youtube.com", "youtu.be", "ytimg.com", "googlevideo.com"),
        accentHex = 0xFFFF0033L,
    ),
    FACEBOOK(
        key = "facebook",
        label = "Facebook",
        homeUrl = "https://www.facebook.com/reel/",
        domains = listOf("facebook.com", "fb.watch", "fbcdn.net"),
        accentHex = 0xFF1877F2L,
    ),
    DOUYIN(
        key = "douyin",
        label = "Douyin",
        homeUrl = "https://www.douyin.com/",
        domains = listOf("douyin.com", "douyinvod.com", "byteimg.com"),
        accentHex = 0xFFFE2C55L,
    );

    companion object {
        fun fromKey(key: String?): Platform? = entries.firstOrNull { it.key == key }

        fun fromUrl(url: String): Platform? {
            val lower = url.lowercase()
            return entries.firstOrNull { platform ->
                platform.domains.any { domain -> lower.contains("://$domain") || lower.contains(".$domain") }
            }
        }
    }
}

data class Account(
    val id: String,
    val platform: Platform,
    val label: String,
    val handle: String,
    val createdAt: Long = System.currentTimeMillis(),
)

data class FeedItem(
    val id: String,
    val platform: Platform,
    val url: String,
    val title: String,
    val author: String = "",
    val thumbnailUrl: String? = null,
    val note: String = "",
    val saved: Boolean = false,
    val addedAt: Long = System.currentTimeMillis(),
)
