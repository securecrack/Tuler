package com.tuler.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tuler.app.data.model.Account
import com.tuler.app.data.model.FeedItem
import com.tuler.app.data.model.Platform
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.tulerDataStore: DataStore<Preferences> by preferencesDataStore(name = "tuler_prefs")

/**
 * Local-only persistence for Tuler. Uses Android Jetpack DataStore and org.json
 * so there are no network calls or third-party storage dependencies.
 */
class TulerStore(private val context: Context) {

    private object Keys {
        val ACCOUNTS = stringPreferencesKey("accounts_json")
        val FEED = stringPreferencesKey("feed_json")
        val YOUTUBE_KEY = stringPreferencesKey("youtube_api_key")
    }

    val accounts: Flow<List<Account>> = context.tulerDataStore.data.map { prefs ->
        parseAccounts(prefs[Keys.ACCOUNTS].orEmpty())
    }

    val feed: Flow<List<FeedItem>> = context.tulerDataStore.data.map { prefs ->
        parseFeed(prefs[Keys.FEED].orEmpty())
    }

    val youtubeApiKey: Flow<String> = context.tulerDataStore.data.map { prefs ->
        prefs[Keys.YOUTUBE_KEY].orEmpty()
    }

    suspend fun addAccount(platform: Platform, label: String, handle: String): Account {
        val account = Account(
            id = UUID.randomUUID().toString(),
            platform = platform,
            label = label.trim().ifBlank { platform.label },
            handle = handle.trim(),
        )
        context.tulerDataStore.edit { prefs ->
            val current = parseAccounts(prefs[Keys.ACCOUNTS].orEmpty()).toMutableList()
            current.add(account)
            prefs[Keys.ACCOUNTS] = encodeAccounts(current)
        }
        return account
    }

    suspend fun removeAccount(id: String) {
        context.tulerDataStore.edit { prefs ->
            val current = parseAccounts(prefs[Keys.ACCOUNTS].orEmpty()).filterNot { it.id == id }
            prefs[Keys.ACCOUNTS] = encodeAccounts(current)
        }
    }

    suspend fun addFeedItem(
        url: String,
        title: String,
        platform: Platform? = null,
        author: String = "",
        thumbnailUrl: String? = null,
        note: String = "",
    ): Result<FeedItem> {
        val detected = platform ?: Platform.fromUrl(url)
            ?: return Result.failure(IllegalArgumentException("Link is not from Instagram, YouTube, Facebook, or Douyin"))
        val cleanUrl = url.trim()
        if (!cleanUrl.startsWith("https://", ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("Only https:// links are supported"))
        }
        val existing = context.tulerDataStore.data.first()[Keys.FEED].orEmpty()
        val items = parseFeed(existing)
        if (items.any { it.url == cleanUrl }) {
            return Result.failure(IllegalArgumentException("This link is already in your Hive Feed"))
        }
        val item = FeedItem(
            id = UUID.randomUUID().toString(),
            platform = detected,
            url = cleanUrl,
            title = title.trim().ifBlank { "${detected.label} video" },
            author = author.trim(),
            thumbnailUrl = thumbnailUrl,
            note = note.trim(),
        )
        context.tulerDataStore.edit { prefs ->
            prefs[Keys.FEED] = encodeFeed(listOf(item) + parseFeed(prefs[Keys.FEED].orEmpty()))
        }
        return Result.success(item)
    }

    suspend fun toggleSaved(id: String) {
        context.tulerDataStore.edit { prefs ->
            val updated = parseFeed(prefs[Keys.FEED].orEmpty()).map {
                if (it.id == id) it.copy(saved = !it.saved) else it
            }
            prefs[Keys.FEED] = encodeFeed(updated)
        }
    }

    suspend fun removeFeedItem(id: String) {
        context.tulerDataStore.edit { prefs ->
            prefs[Keys.FEED] = encodeFeed(parseFeed(prefs[Keys.FEED].orEmpty()).filterNot { it.id == id })
        }
    }

    suspend fun setYoutubeApiKey(key: String) {
        context.tulerDataStore.edit { prefs ->
            prefs[Keys.YOUTUBE_KEY] = key.trim()
        }
    }

    suspend fun clearAll() {
        context.tulerDataStore.edit { prefs -> prefs.clear() }
    }

    private fun encodeAccounts(items: List<Account>): String {
        val array = JSONArray()
        items.forEach { a ->
            array.put(
                JSONObject()
                    .put("id", a.id)
                    .put("platform", a.platform.key)
                    .put("label", a.label)
                    .put("handle", a.handle)
                    .put("createdAt", a.createdAt)
            )
        }
        return array.toString()
    }

    private fun parseAccounts(raw: String): List<Account> = runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).mapNotNull { i ->
            val obj = array.getJSONObject(i)
            val platform = Platform.fromKey(obj.optString("platform")) ?: return@mapNotNull null
            Account(
                id = obj.optString("id", UUID.randomUUID().toString()),
                platform = platform,
                label = obj.optString("label", platform.label),
                handle = obj.optString("handle", ""),
                createdAt = obj.optLong("createdAt", 0L),
            )
        }
    }.getOrDefault(emptyList())

    private fun encodeFeed(items: List<FeedItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("platform", item.platform.key)
                    .put("url", item.url)
                    .put("title", item.title)
                    .put("author", item.author)
                    .put("thumbnailUrl", item.thumbnailUrl ?: JSONObject.NULL)
                    .put("note", item.note)
                    .put("saved", item.saved)
                    .put("addedAt", item.addedAt)
            )
        }
        return array.toString()
    }

    private fun parseFeed(raw: String): List<FeedItem> = runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).mapNotNull { i ->
            val obj = array.getJSONObject(i)
            val platform = Platform.fromKey(obj.optString("platform")) ?: return@mapNotNull null
            val thumb = obj.opt("thumbnailUrl")
            FeedItem(
                id = obj.optString("id", UUID.randomUUID().toString()),
                platform = platform,
                url = obj.optString("url"),
                title = obj.optString("title", "${platform.label} video"),
                author = obj.optString("author", ""),
                thumbnailUrl = if (thumb == null || thumb == JSONObject.NULL) null else thumb.toString(),
                note = obj.optString("note", ""),
                saved = obj.optBoolean("saved", false),
                addedAt = obj.optLong("addedAt", 0L),
            )
        }
    }.getOrDefault(emptyList())
}
