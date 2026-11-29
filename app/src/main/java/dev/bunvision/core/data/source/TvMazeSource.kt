package dev.bunvision.core.data.source

import dev.bunvision.core.model.Episode
import dev.bunvision.core.model.Title
import dev.bunvision.core.model.TitleKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject

/**
 * TVmaze — a free, keyless, publicly documented TV database.
 *
 * Used for two things only: real series search, and real episode lists
 * (season, number, air date, runtime). It carries no video, so a series found
 * here is browse-only until the user connects a library that actually holds it.
 */
class TvMazeSource {

    private val cache = HashMap<String, Title>()
    private val lock = Mutex()

    suspend fun search(query: String): List<Title> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val url = "https://api.tvmaze.com/search/shows?q=${Http.encode(query)}"
        val body = withTimeoutOrNull(12_000) { runCatching { Http.get(url) }.getOrNull() }
            ?: return@withContext emptyList()
        val array = runCatching { JSONArray(body) }.getOrNull() ?: return@withContext emptyList()
        (0 until array.length()).mapNotNull { index ->
            array.optJSONObject(index)?.optJSONObject("show")?.let(::parse)
        }
    }

    /**
     * Resolves a series by name, then loads its episodes. Chart entries carry no
     * episode data, so this is what makes a series detail screen real.
     */
    suspend fun byName(name: String): Title? = withContext(Dispatchers.IO) {
        val results = search(name)
        val match = results.firstOrNull { it.title.equals(name, ignoreCase = true) }
            ?: results.firstOrNull()
        val id = match?.externalId ?: return@withContext null
        detail(id) ?: match
    }

    suspend fun detail(showId: String): Title? = withContext(Dispatchers.IO) {
        val key = "tvmaze:s:$showId"
        lock.withLock { cache[key] }?.let { return@withContext it }
        val url = "https://api.tvmaze.com/shows/$showId?embed[]=episodes&embed[]=cast"
        val body = withTimeoutOrNull(12_000) { runCatching { Http.get(url) }.getOrNull() }
            ?: return@withContext null
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return@withContext null

        val episodes = json.optJSONObject("_embedded")?.optJSONArray("episodes")
        val cast = json.optJSONObject("_embedded")?.optJSONArray("cast")
        val parsed = parse(json).copy(
            episodes = episodes.toEpisodes(),
            cast = cast.toCast(),
        )
        lock.withLock { cache[key] = parsed }
        parsed
    }

    private fun JSONArray?.toEpisodes(): List<Episode> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { index ->
            val ep = optJSONObject(index) ?: return@mapNotNull null
            val season = ep.optInt("season", 1)
            val number = ep.optInt("number", 0)
            if (number <= 0) return@mapNotNull null
            Episode(
                id = "tvmaze:e:${ep.optInt("id")}",
                number = number,
                title = ep.optString("name").ifBlank { "Episode $number" },
                runtimeMinutes = ep.optInt("runtime", 0).takeIf { it > 0 },
                streamUrl = null,
                season = season,
            )
        }.sortedWith(compareBy({ it.season }, { it.number }))
    }

    private fun JSONArray?.toCast(): List<String> {
        if (this == null) return emptyList()
        return (0 until minOf(length(), 8)).mapNotNull { index ->
            optJSONObject(index)?.optJSONObject("person")?.optString("name")?.ifBlank { null }
        }
    }

    private fun parse(show: JSONObject): Title {
        val id = show.optInt("id")
        val image = show.optJSONObject("image")
        val rating = show.optJSONObject("rating")?.optDouble("average", 0.0) ?: 0.0
        val premiered = show.optString("premiered").take(4).toIntOrNull()
        val genres = show.optJSONArray("genres").toStringList()
        val network = show.optJSONObject("network")?.optString("name")
            ?: show.optJSONObject("webChannel")?.optString("name").orEmpty()

        return Title(
            id = "tvmaze:s:$id",
            title = show.optString("name"),
            year = premiered,
            runtimeMinutes = show.optInt("runtime", 0).takeIf { it > 0 },
            genres = genres,
            tagline = network,
            synopsis = stripHtml(show.optString("summary")),
            posterUrl = image?.optString("original")?.ifBlank { null }
                ?: image?.optString("medium")?.ifBlank { null },
            backdropUrl = image?.optString("original")?.ifBlank { null },
            score = rating * 2.0,
            kind = TitleKind.SERIES,
            source = "tvmaze",
            externalId = id.toString(),
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { optString(it).ifBlank { null } }
    }

    private fun stripHtml(raw: String): String =
        raw.replace(Regex("<[^>]*>"), "")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ")
            .trim()
}
