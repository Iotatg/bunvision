# Bunvision

[![build](https://github.com/Iotatg/bunvision/actions/workflows/build.yml/badge.svg)](https://github.com/Iotatg/bunvision/actions/workflows/build.yml)
[![release](https://img.shields.io/github/v/release/Iotatg/bunvision?label=apk)](https://github.com/Iotatg/bunvision/releases/latest)
[![license](https://img.shields.io/github/license/Iotatg/bunvision)](LICENSE)

An OTT-style movie and series app for Android, in **pure Kotlin + Jetpack Compose**.
The interface is a full implementation of the "OTT Platform" visual language —
black ground, one red accent, Montserrat + Raleway, pill tabs, flat four-item nav.

```
Kotlin 2.4.21 (AGP 9 built-in) · AGP 9.5.3 · Gradle 9.9.3 · Compose BOM 2026.11.01
Media3 1.11.1 · compileSdk 37.1 · targetSdk 37 · minSdk 26
```

**Design reference:** [OTT Platform by Hansraj Gurjar](https://dribbble.com/shots/26837553-OTT-Platform) (Dribbble).
Layout and component language follow the shot; all code, assets, font handling, copy and the
BUNVISION mark are original to this repo. See `docs/DESIGN-SYSTEM.md`.

---

## What the catalogue actually is

No bundled sample films, no public-domain filler. The shelves are built live from
**today's Apple storefront charts** — ~350 unique films across five countries and twelve
genres, plus the TV season charts — and every title carries its real poster, synopsis,
runtime and an **official trailer that plays in-app**.

| Layer | Endpoint | What you get | Rights |
|---|---|---|---|
| `AppleSource` | `itunes.apple.com/{cc}/rss/topmovies` + `genre={id}` | Real films, real artwork, real charts | Public storefront feed |
| `AppleSource.detail` | `itunes.apple.com/lookup?id=` | Long synopsis, runtime, **trailer MP4** | Official preview asset |
| `TvMazeSource` | `api.tvmaze.com/search/shows`, `/shows/{id}?embed[]=episodes` | Real series search, real episode lists, cast | Free public API |
| `JellyfinSource` | `/Users/AuthenticateByName` → `/Items` → `/Videos/{id}/stream` | Full-length playback from **your** library | Your own media |

Playback resolves in order of entitlement: **owned copy → official trailer → nothing**.
If neither exists the detail screen says so instead of pretending.

> Bunvision does not scrape streaming sites, does not ship a provider list, and does not
> host, proxy or re-encode video. Full-length films and episodes come from a server you
> run and are licensed to use. `docs/CONTENT-SOURCES.md` explains why that is the only
> architecture that survives.

---

## Screens

| Screen | Contents |
|---|---|
| **Splash** | Black, wordmark scale-in, 1.1s, no spinner. |
| **Sign In** | "Let's Sign In", email + password fields, red CTA, register link. Local-only profile — no account server exists. |
| **Home & Hot** | Header with cast / search / avatar, `Series · Films · Categories` pills, portrait featured pager with peeking neighbours, Continue Watching, Trending Now, Top 10 Today, New Releases, genre shelves. |
| **Series tab** | Live TV charts with episode counts, `New Episode` badges, episode lists pulled from TVmaze. |
| **Categories** | Two-column tinted genre tiles, tap to filter into a list. |
| **News & Trends** | Chips, poster + 4-line synopsis + red **Read More**. |
| **Fast Laughs** | Search field, chips, 3-column poster grid. Doubles as global search (TVmaze for series, chart pool for films). |
| **Downloads** | Smart Downloads toggle, saved titles, per-device footnote. |
| **Detail** | 430dp backdrop, score badge, stars, expandable synopsis, red Play / **Play Trailer**, My List, Cast, Episodes, "Plays from", Trending. |
| **Player** | Media3, full-bleed, left action rail, red scrubber, HD chip, auto-hiding controls, immersive. |
| **Edit Profile** | Cancel / Done header, avatar, settings rows, **Content source** panel (connect or disconnect Jellyfin), autoplay toggles. |

---

## Build

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug     # app/build/outputs/apk/debug/app-debug.apk
```

Prebuilt: **[Bunvision-1.1.0-debug.apk](https://github.com/Iotatg/bunvision/releases/latest)**
(debug-signed, `minSdk 26`). Copy to a phone, allow install from unknown sources, open.

Requirements: JDK 17+, Android SDK Platform 37.1, Build-Tools 37.0.0.
AGP 9 compiles Kotlin itself — there is intentionally no `org.jetbrains.kotlin.android` plugin.

---

## Architecture

```
core/
  design/   BunTheme (palette, type, motion) · Atoms · Artwork · Featured · Rails · BottomBar · Wordmark
  model/    Title, Episode, Rail, HomeFeed, WatchProgress
  data/     BunRepository · SettingsStore
    source/ AppleSource · TvMazeSource · JellyfinSource · ContentSource · Http
feature/    splash · auth · home · news · laughs · downloads · detail · player · profile
nav/        BunApp — route stack + transitions, no navigation library
```

- **No Navigation-Compose.** A `SnapshotStateList<Route>` with `AnimatedContent` gives
  full control of the push transition and one less dependency.
- **One repository, three sources.** The UI asks for a `Title`; it never knows which
  endpoint answered. Playback asks for a URL and handles `null`.
- **No HTTP library.** Four public JSON endpoints and one user server, all plain
  `HttpURLConnection` with gzip handling.
- **Fonts are instanced TTFs** generated from the variable Montserrat/Raleway files
  (weights 400–800 / 400–700) and shipped in `res/font`, so nothing is fetched at runtime.

---

## Honest limits

- Not device-tested: the sandbox has no KVM, so the APK is compiled and packaged but has
  not been launched on an emulator. First run happens on your phone.
- Films are browse + trailer until you connect a library. That is a rights boundary, not
  a missing feature.
- Movie search covers the live chart pool (~350 titles), not every film ever made.
  Series search through TVmaze is effectively complete.
- Apple exposes no rating for most titles, so the score badge is hidden when absent
  rather than invented.
- Downloads tab lists saved titles; it does not write video files to storage yet.
- Sign-in is a local profile, not authentication.

## Licence

Code MIT. Catalogue metadata belongs to Apple and TVmaze and is used through their public
endpoints. Design reference credited above; no assets from the shot are redistributed.
