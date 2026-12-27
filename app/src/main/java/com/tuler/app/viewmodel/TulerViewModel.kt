package com.tuler.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tuler.app.data.local.TulerStore
import com.tuler.app.data.model.Account
import com.tuler.app.data.model.FeedItem
import com.tuler.app.data.model.Platform
import com.tuler.app.data.remote.YouTubeSearch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TulerViewModel(application: Application) : AndroidViewModel(application) {

    private val store = TulerStore(application)

    val accounts: StateFlow<List<Account>> = store.accounts.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val feed: StateFlow<List<FeedItem>> = store.feed.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val youtubeApiKey: StateFlow<String> = store.youtubeApiKey.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), ""
    )

    private val _filter = MutableStateFlow<Platform?>(null)
    val filter: StateFlow<Platform?> = _filter.asStateFlow()

    private val _searchResults = MutableStateFlow<List<FeedItem>>(emptyList())
    val searchResults: StateFlow<List<FeedItem>> = _searchResults.asStateFlow()

    private val _searching = MutableStateFlow(false)
    val searching: StateFlow<Boolean> = _searching.asStateFlow()

    private val _message = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val message = _message.asSharedFlow()

    fun notify(text: String) {
        viewModelScope.launch { _message.emit(text) }
    }

    fun setFilter(platform: Platform?) {
        _filter.value = platform
    }

    fun addAccount(platform: Platform, label: String, handle: String, onAdded: (Account) -> Unit) {
        viewModelScope.launch {
            val account = store.addAccount(platform, label, handle)
            _message.emit("${account.label} hive added — sign in on the next screen")
            onAdded(account)
        }
    }

    fun removeAccount(id: String) {
        viewModelScope.launch {
            store.removeAccount(id)
            _message.emit("Account removed (clear that platform's cookies in Settings to fully sign out)")
        }
    }

    fun addLink(url: String, title: String = "") {
        viewModelScope.launch {
            store.addFeedItem(url = url, title = title)
                .onSuccess { _message.emit("Added to your Hive Feed") }
                .onFailure { _message.emit(it.message ?: "Could not add link") }
        }
    }

    fun addFromSearch(item: FeedItem) {
        viewModelScope.launch {
            store.addFeedItem(
                url = item.url,
                title = item.title,
                platform = item.platform,
                author = item.author,
                thumbnailUrl = item.thumbnailUrl,
            ).onSuccess { _message.emit("Added video to your Hive Feed") }
                .onFailure { _message.emit(it.message ?: "Could not add video") }
        }
    }

    fun toggleSaved(id: String) {
        viewModelScope.launch { store.toggleSaved(id) }
    }

    fun removeFeedItem(id: String) {
        viewModelScope.launch {
            store.removeFeedItem(id)
            _message.emit("Removed from Hive Feed")
        }
    }

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            store.setYoutubeApiKey(key)
            _message.emit(if (key.isBlank()) "YouTube API key cleared" else "YouTube API key saved on this device")
        }
    }

    fun searchYouTube(query: String) {
        viewModelScope.launch {
            _searching.value = true
            YouTubeSearch.search(youtubeApiKey.value, query)
                .onSuccess { results ->
                    _searchResults.value = results
                    if (results.isEmpty() && query.isNotBlank()) _message.emit("No videos found")
                }
                .onFailure { _message.emit(it.message ?: "Search failed") }
            _searching.value = false
        }
    }

    fun clearSearch() {
        _searchResults.value = emptyList()
    }

    fun clearLocalData() {
        viewModelScope.launch {
            store.clearAll()
            _searchResults.value = emptyList()
            _filter.value = null
            _message.emit("Local Tuler data cleared")
        }
    }
}
