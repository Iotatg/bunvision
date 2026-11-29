# Content sources — how each kind of "movie app" actually gets films

Short version: **the repos you listed do not contain any movies.** They are clients. The films come from a server the user runs.

---

## 1. The four repos you mentioned

| Repo | Type | Where the films come from |
|---|---|---|
| `jellyfin/jellyfin-android` | Official Jellyfin client | Your Jellyfin server. The app stores a URL + token and calls `/Items`, `/Videos/{id}/stream`. |
| `raulshma/jellyplay` | Jellyfin client (Compose, ExoPlayer/mpv/VLC) | Same. Ships no media; it is a remote control for your library. |
| `MakD/AFinity` | Jellyfin/Emby-style client | Same. Login screen → server URL → library. |
| `damontecres/Wholphin` | Jellyfin client for Android TV | Same, with a Plex-flavoured TV layout. |

Every one of them is a **front end**. Install one on a phone with no server configured and you get an empty library and a login form. That is the whole answer to "ye movies kaise dete hai" — they don't; they read a library you already own.

Bunvision follows the same model, with one addition: a bundled public-domain catalogue so the app is not empty on first launch.

---

## 2. Four legitimate ways to fill that library

### A. Public domain and openly licensed (what Bunvision ships)

- Internet Archive `feature_films` collection — thousands of pre-1929 and un-renewed US films.
- Library of Congress, Prelinger Archives, NFB Canada, EUFILM, BFI free collections.
- Open licences: *Sita Sings the Blues* (CC BY-SA), *Big Buck Bunny*, Blender open movies.

Cost: zero. Catch: the catalogue skews old. Great for a curated "archive cinema" identity, which is exactly the angle Bunvision takes.

**API shape**

```
GET https://archive.org/advancedsearch.php?q=collection:feature_films&output=json
GET https://archive.org/metadata/{identifier}      -> file list
GET https://archive.org/download/{id}/{file}.mp4   -> playback
```

### B. Your own disc rips / purchases

Rip your Blu-rays, put them on Jellyfin, stream to your phone. Legal in most places for personal use; keep it private. This is what `JellyfinSource` is for.

### C. Licensed catalogue (the only way to get new releases)

You need a distribution agreement, or a B2B aggregator that already has one:

- **Filmon / Vuulr / Juice / Megogo B2B / Amagi** — content marketplaces, per-title or revenue share.
- **Studio/aggregator APIs** — return a signed HLS/DASH URL, usually Widevine or FairPlay protected.
- **AVOD partner programmes** — Tubi, Pluto TV, Plex Free, Samsung TV Plus.

Implementation is the same `ContentSource` interface: fetch catalogue → get signed URL → hand to ExoPlayer. DRM adds a `MediaDrm` + `DefaultDrmSessionManager` step in Media3.

### D. Your own origin (if you actually own the rights)

```
Camera/master → ffmpeg → HLS ladder (240p…1080p) → S3/R2 + CDN
                                      ↓
                          manifest signed per session (JWT, 5 min TTL)
```

Storage math: a 90-minute film at ~2.5 Mbps ≈ 1.7 GB; a 5-rung ladder ≈ 3× that. Add egress. This is why "just host it yourself" is a business, not a weekend.

---

## 3. What MovieBox / NetMirror actually do (and why Bunvision won't)

They scrape or call undocumented APIs of pirate embed hosts, get an HLS link for a film they have no rights to, and wrap it in a player. Symptoms you can observe in those apps:

- A "provider" list that changes every few weeks.
- Mirrors and throwaway domains.
- No catalogue API — search results are scraped HTML.
- Constant breakage, forced updates, sideload-only distribution.

That model is copyright infringement, it is why those apps get delisted and sued, and it is not something this project implements. There is no "provider endpoint" in this codebase to swap in, by design.

---

## 4. Adding a source to Bunvision

```kotlin
class MyLicensedSource(private val api: MyApi) : ContentSource {

    override val label = "My catalogue"

    override suspend fun home(): HomeFeed =
        HomeFeed(hero = api.featured(), rails = api.rails(), sourceLabel = label)

    override suspend fun search(query: String): List<Title> = api.search(query)

    override suspend fun detail(id: String): Title? = api.title(id)

    override suspend fun resolveStream(title: Title): String? = api.signedPlaybackUrl(title.id)
}
```

Register it in `BunRepository.source()` and it appears everywhere — hero, search, detail, player, resume — with no other change.

---

## 5. Series support

`Title.kind` is `MOVIE` or `SERIES`, and `Title.episodes` carries a list of `Episode` objects (number, title, runtime, stream URL). Jellyfin already returns series; map `Type == "Series"` and fetch `/Shows/{id}/Episodes` to fill it. The detail screen is ready for an episode list; the public-domain catalogue is films only, so nothing is faked.

---

## 6. `morluto/rea` — what it is, and where the line is

`rea` ("Reverse Engineer Anything") is **not a media app**. It is an agent/MCP toolkit for
reverse engineering: APK and binary inspection, decompilation, runtime instrumentation,
protocol tracing. Legitimate uses: security research, malware analysis, interoperability,
auditing your own app, learning how a client you own talks to a server you own.

It is **not** a content source, and using it to pull the private provider list, signing keys
or API endpoints out of MovieBox / NetMirror so a clone can call them is circumventing
technical protection measures to infringe copyright. I did not do that, and this repo has
no scraper or provider list to point at those services.

If you want to use `rea` productively on Bunvision itself, the honest targets are:

- trace exactly which requests `JellyfinSource` makes, and confirm nothing else leaves the device;
- inspect the archive.org redirect chain and confirm playback is a plain HTTPS link;
- check that the APK contains no third-party analytics SDK.

That is reverse engineering your own software — useful, legal, and it makes the app better.

---

## 7. Open-source OTT / media landscape

Grouped by **where the bytes come from**, which is the only distinction that matters legally.

| Project | Kind | Content origin |
|---|---|---|
| Jellyfin (+ clients: jellyfin-android, JellyPlay, AFinity, Wholphin, Findroid, Streamyfin) | Self-hosted media server + clients | Your own files |
| PeerTube | Federated video platform | Creators upload |
| Owncast | Self-hosted live streaming | You stream |
| MediaCMS | Self-hosted video portal | You upload |
| Ant Media Server (community) | OTT live/VOD engine | You ingest |
| Kodi | Media centre | Local files + addons (addon legality varies) |
| Stremio | Streaming shell | Addons (legality varies by addon) |
| Cloudstream / Aniyomi / Tachiyomi extensions | Android clients with scraper plugins | Scraped pirate sites — illegal in most jurisdictions |
| LibreTV / MoonTV-style aggregators | Web players | Scraped embed hosts — illegal |
| NewPipe | YouTube front end | YouTube (breaks YouTube ToS, not a licence you can build on) |

Pattern: every project that survives is either **self-hosted** (Jellyfin, PeerTube, Owncast,
MediaCMS) or **licensed** (partner APIs). Every project built on scrapers spends its life
rotating domains and providers. Bunvision is built on the first pattern.
