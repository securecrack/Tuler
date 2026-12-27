package com.tuler.app

import android.content.Intent
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebStorage
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tuler.app.data.model.Platform
import com.tuler.app.ui.screens.AccountsScreen
import com.tuler.app.ui.screens.BrowserScreen
import com.tuler.app.ui.screens.FeedScreen
import com.tuler.app.ui.screens.SettingsScreen
import com.tuler.app.ui.theme.HiveSurface
import com.tuler.app.ui.theme.HiveSurfaceAlt
import com.tuler.app.ui.theme.HoneyGold
import com.tuler.app.ui.theme.TulerTheme
import com.tuler.app.util.clearCookiesForPlatform
import com.tuler.app.viewmodel.TulerViewModel

class MainActivity : ComponentActivity() {

    private val incomingLink = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        incomingLink.value = intent?.data?.toString()
        setContent {
            TulerTheme {
                val viewModel: TulerViewModel = viewModel()
                TulerApp(viewModel = viewModel, incomingLink = incomingLink.value)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        incomingLink.value = intent.data?.toString()
    }
}

@Composable
private fun TulerApp(viewModel: TulerViewModel, incomingLink: String?) {
    val navController = rememberNavController()
    val accounts by viewModel.accounts.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.message.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun openUrl(url: String) {
        navController.currentBackStackEntry?.savedStateHandle?.set("url", url)
        navController.navigate("browser")
    }

    LaunchedEffect(incomingLink) {
        if (incomingLink != null && incomingLink.startsWith("https://")) {
            openUrl(incomingLink)
        }
    }

    fun clearPlatformCookies(platform: Platform) {
        clearCookiesForPlatform(platform)
        viewModel.notify("Signed out of ${platform.label} on this device")
    }

    fun clearAllData() {
        viewModel.clearLocalData()
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        WebStorage.getInstance().deleteAllData()
        viewModel.notify("All local Tuler data and sessions cleared")
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val isBrowser = backStackEntry?.destination?.route == "browser"

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = HiveSurface,
        bottomBar = {
            if (!isBrowser) {
                NavigationBar(containerColor = HiveSurfaceAlt) {
                    NavigationBarItem(
                        selected = backStackEntry?.destination?.route == "feed",
                        onClick = { navController.navigate("feed") { launchSingleTop = true; popUpTo("feed") } },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_bee),
                                contentDescription = null,
                                modifier = Modifier,
                            )
                        },
                        label = { Text("Hive") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = HoneyGold,
                            selectedTextColor = HoneyGold,
                            indicatorColor = HoneyGold.copy(alpha = 0.14f),
                            unselectedIconColor = Color(0xFFB8A57A),
                            unselectedTextColor = Color(0xFFB8A57A),
                        ),
                    )
                    NavigationBarItem(
                        selected = backStackEntry?.destination?.route == "accounts",
                        onClick = { navController.navigate("accounts") { launchSingleTop = true } },
                        icon = { Icon(Icons.Outlined.AccountCircle, contentDescription = null) },
                        label = { Text("Hives") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = HoneyGold,
                            selectedTextColor = HoneyGold,
                            indicatorColor = HoneyGold.copy(alpha = 0.14f),
                            unselectedIconColor = Color(0xFFB8A57A),
                            unselectedTextColor = Color(0xFFB8A57A),
                        ),
                    )
                    NavigationBarItem(
                        selected = backStackEntry?.destination?.route == "settings",
                        onClick = { navController.navigate("settings") { launchSingleTop = true } },
                        icon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                        label = { Text("Settings") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = HoneyGold,
                            selectedTextColor = HoneyGold,
                            indicatorColor = HoneyGold.copy(alpha = 0.14f),
                            unselectedIconColor = Color(0xFFB8A57A),
                            unselectedTextColor = Color(0xFFB8A57A),
                        ),
                    )
                }
            }
        },
    ) { padding ->
        TulerNavHost(
            navController = navController,
            modifier = Modifier.padding(padding),
            viewModel = viewModel,
            accounts = accounts,
            onOpenUrl = { url, _ -> openUrl(url) },
            onClearPlatformCookies = { platform -> clearPlatformCookies(platform) },
            onClearAllData = { clearAllData() },
        )
    }
}

@Composable
private fun TulerNavHost(
    navController: NavHostController,
    modifier: Modifier,
    viewModel: TulerViewModel,
    accounts: List<com.tuler.app.data.model.Account>,
    onOpenUrl: (String, Platform?) -> Unit,
    onClearPlatformCookies: (Platform) -> Unit,
    onClearAllData: () -> Unit,
) {
    NavHost(navController = navController, startDestination = "feed", modifier = modifier) {
        composable("feed") {
            FeedScreen(
                viewModel = viewModel,
                onOpenUrl = onOpenUrl,
                onOpenSettings = { navController.navigate("settings") { launchSingleTop = true } },
            )
        }
        composable("accounts") {
            AccountsScreen(
                viewModel = viewModel,
                onOpenPlatform = { url, platform -> onOpenUrl(url, platform) },
            )
        }
        composable("settings") {
            SettingsScreen(
                viewModel = viewModel,
                onClearPlatformCookies = onClearPlatformCookies,
                onClearAllData = onClearAllData,
            )
        }
        composable("browser") {
            val initialUrl = it.savedStateHandle.get<String>("url").orEmpty()
                .ifBlank { Platform.INSTAGRAM.homeUrl }
            BrowserScreen(
                initialUrl = initialUrl,
                accounts = accounts,
                onBack = { navController.popBackStack() },
                onAddCurrentLink = { url, title -> viewModel.addLink(url, title) },
            )
        }
    }
}
