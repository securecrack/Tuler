package com.tuler.app.util

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import com.tuler.app.data.model.Platform

@SuppressLint("SetJavaScriptEnabled")
fun configureWebView(webView: WebView) {
    webView.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        javaScriptCanOpenWindowsAutomatically = false
        loadWithOverviewMode = true
        useWideViewPort = true
        mediaPlaybackRequiresUserGesture = false
        allowFileAccess = false
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        userAgentString = DEFAULT_MOBILE_UA
    }
    CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
}

/** Clear the saved WebView session cookies belonging to one platform's domains. */
fun clearCookiesForPlatform(platform: Platform) {
    val manager = CookieManager.getInstance()
    platform.domains.forEach { domain ->
        val hosts = listOf("https://$domain", "https://www.$domain", "https://m.$domain")
        hosts.forEach { host ->
            val cookies = manager.getCookie(host).orEmpty()
            if (cookies.isBlank()) return@forEach
            cookies.split(";").map { it.trim() }.filter { it.contains("=") }.forEach { entry ->
                val name = entry.substringBefore("=").trim()
                if (name.isBlank()) return@forEach
                manager.setCookie(host, "$name=; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Path=/; Domain=.$domain")
                manager.setCookie(host, "$name=; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Path=/")
            }
        }
    }
    manager.flush()
}

/** Clear all WebView cookies, local storage and caches used by Tuler. */
fun clearAllWebViewData(webView: WebView, onDone: () -> Unit = {}) {
    webView.clearCache(true)
    webView.clearHistory()
    webView.clearFormData()
    CookieManager.getInstance().removeAllCookies(null)
    CookieManager.getInstance().flush()
    onDone()
}

private const val DEFAULT_MOBILE_UA =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
