package dev.bunvision.core.data

import android.content.Context
import dev.bunvision.core.data.source.AppleSource
import dev.bunvision.core.data.source.JellyfinSource
import dev.bunvision.core.data.source.TvMazeSource
import dev.bunvision.core.model.Episode
import dev.bunvision.core.model.HomeFeed
import dev.bunvision.core.model.Rail
import dev.bunvision.core.model.RailLayout
import dev.bunvision.core.model.Title
import dev.bunvision.core.model.TitleKind
import java.util.concurrent.ConcurrentHashMap

/**
 * Composes the three things Bunvision can honestly show:
 *
 *  - Apple charts   real films and series, real artwork, official trailers
 *  - TVmaze         real series search and real episode lists
 *  - Jellyfin       the user's own library, when they connect one
 *
 * Playback resolves in that order of entitlement: an owned copy first, then an
 * official trailer. If neither exists the app says so instead of failing
 * silently.
 */
class BunRepository(context: Context) {

    val settings = SettingsStore(context)

    private val apple = AppleSource()
    private val tvmaze = TvMazeSource()
    private val index = ConcurrentHashMap<String, Title>()

    fun jellyfin(): JellyfinSource? {
        val url = settings.jellyfinUrl
        if (url.isBlank()) return null
        return JellyfinSource(
            JellyfinSource.Config(
                baseUrl = url,
                username = settings.jellyfinUser,
                password = settings.jellyfinPassword,
            )
        )
    }

    /* ------------------------------------------------------------------ feed */

    suspend fun feed(): HomeFeed {
        val films = runCatching { apple.movies() }.getOrDefault(emptyList())
        val shows = runCatching { apple.series() }.getOrDefault(emptyList())
        val library = jellyfin()?.let { jf -> runCatching { jf.home() }.getOrNull() }

        (films + shows).forEach { index[it.id] = it }

        val hero = films.filter { it.synopsis.isNotBlank() }.take(5).ifEmpty { films.take(5) }

        val rails = buildList {
            library?.rails?.forEach { add(it) }
            if (films.isNotEmpty()) {
                add(Rail("trending", "Trending Now", films.take(20), RailLayout.POSTER))
                add(Rail("top10", "Top 10 Today", films.take(10), RailLayout.RANKED))
                add(
                    Rail(
                        "new",
                        "New Releases",
                        films.sortedByDescending { it.year ?: 0 }.take(20),
                        RailLayout.WIDE,
                    )
                )
            }
            if (shows.isNotEmpty()) {
                add(Rail("series", "Series to Binge", shows.take(20), RailLayout.POSTER))
            }
            genreRails(films).forEach { add(it) }
        }.distinctBy { it.id }.filter { it.items.isNotEmpty() }

        val label = buildList {
            if (films.isNotEmpty() || shows.isNotEmpty()) add("Apple Charts · TVmaze")
            if (library != null) add("Your library")
        }.joinToString(" · ").ifBlank { "No source connected" }

        return HomeFeed(hero = hero, rails = rails, sourceLabel = label)
    }

    private fun genreRails(films: List<Title>): List<Rail> =
        films.flatMap { film -> film.genres.map { it to film } }
            .groupBy({ it.first }, { it.second })
            .filterKeys { it.isNotBlank() }
            .entries
            .sortedByDescending { it.value.size }
            .take(5)
            .map { (genre, items) ->
                Rail(
                    id = "genre:${genre.lowercase()}",
                    title = genre,
                    items = items.distinctBy { it.id }.take(20),
                    layout = RailLayout.POSTER,
                )
            }

    /* ---------------------------------------------------------------- search */

    suspend fun search(query: String): List<Title> {
        if (query.isBlank()) return emptyList()
        val needle = query.trim()
        val series = runCatching { tvmaze.search(needle) }.getOrDefault(emptyList())
        val films = runCatching { apple.movies() }
            .getOrDefault(emptyList())
            .filter {
                it.title.contains(needle, ignoreCase = true) ||
                    it.genres.any { g -> g.contains(needle, ignoreCase = true) }
            }
            .take(30)
        val results = (series + films).distinctBy { it.title.lowercase() + "|" + it.kind }
        results.forEach { index[it.id] = it }
        return results
    }

    /* ---------------------------------------------------------------- detail */

    /** Fills in synopsis, trailer, runtime and episodes. Safe to call twice. */
    suspend fun enrich(title: Title): Title {
        val enriched = when (title.source) {
            "apple" -> runCatching { apple.detail(title) }.getOrDefault(title)
            "tvmaze" -> title.externalId?.let { id ->
                runCatching { tvmaze.detail(id) }.getOrNull()
            } ?: title
            "jellyfin" -> runCatching { jellyfin()?.detail(title.id) }.getOrNull() ?: title
            else -> title
        }

        // A chart series has no episode list of its own; TVmaze usually has one.
        val withEpisodes = if (enriched.kind == TitleKind.SERIES && enriched.episodes.isEmpty()) {
            runCatching { tvmaze.byName(enriched.title) }.getOrNull()
                ?.let { match -> enriched.copy(episodes = match.episodes) }
                ?: enriched
        } else enriched

        index[withEpisodes.id] = withEpisodes
        return withEpisodes
    }

    /* -------------------------------------------------------------- playback */

    /**
     * Owned copy first, trailer second. Returns null when there is nothing
     * legal to play — the player turns that into a plain explanation.
     */
    suspend fun playbackUrl(title: Title, episode: Episode? = null): String? {
        episode?.streamUrl?.takeIf { it.isNotBlank() }?.let { return it }
        title.streamUrl?.takeIf { it.isNotBlank() }?.let { return it }
        title.trailerUrl?.takeIf { it.isNotBlank() }?.let { return it }

        if (title.source == "apple") {
            runCatching { apple.detail(title) }.getOrNull()
                ?.trailerUrl?.takeIf { it.isNotBlank() }?.let { return it }
        }
        if (title.source == "jellyfin") {
            runCatching { jellyfin()?.resolveStream(title) }.getOrNull()
                ?.takeIf { it.isNotBlank() }?.let { return it }
        }
        return null
    }

    /* ----------------------------------------------------------------- misc */

    fun cached(id: String): Title? = index[id]

    fun catalogue(): List<Title> = index.values.toList()
}
