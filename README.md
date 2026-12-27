<p align="center">
  <img src="assets/tuler-banner.svg" alt="Tuler — One hive, every feed" width="900"/>
</p>

<p align="center">
  <img src="assets/tuler-bee-logo.svg" alt="Tuler bee logo" width="96"/>
</p>

# Tuler 🐝

**One hive. Every feed.** A personal, open-source Android app for gathering and watching short-form video from **Instagram, YouTube, Facebook, and Douyin** in one place.

> **Personal-use prototype.** Tuler is an in-app browser + link hub + official YouTube search. It does **not** store your passwords, bypass login/2FA, evade bot detection, or scrape private feeds. You sign in directly with each platform inside your own WebView session. Respect each platform's Terms of Service and local laws.

## Features

- **Hive Feed** — paste a reel / short / video link from any of the four platforms and collect it in one vertical list with platform filters, bookmarks, and notes.
- **Private account hives** — add account labels per platform, then sign in on that platform's own page inside Tuler via a WebView. Sessions stay on your device; Tuler never sees your credentials.
- **Embedded viewing** — watch content inside the app using your existing signed-in session, with back/forward/reload, URL bar, and "save current link to Hive Feed".
- **Official YouTube search** *(optional)* — plug in your own YouTube Data API v3 key in Settings to search and add videos without copying links.
- **Deep-link support** — tap a shared Instagram / YouTube / Facebook / Douyin `https://` link and open it directly in Tuler.
- **Session controls** — sign out of one platform (domain-scoped cookie clearing) or wipe all local data.
- **Honey-bee branding throughout** — vector bee logo, adaptive launcher icon, honeycomb backdrop, bee empty states, and bee progress badges.

## Screens

| Hive Feed | Accounts | Browser |
| --- | --- | --- |
| Paste links, filter by platform, optional YouTube search | Add labeled accounts and open their sign-in pages | Embedded platform session with one-tap save to feed |

## Download

Grab the ready-to-install APK from the [latest release](https://github.com/securecrack/Tuler/releases/latest). Android 7.1+ (API 25), including Nox Player and other x86 emulators. Allow installation from unknown sources when prompted.

## Build

**Requirements:** Android Studio (JDK 17 or 21), Android SDK platform 35, Gradle 8.10.2 (wrapper included).

```bash
git clone https://github.com/securecrack/Tuler.git
cd Tuler
./gradlew assembleDebug      # macOS / Linux
gradlew.bat assembleDebug    # Windows
```

Install `app/build/outputs/apk/debug/app-debug.apk` on your phone, or open the folder in Android Studio and press **Run**.

> On Android Studio installations whose bundled JBR is newer than Gradle 8.10 supports (e.g. Java 25), select JDK 17/21 under **Settings → Build Tools → Gradle → Gradle JDK**.

## Project structure

```
app/src/main/java/com/tuler/app/
├── MainActivity.kt             # Navigation, deep links, snackbars
├── data/
│   ├── model/Models.kt         # Platform enum, Account, FeedItem
│   ├── local/TulerStore.kt     # DataStore + org.json local persistence
│   └── remote/YouTubeSearch.kt # Official YouTube Data API v3 search
├── ui/
│   ├── theme/Theme.kt          # Honey/gold dark theme
│   ├── components/BeeBranding.kt
│   └── screens/                # FeedScreen, AccountsScreen, BrowserScreen, SettingsScreen
├── util/WebViewHelper.kt       # WebView config & per-platform cookie clearing
└── viewmodel/TulerViewModel.kt
app/src/main/res/drawable/      # Vector honey-bee logos & adaptive icon
assets/                         # SVG logo + GitHub banner
```

## Disclaimer

Tuler is provided for private, educational, personal use only. Instagram, YouTube, Facebook, and Douyin are trademarks of their respective owners. Some platforms restrict embedding or automated access; availability of any given page inside the in-app browser depends on that platform. Do not use this project to collect credentials, bypass access controls, or redistribute content you don't have rights to.

## License

MIT — see [LICENSE](LICENSE).
