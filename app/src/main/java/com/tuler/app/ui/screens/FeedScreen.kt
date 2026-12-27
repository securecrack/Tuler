package com.tuler.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuler.app.data.model.FeedItem
import com.tuler.app.data.model.Platform
import com.tuler.app.ui.components.BeeLoadingBadge
import com.tuler.app.ui.components.BeeMascot
import com.tuler.app.ui.components.HoneycombBackdrop
import com.tuler.app.ui.components.PlatformBadge
import com.tuler.app.ui.components.TulerBrandRow
import com.tuler.app.ui.theme.HiveMuted
import com.tuler.app.ui.theme.HiveSurfaceAlt
import com.tuler.app.ui.theme.HoneyGold
import com.tuler.app.viewmodel.TulerViewModel

@Composable
fun FeedScreen(
    viewModel: TulerViewModel,
    onOpenUrl: (String, Platform?) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val feed by viewModel.feed.collectAsState()
    val filter by viewModel.filter.collectAsState()
    val apiKey by viewModel.youtubeApiKey.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val searching by viewModel.searching.collectAsState()

    var linkInput by remember { mutableStateOf("") }
    var searchInput by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var quickAdd by remember { mutableStateOf(false) }
    var quickLink by remember { mutableStateOf("") }

    val visibleFeed = if (filter == null) feed else feed.filter { it.platform == filter }

    Box(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(HiveSurfaceAlt)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            HoneycombBackdrop(alpha = 0.07f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TulerBrandRow(subtitle = "ONE HIVE · EVERY FEED")
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = HoneyGold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = filter == null,
                        onClick = { viewModel.setFilter(null) },
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HoneyGold,
                            selectedLabelColor = Color(0xFF2B2116),
                        ),
                    )
                    Platform.entries.forEach { platform ->
                        FilterChip(
                            selected = filter == platform,
                            onClick = { viewModel.setFilter(platform) },
                            label = { Text(platform.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HoneyGold,
                                selectedLabelColor = Color(0xFF2B2116),
                            ),
                        )
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = HiveSurfaceAlt),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            text = "Drop a reel, short or video link into your hive",
                            style = MaterialTheme.typography.labelMedium,
                            color = HoneyGold,
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = linkInput,
                                onValueChange = { linkInput = it },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("https://instagram.com/reel/...", color = HiveMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (linkInput.isNotBlank()) {
                                        viewModel.addLink(linkInput)
                                        linkInput = ""
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = HoneyGold, contentColor = Color(0xFF2B2116)),
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Add")
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Instagram · YouTube · Facebook · Douyin",
                                color = HiveMuted,
                                fontSize = 11.sp,
                            )
                            TextButton(onClick = { showSearch = !showSearch }) {
                                Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (showSearch) "Hide search" else "YouTube search")
                            }
                        }
                        AnimatedVisibility(showSearch) {
                            Column {
                                if (apiKey.isBlank()) {
                                    Text(
                                        text = "Add your own YouTube Data API key in Settings to enable search.",
                                        color = HiveMuted,
                                        fontSize = 12.sp,
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = searchInput,
                                        onValueChange = { searchInput = it },
                                        modifier = Modifier.weight(1f),
                                        placeholder = { Text("Search YouTube videos", color = HiveMuted) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { viewModel.searchYouTube(searchInput) },
                                        enabled = apiKey.isNotBlank() && searchInput.isNotBlank() && !searching,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = HoneyGold, contentColor = Color(0xFF2B2116)),
                                    ) {
                                        if (searching) BeeLoadingBadge(size = 20.dp) else Text("Go")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (searchResults.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("YouTube results", color = HoneyGold, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { viewModel.clearSearch() }) { Text("Close") }
                    }
                }
                items(searchResults, key = { "search-${it.url}" }) { item ->
                    SearchResultCard(
                        item = item,
                        onAdd = { viewModel.addFromSearch(item) },
                        onWatch = { onOpenUrl(item.url, item.platform) },
                    )
                }
            }

            if (visibleFeed.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        HoneycombBackdrop(alpha = 0.06f)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            BeeMascot(size = 84.dp)
                            Spacer(Modifier.height(12.dp))
                            Text("Your hive is empty", color = HoneyGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Paste a link above to collect reels and shorts from all four platforms in one place.",
                                color = HiveMuted,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            } else {
                items(visibleFeed, key = { it.id }) { item ->
                    FeedCard(
                        item = item,
                        onWatch = { onOpenUrl(item.url, item.platform) },
                        onToggleSaved = { viewModel.toggleSaved(item.id) },
                        onDelete = { viewModel.removeFeedItem(item.id) },
                        onOpenExternal = {
                            runCatching {
                                context.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse(item.url),
                                    )
                                )
                            }
                        },
                    )
                }
            }
        }
    }

    FloatingActionButton(
        onClick = { quickAdd = true },
        modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        containerColor = HoneyGold,
        contentColor = Color(0xFF2B2116),
    ) {
        BeeMascot(size = 32.dp)
    }

    if (quickAdd) {
        AlertDialog(
            onDismissRequest = { quickAdd = false },
            title = { Text("Add a link to your hive", color = HoneyGold) },
            text = {
                OutlinedTextField(
                    value = quickLink,
                    onValueChange = { quickLink = it },
                    placeholder = { Text("https://...", color = HiveMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (quickLink.isNotBlank()) viewModel.addLink(quickLink)
                    quickLink = ""
                    quickAdd = false
                }) { Text("Add", color = HoneyGold) }
            },
            dismissButton = {
                TextButton(onClick = { quickAdd = false }) { Text("Cancel", color = HiveMuted) }
            },
            containerColor = HiveSurfaceAlt,
        )
    }
    }
}

@Composable
private fun FeedCard(
    item: FeedItem,
    onWatch: () -> Unit,
    onToggleSaved: () -> Unit,
    onDelete: () -> Unit,
    onOpenExternal: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = HiveSurfaceAlt),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlatformBadge(item.platform)
                Row {
                    IconButton(onClick = onToggleSaved) {
                        Icon(
                            imageVector = if (item.saved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save",
                            tint = if (item.saved) HoneyGold else HiveMuted,
                        )
                    }
                    IconButton(onClick = onOpenExternal) {
                        Icon(Icons.Outlined.OpenInNew, contentDescription = "Open in browser app", tint = HiveMuted)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove", tint = HiveMuted)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.title,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.author.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(text = item.author, color = HiveMuted, fontSize = 12.sp)
            }
            if (item.note.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(text = item.note, color = HiveMuted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onWatch,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HoneyGold, contentColor = Color(0xFF2B2116)),
            ) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Watch in Tuler")
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    item: FeedItem,
    onAdd: () -> Unit,
    onWatch: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = HiveSurfaceAlt),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.clickable(onClick = onWatch),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(item.title, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                if (item.author.isNotBlank()) {
                    Text(item.author, color = HiveMuted, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = onAdd) {
                Icon(Icons.Outlined.Add, contentDescription = "Add to Hive Feed", tint = HoneyGold)
            }
        }
    }
}
