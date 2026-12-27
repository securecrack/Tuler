package com.tuler.app.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuler.app.data.model.Platform
import com.tuler.app.ui.components.BeeLogo
import com.tuler.app.ui.components.HoneycombBackdrop
import com.tuler.app.ui.theme.HiveMuted
import com.tuler.app.ui.theme.HiveSurfaceAlt
import com.tuler.app.ui.theme.HoneyGold
import com.tuler.app.viewmodel.TulerViewModel

@Composable
fun SettingsScreen(
    viewModel: TulerViewModel,
    onClearPlatformCookies: (Platform) -> Unit,
    onClearAllData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val savedKey by viewModel.youtubeApiKey.collectAsState()
    var keyInput by remember(savedKey) { mutableStateOf(savedKey) }
    var confirmClear by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = HiveSurfaceAlt),
                shape = RoundedCornerShape(18.dp),
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    BeeLogo(size = 52.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("TULER", color = HoneyGold, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                        Text("All-in-one video hive · v1.0.0", color = HiveMuted, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = HiveSurfaceAlt),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("YouTube Data API key (optional)", color = HoneyGold, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Enables official YouTube video search in your Hive Feed. Get a free key from Google Cloud Console → Enable YouTube Data API v3 → Create API key.",
                        color = HiveMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = { keyInput = it },
                        placeholder = { Text("AIza...", color = HiveMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row {
                        Button(
                            onClick = { viewModel.saveApiKey(keyInput) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HoneyGold, contentColor = Color(0xFF2B2116)),
                        ) {
                            Text("Save key")
                        }
                        Spacer(Modifier.width(8.dp))
                        TextButton(onClick = {
                            keyInput = ""
                            viewModel.saveApiKey("")
                        }) {
                            Text("Clear", color = HiveMuted)
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = HiveSurfaceAlt),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("Sign out of a platform", color = HoneyGold, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Clears the WebView session cookies for that platform's domains on this device.",
                        color = HiveMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Platform.entries.forEach { platform ->
                        TextButton(
                            onClick = { onClearPlatformCookies(platform) },
                            contentPadding = PaddingValues(vertical = 4.dp),
                        ) {
                            Text("Sign out of ${platform.label}", color = Color(platform.accentHex), fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = HiveSurfaceAlt),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("Privacy & scope", color = HoneyGold, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Everything Tuler stores (accounts, feed links, optional API key) stays on your device. Tuler has no backend and does not collect passwords. Content is shown inside each platform's own web session; respect each service's Terms of Service and use this app for private, personal access only.",
                        color = HiveMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { confirmClear = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7A2E2E), contentColor = Color.White),
                    ) {
                        Text("Clear all local Tuler data")
                    }
                }
            }
        }

        item {
            Box(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                HoneycombBackdrop(alpha = 0.05f)
                Text(
                    "Made with honey & bees 🐝",
                    color = HiveMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear all local data?", color = HoneyGold) },
            text = { Text("This removes all accounts, saved feed links, your YouTube API key, and WebView cookies from this device.", color = HiveMuted) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    onClearAllData()
                }) { Text("Clear everything", color = Color(0xFFFF6B6B)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel", color = HiveMuted) }
            },
            containerColor = HiveSurfaceAlt,
        )
    }
}
