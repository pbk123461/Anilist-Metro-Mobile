# AniList Metro

A native Android anime and manga tracker inspired by **Windows Phone** and **Metro UI v4**, built with **Kotlin**, **Jetpack Compose**, and **Material 3**, powered by the [AniList GraphQL API](https://anilist.gitbook.io/anilist-apiv2-docs/).

## Features

- **Customizable Start Screen & Live Tiles**
  - Flat 4-column Metro tile grid with live airing countdowns, progress trackers, mosaics, and pivot hubs (`start`, `continue`, `trending`, `season`, `top`, `manga`).
  - Smooth edit mode: swipe normally to scroll, **hold a tile or grab the corner handle** to reorder, resize (`small`, `medium`, `wide`, `large`), hide/pin tiles, **reset**, or **cancel** to discard unsaved layout edits.
- **Offline Lists & Follow Feeds (No Account Required)**
  - Track anime and manga locally, create/manage custom offline lists, and assign titles directly from your library or detail screen.
  - Follow AniList users locally to build a live public activity feed under **Community → friends**.
  - Prominent warning banners remind you when data is stored locally on-device and not backed up to the cloud.
- **Multi-Account Support & Auto-Merge**
  - Save and switch between multiple AniList accounts (plus Guest Mode) from **Settings → account**.
  - Logging in or syncing automatically merges your offline entries, higher progress, scores, statuses, and custom lists into your account (and pushes offline-only entries when authenticated via OAuth/Bearer token).
  - Displays your real AniList avatar right in the bottom navigation bar and navigation rail when signed in.
- **Dedicated AniList Settings Tab**
  - Edit your synced AniList preferences under **Settings → anilist**, including title & staff name languages, scoring system, default list order, activity merge time, profile color, airing notifications, message restrictions, timezone, and profile bio.
- **Discovery, Search, Schedule & Streaming Services**
  - Fast search with genre, tag, media type, and sort filters, plus a daily airing schedule.
  - Highlight your preferred streaming services (free services enabled by default) in **Where to Watch** on detail pages.
- **Themes, Motion & Accessibility**
  - Dark/light modes, classic Metro accents, dynamic Monet theming, optional wallpaper parallax, configurable haptics, and sound effects.
  - Safe browsing filters out 18+ (`isAdult`) and Hentai titles while stripping explicit metadata tags without blocking mainstream series like *Neon Genesis Evangelion*.
- **Full Back Navigation**
  - Pressing Back cleanly closes expanded app bar drawers (`more`), dialogs, edit mode, and returns secondary pivots to the primary view before exiting.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3, Navigation Compose
- **Architecture:** MVVM with `ViewModel`, `StateFlow`, Coroutines, and Repository pattern
- **Networking & Data:** Retrofit / GraphQL, Room, DataStore Preferences, Coil
- **API:** AniList GraphQL API v2

## Getting Started

1. Clone or sync this repository in **Android Studio**.
2. Open the project and let Gradle sync dependencies.
3. Build and run on an Android device or emulator (API 24+).
4. *(Optional)* To enable full AniList account sync and writes:
   - Create an API client at [AniList Developer Settings](https://anilist.co/settings/developer) with redirect URL `anilistmetro://oauth/callback`.
   - Enter your Client ID in **Settings → account** or sign in by username / OAuth.

## Safety & Privacy

- Offline lists and offline follows are stored locally on your device using Room and DataStore and are not backed up automatically.
- No adult (`18+`) or Hentai content is shown; mainstream non-adult series are preserved even when individual AniList tags carry adult metadata (those tags are hidden from display).

## License

Built as an unofficial open client powered by the AniList GraphQL API. AniList is not affiliated with this project.
