package com.tuler.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.tuler.app.data.model.Account
import com.tuler.app.data.model.Platform
import com.tuler.app.ui.components.BeeLogo
import com.tuler.app.ui.components.PlatformBadge
import com.tuler.app.ui.theme.HiveMuted
import com.tuler.app.ui.theme.HiveSurfaceAlt
import com.tuler.app.ui.theme.HoneyGold
import com.tuler.app.util.clearCookiesForPlatform
import com.tuler.app.util.configureWebView

@Composable
fun BrowserScreen(
    initialUrl: String,
    accounts: List<Account>,
    onBack: () -> Unit,
    onAddCurrentLink: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val platform = Platform.fromUrl(initialUrl)

    var address by remember(initialUrl) { mutableStateOf(initialUrl) }
    var pageTitle by remember(initialUrl) { mutableStateOf(platform?.label ?: "Tuler browser") }
    var progress by remember { mutableIntStateOf(0) }
    var historyBack by remember { mutableStateOf(false) }
    var historyForward by remember { mutableStateOf(false) }

    val webView = remember(context) {
        WebView(context).apply { configureWebView(this) }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    LaunchedEffect(webView, initialUrl) {
        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                url?.let { address = it }
                historyBack = view?.canGoBack() == true
                historyForward = view?.canGoForward() == true
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                url?.let { address = it }
                view?.title?.let { if (it.isNotBlank()) pageTitle = it }
                historyBack = view?.canGoBack() == true
                historyForward = view?.canGoForward() == true
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                val scheme = uri.scheme?.lowercase().orEmpty()
                if (scheme == "http" || scheme == "https") return false
                // Hand intent://, tel:,mailto: etc. to the OS instead of failing inside WebView.
                return runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    true
                }.getOrDefault(true)
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress = newProgress
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) pageTitle = title
            }
        }
        webView.loadUrl(initialUrl)
    }

    Column(modifier = modifier.fillMaxSize().background(HiveSurfaceAlt)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back to Hive Feed", tint = HoneyGold)
            }
            BeeLogo(size = 28.dp)
            Spacer(Modifier.width(6.dp))
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(
                    onGo = {
                        val target = address.trim()
                        if (target.startsWith("https://")) {
                            webView.loadUrl(target)
                        }
                    },
                ),
            )
            IconButton(onClick = { if (historyBack) webView.goBack() }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = if (historyBack) HoneyGold else HiveMuted)
            }
            IconButton(onClick = { if (historyForward) webView.goForward() }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = "Forward", tint = if (historyForward) HoneyGold else HiveMuted)
            }
            IconButton(onClick = { webView.reload() }) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Reload", tint = HoneyGold)
            }
        }

        if (progress in 1..99) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = HoneyGold,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (platform != null) PlatformBadge(platform)
            Spacer(Modifier.width(8.dp))
            Text(
                text = pageTitle,
                color = HiveMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = {
                    val url = webView.url ?: address
                    val title = webView.title ?: pageTitle
                    onAddCurrentLink(url, title)
                },
                modifier = Modifier.size(32.dp),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Save this link to Hive Feed", tint = HoneyGold)
            }
            IconButton(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webView.url ?: address)))
                    }
                },
                modifier = Modifier.size(32.dp),
            ) {
                Icon(Icons.Outlined.OpenInNew, contentDescription = "Open in external browser", tint = HiveMuted)
            }
        }

        if (accounts.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    accounts.take(4).forEach { account ->
                        FilterChip(
                            selected = false,
                            onClick = { webView.loadUrl(account.platform.homeUrl) },
                            label = { Text(account.label, maxLines = 1) },
                            modifier = Modifier.padding(end = 6.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(account.platform.accentHex).copy(alpha = 0.14f),
                                labelColor = Color(account.platform.accentHex),
                            ),
                        )
                    }
                }
                if (platform != null) {
                    TextButton(onClick = {
                        clearCookiesForPlatform(platform)
                        webView.loadUrl(platform.homeUrl)
                    }) {
                        Text("Sign out ${platform.label}", fontSize = 11.sp, color = HiveMuted)
                    }
                }
            }
        }

        AndroidView(
            factory = { webView },
            modifier = Modifier.fillMaxWidth().weight(1f),
        )

        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(horizontal = 12.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BeeLogo(size = 18.dp)
            Spacer(Modifier.width(6.dp))
            Text(
                "Tuler private session · you sign in directly with each platform",
                color = HiveMuted,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
