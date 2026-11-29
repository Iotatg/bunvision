# Content sources — how each kind of "movie app" actually gets films

Short version: **the repos you listed do not contain any movies.** They are clients. The
films come from a server the user runs. Bunvision therefore ships a *real catalogue* and a
*real player*, and keeps the two apart.

---

## 1. The four repos you mentioned

| Repo | Type | Where the films come from |
|---|---|---|
| `jellyfin/jellyfin-android` | Official Jellyfin client | Your Jellyfin server. Stores a URL + token, calls `/Items`, `/Videos/{id}/stream`. |
| `raulshma/jellyplay` | Jellyfin client (Compose, ExoPlayer/mpv/VLC) | Same. Ships no media; it is a remote control for your library. |
| `MakD/AFinity` | Jellyfin/Emby-style client | Same. Login screen → server URL → library. |
| `damontecres/Wholphin` | Jellyfin client for Android TV | Same, with a Plex-flavoured TV layout. |

Every one of them is a **front end**. Install one on a phone with no server configured and
you get an empty library and a login form. That is the whole answer to "ye movies kaise dete
hai" — they don't; they read a library you already own.

---

## 2. What Bunvision 1.1 actually does

Three layers, each doing one job.

### A. Catalogue — Apple storefront charts (real films, real artwork)

```
GET https://itunes.apple.com/{cc}/rss/topmovies/limit=25/json
GET https://itunes.apple.com/us/rss/topmovies/genre={id}/limit=25/json
GET https://itunes.apple.com/lookup?id={trackId}&entity=movie
```

Five storefronts (`us, gb, in, ca, au`) plus twelve genre shelves, merged and de-duplicated:
**~350 unique films**, all current. Each entry gives name, release date, studio, artwork and
a summary; `lookup` adds the long synopsis, runtime and `previewUrl` — an official trailer
MP4 that ExoPlayer plays natively.

No key, no quota, no scraping. Artwork is requested at `600x900bb` from Apple's own CDN by
rewriting the size segment of the returned URL.

### B. Series — TVmaze (real search, real episodes)

```
GET https://api.tvmaze.com/search/shows?q={query}
GET https://api.tvmaze.com/shows/{id}?embed[]=episodes&embed[]=cast
```

Free and keyless. Gives season/episode numbers, titles, air dates, runtimes and cast.
This is what fills the Episodes list on a series detail screen — a chart entry has no
episode data of its own, so the repository looks it up by name and attaches it.

### C. Playback — your library (full length)

```
POST {server}/Users/AuthenticateByName      -> access token + user id
GET  {server}/Users/{id}/Items              -> movies / series
GET  {server}/Videos/{id}/stream            -> direct play
```

Point Bunvision at Jellyfin (or anything that speaks the same API) from **Edit Profile →
Content source**. From then on every matching title plays in full, and the Play button
stops saying "Play Trailer".

### Resolution order

```
episode.streamUrl  ->  title.streamUrl  ->  title.trailerUrl  ->  lazy trailer lookup  ->  null
```

`null` is a real state, not an error: the player says "Nothing to play here" and the detail
screen explains that no source is connected. Nothing pretends.

---

## 3. Three legitimate ways to fill a library

### A. Public domain and openly licensed

- Internet Archive `feature_films` collection, Library of Congress, Prelinger, NFB Canada,
  EUFILM, BFI free collections.
- Open licences: *Sita Sings the Blues* (CC BY-SA), *Big Buck Bunny*, Blender open movies.

Cost: zero. Catch: the catalogue skews old. Bunvision 1.0 shipped this; 1.1 replaced it
because "real movies" was the actual requirement.

### B. Your own disc rips / purchases

Rip your Blu-rays, put them on Jellyfin, stream to your phone. Legal in most places for
personal use; keep it private. This is what `JellyfinSource` is for.

### C. Licensed catalogue (the only way to get new releases at scale)

You need a distribution agreement, or a B2B aggregator that already has one:

- **Filmon / Vuulr / Juice / Megogo B2B / Amagi** — content marketplaces, per-title or revenue share.
- **Studio/aggregator APIs** — return a signed HLS/DASH URL, usually Widevine or FairPlay protected.
- **AVOD partner programmes** — Tubi, Pluto TV, Plex Free, Samsung TV Plus.

Same shape as above: fetch catalogue → get signed URL → hand to ExoPlayer. DRM adds
`MediaDrm` + `DefaultDrmSessionManager` in Media3.

### D. Your own origin (if you own the rights)

```
Camera/master -> ffmpeg -> HLS ladder (240p...1080p) -> S3/R2 + CDN
                                   |
                     manifest signed per session (JWT, 5 min TTL)
```

---

## 4. What MovieBox / NetMirror actually do (and why Bunvision won't)

They scrape embed hosts and pirate CDNs, keep a rotating provider list, and break every few
weeks when a host changes its token scheme. Their "providers" are the product; the app is
disposable. That is why clones of them have a shelf life measured in months.

Bunvision deliberately has no provider list, no scraper and no obfuscated endpoints. The
catalogue is public metadata; the playback is content you own. If you want the MovieBox
catalogue specifically, the only legal route is section 3C — a licensing deal.

---

## 5. Adding a source to Bunvision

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

Register it in `BunRepository` and it appears everywhere — hero, search, detail, player,
resume — with no other change. `AppleSource` and `TvMazeSource` are the two reference
implementations to copy.

### Series support

`Title.kind` is `MOVIE` or `SERIES`, and `Title.episodes` carries `Episode` objects
(season, number, title, runtime, optional stream URL). The detail screen renders the list
with per-episode tap targets; Jellyfin returns episodes directly, TVmaze supplies them for
chart entries, and an episode with a null URL simply falls back to the title's own source.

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
- confirm the Apple trailer URL is a plain HTTPS MP4 and that no request leaves for a third party;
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
