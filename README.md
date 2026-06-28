# Sonarrdoid

A native Android TV client for [Sonarr](https://sonarr.tv/) — manage your TV series library from your couch.

![Android TV](https://img.shields.io/badge/Platform-Android%20TV-brightgreen?logo=android)
![API](https://img.shields.io/badge/Sonarr-v3%20API-teal)
![Min SDK](https://img.shields.io/badge/Min%20SDK-API%2021-orange)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

---

## Screenshots

> Browse your series, track episodes, monitor downloads, and manage your Sonarr instance — all with D-pad navigation designed for the big screen.

---

## Features

### Library Management
- **Series** — Browse your full library with poster art, network badges, and monitored status at a glance. Filter and sort your collection.
- **Series Detail** — Season/episode breakdown, file details, download queue progress, history, and interactive release search with one-click grab
- **Calendar** — See upcoming and recently aired episodes in a date-based view
- **Activity** — Live download queue with progress bars and full history log
- **Wanted** — Missing and cut-off unmet episodes in one place
- **Settings** — Quality profiles, indexers, download clients, root folders, media management, naming, tags, release profiles, import lists, notifications, and host config
- **System** — Sonarr status, logs, scheduled tasks, and update management

### Show Finder (TVDB-Powered Discovery)
A fully-featured TV show discovery hub powered by The TV Database (TVDB) API, with 9 browsing modes:

| Mode | Description |
|---|---|
| **Search** | Debounced title search across all TVDB series |
| **Popular** | Top-rated shows by TVDB score, paged |
| **Airing Now** | Currently airing (Continuing status) shows |
| **New Shows** | Recently premiered shows, newest first |
| **Ending** | Shows that have ended, sorted by last air date |
| **Discover** | Filter by status (Any / Continuing / Ended) and sort order (Score / First Aired / Last Aired) then search |
| **By Genre** | Pick a genre and browse all matching titles |
| **By Network** | Browse English-speaking networks (US, UK, AU, CA) and explore their catalogues |
| **Show Night** | Random show picker — pick a genre, spin for a suggestion, then add it straight to Sonarr |

Each result card shows the TVDB poster, year, and a library badge if already in Sonarr. Tapping any show opens a full detail overlay with network, status, season/episode count, runtime, rating, genres, and direct **Add to Sonarr** or **View in Library** actions. Adding a show lets you choose quality profile, root folder, monitor mode, season folders, and search-on-add.

---

## Requirements

| Requirement | Detail |
|---|---|
| Android TV | API 21+ (Android 5.0 Lollipop) |
| Sonarr | v3 or later (self-hosted) |
| Network | Same LAN or VPN access to your Sonarr instance |

---

## Setup

1. Install the APK on your Android TV device (sideload via ADB or file manager)
2. Open **Sonarrdoid** — you'll be greeted by the setup screen
3. Enter your Sonarr server URL, e.g. `http://192.168.1.100:8989`
4. **Authentication:**
   - If Sonarr has no authentication: leave username and password blank
   - If `Authentication Required` is set to `Disabled For Local Addresses`: leave blank (works automatically on your LAN)
   - If using Forms authentication: enter your Sonarr username and password
5. Tap **Connect** — the app fetches your API key automatically and you're in

> No manual API key entry needed. The app handles authentication and key retrieval for you.

---

## Authentication

Sonarrdoid supports all Sonarr authentication modes:

| Sonarr Mode | How to connect |
|---|---|
| None | Leave username and password blank |
| Disabled For Local Addresses | Leave username and password blank (works from LAN) |
| Forms | Enter your Sonarr username and password |

> **Note:** If your Sonarr instance has Forms authentication enabled and the login produces a server error, check that the ASP.NET Data Protection key files in your Sonarr data directory (`/config/asp/key-*.xml`) are readable by the Sonarr process (`chmod 644`).

---

## Building from Source

```bash
# Clone the repo
git clone https://github.com/WB2024/Sonarrdoid.git
cd Sonarrdoid

# Build a debug APK
./gradlew assembleDebug

# The APK will be at:
# app/build/outputs/apk/debug/app-debug.apk
```

**Requirements:** Android Studio Hedgehog or later, JDK 17+, Android SDK with API 36.

To install directly to a connected device or emulator:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose with Material3
- **Navigation:** Jetpack Navigation Compose
- **Networking:** OkHttp
- **JSON:** Gson + org.json
- **Image loading:** Coil
- **Min SDK:** API 21 | **Target SDK:** API 36
- **Build:** AGP 8.x, Kotlin 2.0

---

## Project Structure

```
app/src/main/java/com/sonarrtv/androidtv/
├── data/
│   ├── api/model/        # Sonarr API data models
│   ├── auth/             # Authentication (session + API key extraction)
│   ├── preferences/      # Persistent server config
│   └── repository/       # All Sonarr API calls
├── ui/
│   ├── components/       # Reusable TV-focused Compose components
│   ├── navigation/       # NavHost and route definitions
│   ├── screens/          # One file per screen
│   └── theme/            # Colours, typography, shapes
└── MainActivity.kt
```

---

## Related

- [Radarroid](https://github.com/WB2024/Radarroid) — the companion app for Radarr (movies)
- [Sonarr](https://sonarr.tv/) — the TV series collection manager this app connects to

---

## Disclaimer

This is an unofficial third-party client. It is not affiliated with or endorsed by the Sonarr project.
