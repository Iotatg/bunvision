package dev.bunvision.core.data.source

import dev.bunvision.core.model.Title
import dev.bunvision.core.model.TitleKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject

/**
 * Apple's public storefront feeds — keyless, documented, and real.
 *
 *   chart  -> https://itunes.apple.com/{cc}/rss/topmovies/limit=25/json
 *   genre  -> https://itunes.apple.com/us/rss/topmovies/genre={id}/limit=25/json
 *   detail -> https://itunes.apple.com/lookup?id={trackId}&entity=movie
 *
 * The charts are today's actual top-selling films per storefront and per
 * genre, which is why this catalogue reads like a real store and not like a
 * fixed list of classics. The lookup adds the long synopsis, runtime, and an
 * official trailer MP4 (previewUrl) that ExoPlayer plays directly.
 */
class AppleSource {

    private data class Genre(val id: Int, val name: String)

    private val genres = listOf(
        Genre(4401, "Action & Adventure"),
        Genre(4404, "Comedy"),
        Genre(4406, "Drama"),
        Genre(4405, "Documentary"),
        Genre(4408, "Horror"),
        Genre(4413, "Sci-Fi & Fantasy"),
        Genre(4416, "Thriller"),
        Genre(4412, "Romance"),
        Genre(4410, "Kids & Family"),
        Genre(4403, "Classics"),
        Genre(4407, "Foreign"),
        Genre(4432, "Bollywood"),
    )

    private val chartCache = HashMap<String, List<Title>>()
    private val detailCache = HashMap<String, Title>()
    private val lock = Mutex()

    private var movieCache: List<Title>? = null
    private var seriesCache: List<Title>? = null

    /** The whole film catalogue: country charts plus every genre shelf. */
    suspend fun movies(force: Boolean = false): List<Title> = withContext(Dispatchers.IO) {
        lock.withLock { movieCache }?.takeIf { !force }?.let { return@withContext it }

        val countryFeeds = listOf("us", "gb", "in", "ca", "au")
            .map { async { chart("$it:topmovies", "https://itunes.apple.com/$it/rss/topmovies/limit=25/json", TitleKind.MOVIE, null) } }
        val genreFeeds = genres.map { genre ->
            async {
                chart(
                    key = "us:genre:${genre.id}",
                    url = "https://itunes.apple.com/us/rss/topmovies/genre=${genre.id}/limit=25/json",
                    kind = TitleKind.MOVIE,
                    genre = genre.name,
                )
            }
        }

        val all = coroutineScope { (countryFeeds + genreFeeds).awaitAll() }.flatten()
        val merged = all.groupBy { it.externalId ?: it.id }.values.map { group ->
            val first = group.first()
            first.copy(
                genres = group.flatMap { it.genres }.distinct().take(3),
                synopsis = group.map { it.synopsis }.maxByOrNull { it.length } ?: first.synopsis,
                posterUrl = group.firstNotNullOfOrNull { it.posterUrl },
                backdropUrl = group.firstNotNullOfOrNull { it.backdropUrl },
            )
        }
        val ordered = merged
            .distinctBy { it.title.lowercase() + "|" + (it.year ?: 0) }
            .sortedByDescending { it.year ?: 0 }
        lock.withLock { movieCache = ordered }
        ordered
    }

    /** Series shelf, by season bundle — the shows people are actually buying. */
    suspend fun series(force: Boolean = false): List<Title> = withContext(Dispatchers.IO) {
        lock.withLock { seriesCache }?.takeIf { !force }?.let { return@withContext it }
        val feeds = listOf("us", "gb", "in").map { cc ->
            async {
                chart(
                    key = "$cc:toptvseasons",
                    url = "https://itunes.apple.com/$cc/rss/toptvseasons/limit=25/json",
                    kind = TitleKind.SERIES,
                    genre = null,
                )
            }
        }
        val merged = coroutineScope { feeds.awaitAll() }.flatten()
            .distinctBy { it.externalId }
        lock.withLock { seriesCache = merged }
        merged
    }

    private suspend fun chart(
        key: String,
        url: String,
        kind: TitleKind,
        genre: String?,
    ): List<Title> {
        lock.withLock { chartCache[key] }?.let { return it }
        val body = withTimeoutOrNull(12_000) { runCatching { Http.get(url) }.getOrNull() }
            ?: return emptyList()
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return emptyList()
        val entries = json.optJSONObject("feed").entries()
        val parsed = entries.mapNotNull { parseEntry(it, kind, genre) }
        lock.withLock { chartCache[key] = parsed }
        return parsed
    }

