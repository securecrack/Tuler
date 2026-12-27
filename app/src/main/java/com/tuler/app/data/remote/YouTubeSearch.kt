package com.tuler.app.data.remote

import com.tuler.app.data.model.FeedItem
import com.tuler.app.data.model.Platform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID

/**
 * Optional official YouTube Data API v3 search.
 * Add your own API key in Tuler Settings to enable; without a key the rest of
 * the app still works with pasted links and embedded sessions.
 */
object YouTubeSearch {

    private const val ENDPOINT =
        "https://www.googleapis.com/youtube/v3/search?part=snippet&type=video&maxResults=12"

    suspend fun search(apiKey: String, query: String): Result<List<FeedItem>> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext Result.failure(IllegalStateException("Add a YouTube API key in Settings first"))
        if (query.isBlank()) return@withContext Result.success(emptyList())

        var connection: HttpURLConnection? = null
        try {
            val encodedQuery = URLEncoder.encode(query.trim(), "UTF-8")
            val encodedKey = URLEncoder.encode(apiKey.trim(), "UTF-8")
            val url = URL("$ENDPOINT&q=$encodedQuery&key=$encodedKey")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 15_000
            }
            val code = connection.responseCode
            val body = (if (code in 200..299) connection.inputStream else connection.errorStream)
                .bufferedReader().use { it.readText() }
            if (code !in 200..299) {
                val message = runCatching {
                    JSONObject(body).optJSONObject("error")?.optString("message")
                }.getOrNull() ?: "YouTube API error ($code)"
                return@withContext Result.failure(IllegalStateException(message))
            }

            val items = JSONObject(body).optJSONArray("items") ?: return@withContext Result.success(emptyList())
            val results = (0 until items.length()).mapNotNull { i ->
                val obj = items.getJSONObject(i)
                val videoId = obj.optJSONObject("id")?.optString("videoId").orEmpty()
                if (videoId.isBlank()) return@mapNotNull null
                val snippet = obj.optJSONObject("snippet") ?: return@mapNotNull null
                val thumb = snippet.optJSONObject("thumbnails")
                    ?.optJSONObject("medium")?.optString("url")
                    ?: snippet.optJSONObject("thumbnails")?.optJSONObject("default")?.optString("url")
                FeedItem(
                    id = UUID.randomUUID().toString(),
                    platform = Platform.YOUTUBE,
                    url = "https://www.youtube.com/watch?v=$videoId",
                    title = snippet.optString("title", "YouTube video"),
                    author = snippet.optString("channelTitle", ""),
                    thumbnailUrl = thumb,
                )
            }
            Result.success(results)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }
}
