package com.tuler.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuler.app.data.model.Platform
import com.tuler.app.ui.components.BeeLogo
import com.tuler.app.ui.components.BeeMascot
import com.tuler.app.ui.components.HoneycombBackdrop
import com.tuler.app.ui.components.PlatformBadge
import com.tuler.app.ui.theme.HiveMuted
import com.tuler.app.ui.theme.HiveSurfaceAlt
import com.tuler.app.ui.theme.HoneyGold
import com.tuler.app.viewmodel.TulerViewModel

@Composable
fun AccountsScreen(
    viewModel: TulerViewModel,
    onOpenPlatform: (String, Platform?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accounts by viewModel.accounts.collectAsState()
    var showForm by remember { mutableStateOf(false) }
    var selectedPlatform by remember { mutableStateOf(Platform.INSTAGRAM) }
    var label by remember { mutableStateOf("") }
    var handle by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(HiveSurfaceAlt)
                    .padding(16.dp),
            ) {
                HoneycombBackdrop(alpha = 0.06f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BeeLogo(size = 46.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Your Hives", color = HoneyGold, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Manage accounts across all four platforms", color = HiveMuted, fontSize = 12.sp)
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = HoneyGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Private sign-ins", color = HoneyGold, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Sign in on each platform's own page inside Tuler. Your passwords and 2FA codes never touch this app — only the platform's own WebView session cookie is kept on your device.",
                        color = HiveMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { showForm = !showForm },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HoneyGold, contentColor = Color(0xFF2B2116)),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (showForm) "Cancel" else "Add account")
                    }

                    AnimatedVisibility(showForm) {
                        Column(Modifier.padding(top = 12.dp)) {
                            Text("Choose platform", color = HiveMuted, fontSize = 12.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Platform.entries.forEach { platform ->
                                    FilterChip(
                                        selected = selectedPlatform == platform,
                                        onClick = { selectedPlatform = platform },
                                        label = { Text(platform.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = HoneyGold,
                                            selectedLabelColor = Color(0xFF2B2116),
                                        ),
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = label,
                                onValueChange = { label = it },
                                label = { Text("Display name") },
                                placeholder = { Text("e.g. My main account") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = handle,
                                onValueChange = { handle = it },
                                label = { Text("Handle (optional)") },
                                placeholder = { Text("@yourhandle") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    val platform = selectedPlatform
                                    viewModel.addAccount(platform, label, handle) { _ ->
                                        label = ""
                                        handle = ""
                                        showForm = false
                                        onOpenPlatform(platform.homeUrl, platform)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = HoneyGold, contentColor = Color(0xFF2B2116)),
                            ) {
                                Text("Save & open sign-in")
                            }
                        }
                    }
                }
            }
        }

        if (accounts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        BeeMascot(size = 76.dp)
                        Spacer(Modifier.height(10.dp))
                        Text("No hives yet", color = HoneyGold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("Add an account above to jump right into its feed.", color = HiveMuted, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(accounts, key = { it.id }) { account ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = HiveSurfaceAlt),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(account.platform.accentHex).copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            BeeLogo(size = 34.dp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(account.label, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PlatformBadge(account.platform)
                                if (account.handle.isNotBlank()) {
                                    Spacer(Modifier.width(8.dp))
                                    Text(account.handle, color = HiveMuted, fontSize = 12.sp)
                                }
                            }
                        }
                        Button(
                            onClick = { onOpenPlatform(account.platform.homeUrl, account.platform) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HoneyGold, contentColor = Color(0xFF2B2116)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Open", fontSize = 12.sp)
                        }
                        IconButton(onClick = { viewModel.removeAccount(account.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove account", tint = HiveMuted)
                        }
                    }
                }
            }
        }
    }
}