    private fun JSONObject?.entries(): List<JSONObject> {
        val raw = this?.opt("entry") ?: return emptyList()
        return when (raw) {
            is JSONArray -> (0 until raw.length()).mapNotNull { raw.optJSONObject(it) }
            is JSONObject -> listOf(raw)
            else -> emptyList()
        }
    }

    private fun parseEntry(entry: JSONObject, kind: TitleKind, genre: String?): Title? {
        val id = entry.optJSONObject("id")?.optJSONObject("attributes")
            ?.optString("im:id").orEmpty()
        val name = entry.optJSONObject("im:name")?.optString("label").orEmpty()
        if (id.isBlank() || name.isBlank()) return null

        val images = entry.optJSONArray("im:image")
        val artwork = images?.optJSONObject(images.length() - 1)?.optString("label")
            ?.let(::upscale)

        val summary = entry.optJSONObject("summary")?.optString("label").orEmpty()
        val artist = entry.optJSONObject("im:artist")?.optString("label").orEmpty()
        val category = entry.optJSONObject("category")?.optJSONObject("attributes")
            ?.optString("label").orEmpty()
        val released = entry.optJSONObject("im:releaseDate")?.optString("label").orEmpty()

        // Apple appends "(2026)" to disambiguate, and titles season bundles
        // "Show, Season 4" / "Show: The Complete Series". Neither belongs in a
        // display name when the year is already in the meta line.
        val noYear = name.replace(Regex("\\s*\\((?:19|20)\\d{2}\\)$"), "")
        val cleanName = if (kind == TitleKind.SERIES) {
            noYear.substringBefore(", Season")
                .substringBefore(", The Complete")
                .substringBefore(": The Complete")
        } else noYear

        return Title(
            id = "apple:${if (kind == TitleKind.MOVIE) "m" else "s"}:$id",
            title = cleanName.ifBlank { name },
            year = released.take(4).toIntOrNull(),
            runtimeMinutes = null,
            genres = listOfNotNull(genre ?: category.ifBlank { null }),
            tagline = artist,
            synopsis = summary,
            posterUrl = artwork,
            backdropUrl = artwork,
            score = 0.0,
            kind = kind,
            source = "apple",
            externalId = id,
        )
    }

    /**
     * Long synopsis, runtime, genres, studio and the official trailer.
     * Cached — a detail screen can be revisited many times.
     */
    suspend fun detail(title: Title): Title = withContext(Dispatchers.IO) {
        val id = title.externalId ?: return@withContext title
        lock.withLock { detailCache[title.id] }?.let { return@withContext it.mergeInto(title) }

        val entity = if (title.kind == TitleKind.MOVIE) "movie" else "tvSeason"
        val url = "https://itunes.apple.com/lookup?id=$id&entity=$entity&country=us"
        val body = withTimeoutOrNull(12_000) { runCatching { Http.get(url) }.getOrNull() }
            ?: return@withContext title
        val result = runCatching {
            JSONObject(body).optJSONArray("results")?.optJSONObject(0)
        }.getOrNull() ?: return@withContext title

        val artwork = result.optString("artworkUrl100").takeIf { it.isNotBlank() }?.let(::upscale)
        val enriched = title.copy(
            title = result.optString("trackName").ifBlank { title.title },
            synopsis = result.optString("longDescription")
                .ifBlank { result.optString("shortDescription") }
                .ifBlank { title.synopsis },
            genres = listOfNotNull(
                result.optString("primaryGenreName").ifBlank { null },
            ).ifEmpty { title.genres },
            posterUrl = artwork ?: title.posterUrl,
            backdropUrl = artwork ?: title.backdropUrl,
            runtimeMinutes = result.optLong("trackTimeMillis", 0L)
                .takeIf { it > 0 }?.let { (it / 60_000L).toInt() },
            trailerUrl = result.optString("previewUrl").takeIf { it.isNotBlank() },
            cast = listOfNotNull(result.optString("artistName").ifBlank { null }),
            score = result.optDouble("averageUserRating", 0.0).takeIf { it > 0 }?.times(2.0)
                ?: title.score,
        )
        lock.withLock { detailCache[title.id] = enriched }
        enriched
    }

    private fun Title.mergeInto(base: Title): Title = copy(
        streamUrl = base.streamUrl ?: streamUrl,
        episodes = base.episodes.ifEmpty { episodes },
    )

    /** 100x100bb.jpg -> 600x900bb.jpg: same asset, sharper. */
    private fun upscale(url: String): String =
        url.replace(Regex("/\\d+x\\d+bb\\.(jpg|png)$"), "/600x900bb.jpg")
}
