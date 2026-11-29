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

## Screens

| Screen | Contents |
|---|---|
| **Splash** | Black, wordmark scale-in, 1.1s, no spinner. |
| **Sign In** | "Let's Sign In", email + password fields, red CTA, register link. Local-only profile — no account server exists. |
| **Home & Hot** | Header with cast / search / avatar, `Films · Series · Categories` pills, portrait featured pager with peeking neighbours, Continue Watching, Trending, New in the archive. |
| **Series tab** | Real series (Green Acres, The Lone Ranger) with episode counts, `New Episode` badges and an "Episodes you missed" list. |
| **Categories** | Two-column tinted genre tiles, tap to filter into a list. |
| **News & Trends** | Chips (`📅 Coming Soon`, `🔥 Everyone's Watching`), poster + 4-line synopsis + red **Read More**. |
| **Fast Laughs** | Search field, chips (`🍿 Comedy`, `🔥 New Arrivals`, `📺 Web Series`), 3-column poster grid. Doubles as global search. |
| **Downloads** | Smart Downloads toggle, "Downloads for you" list of saved titles, per-device footnote. |
| **Detail** | 430dp backdrop, gold score badge, stars, expandable synopsis, red Play + My List + download, Cast, Episodes, "Plays from", Trending. |
| **Player** | Media3, full-bleed, left action rail (download / lock / speed / cast / mute), red scrubber, HD chip, auto-hiding controls, immersive. |
| **Edit Profile** | Cancel / Done header, avatar with red badge, settings rows, autoplay toggles, sign out. |

---

## Build

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug     # app/build/outputs/apk/debug/app-debug.apk
```

Prebuilt: **[Bunvision-1.0.0-debug.apk](https://github.com/Iotatg/bunvision/releases/download/v1.0.0/Bunvision-1.0.0-debug.apk)**
(25 MB, debug-signed, `minSdk 26`). Copy to a phone, allow install from unknown sources, open.

Requirements: JDK 17+, Android SDK Platform 37.1, Build-Tools 37.0.0.
AGP 9 compiles Kotlin itself — there is intentionally no `org.jetbrains.kotlin.android` plugin.

---

## Architecture

```
core/
  design/   BunTheme (palette, type, motion) · Atoms · Artwork · Featured · Rails · BottomBar · Wordmark
  model/    Title, Episode, Rail, HomeFeed, WatchProgress
  data/     Catalog (18 titles, 2 series) · BunRepository · SettingsStore
    source/ ContentSource ← CatalogSource · ArchiveOrgSource · JellyfinSource
feature/    splash · auth · home · news · laughs · downloads · detail · player · profile
nav/        BunApp — route stack + transitions, no navigation library
```

- **No Navigation-Compose.** A `SnapshotStateList<Route>` with `AnimatedContent` gives
  full control of the push transition and one less dependency.
- **One `ContentSource` interface.** The UI never knows where a film lives.
- **Fonts are instanced TTFs** generated from the variable Montserrat/Raleway files
  (weights 400–800 / 400–700) and shipped in `res/font`, so nothing is fetched at runtime.

---

## Content

| Source | What it is | Rights |
|---|---|---|
| `CatalogSource` | 18 bundled titles with copy written for this app; streams resolve to archive.org. | Public domain |
| `ArchiveOrgSource` | Live `advancedsearch.php` → `metadata/{id}` → smallest MP4 → `archive.org/download/...`. | Public domain |
| `JellyfinSource` | `AuthenticateByName` → `Users/{id}/Items` → `Videos/{id}/stream`. | Your library |

Bunvision links to the source. It never hosts, uploads, proxies or re-encodes video.
Full breakdown, including how MovieBox/NetMirror differ and how to add a licensed
source, is in `docs/CONTENT-SOURCES.md`.

### Series are real

`Green Acres` and `The Lone Ranger` are genuine multi-episode items on archive.org.
`Catalog` maps 8 episode files each (season, episode number, title, runtime) and the
player resolves the per-episode URL, so "series" is not a UI costume.

---

## Honest limits

- Not device-tested: the sandbox has no KVM, so the APK was compiled and packaged but
  not launched on an emulator. First run happens on your phone.
- Downloads tab lists saved titles; it does not write video files to storage yet.
- Posters are archive.org thumbnails (often 180px), so cards lean on gradient + scrim.
- Sign-in is a local profile, not authentication.

## Licence

Code MIT. Bundled copy original. Films: public domain, served by archive.org.
Design reference credited above; no assets from the shot are redistributed.
