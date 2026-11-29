package dev.bunvision.core.data.source

import dev.bunvision.core.model.HomeFeed
import dev.bunvision.core.model.Rail
import dev.bunvision.core.model.Title
import dev.bunvision.core.model.TitleKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Jellyfin client — for a library you own or are licensed to distribute.
 *
 * Bunvision never bundles media. Point it at your server and it behaves like
 * any other Jellyfin client: authenticate, list items, stream with an API key.
 *
 *   POST /Users/AuthenticateByName   -> access token + user id
 *   GET  /Users/{id}/Items           -> movies / series
 *   GET  /Items/{id}/Images/Primary  -> artwork
 *   GET  /Videos/{id}/stream         -> playback (direct play)
 */
class JellyfinSource(private val config: Config) : ContentSource {

    data class Config(
        val baseUrl: String,
        val username: String,
        val password: String,
    )

    private data class Session(val token: String, val userId: String)

    override val label: String = "Your library · Jellyfin"

    @Volatile
    private var session: Session? = null

    private val base: String
        get() = config.baseUrl.trimEnd('/')

    private suspend fun session(): Session = session ?: withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("Username", config.username)
            .put("Pw", config.password)
            .toString()
        val json = JSONObject(
            Http.post(
                "$base/Users/AuthenticateByName",
                body,
                mapOf(
                    "X-Emby-Authorization" to
                        "MediaBrowser Client=\"Bunvision\", Device=\"Android\", " +
                        "DeviceId=\"bunvision-android\", Version=\"1.0.0\""
                ),
            )
        )
        val s = Session(
            token = json.getString("AccessToken"),
            userId = json.getJSONObject("User").getString("Id"),
        )
        session = s
        s
    }

    override suspend fun home(): HomeFeed = withContext(Dispatchers.IO) {
        val items = fetchItems(limit = 60)
        HomeFeed(
            hero = items.take(4),
            rails = listOf(
                Rail(id = "recent", title = "Recently added", items = items.take(20)),
                Rail(id = "all", title = "Your library", items = items),
            ),
            sourceLabel = label,
        )
    }

    override suspend fun search(query: String): List<Title> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val s = session()
        val url = "$base/Users/${s.userId}/Items" +
            "?searchTerm=${Http.encode(query)}" +
            "&IncludeItemTypes=Movie,Series&Recursive=true&Limit=40" +
            "&Fields=Overview,Genres,ProductionYear,RunTimeTicks" +
            "&api_key=${s.token}"
        parseItems(Http.get(url))
    }

    override suspend fun detail(id: String): Title? = withContext(Dispatchers.IO) {
        runCatching {
            val s = session()
            val url = "$base/Users/${s.userId}/Items/$id" +
                "?Fields=Overview,Genres,ProductionYear,RunTimeTicks&api_key=${s.token}"
            toTitle(JSONObject(Http.get(url)))
        }.getOrNull()
    }

    override suspend fun resolveStream(title: Title): String? = withContext(Dispatchers.IO) {
        runCatching {
            val s = session()
            "$base/Videos/${title.id}/stream?static=true&api_key=${s.token}"
        }.getOrNull()
    }

    private fun fetchItems(limit: Int): List<Title> {
        val s = sessionBlocking() ?: return emptyList()
        val url = "$base/Users/${s.userId}/Items" +
            "?IncludeItemTypes=Movie,Series&Recursive=true&SortBy=DateCreated&SortOrder=Descending" +
            "&Limit=$limit&Fields=Overview,Genres,ProductionYear,RunTimeTicks" +
            "&api_key=${s.token}"
        return parseItems(Http.get(url))
    }

    /** [fetchItems] is only called from a Dispatchers.IO block. */
    private fun sessionBlocking(): Session? = session

    private fun parseItems(raw: String): List<Title> {
        val array = JSONObject(raw).optJSONArray("Items") ?: return emptyList()
        return (0 until array.length()).mapNotNull { i ->
            array.optJSONObject(i)?.let { toTitle(it) }
        }
    }

    private fun toTitle(o: JSONObject): Title {
        val id = o.optString("Id")
        val ticks = o.optLong("RunTimeTicks", 0L)
        val isSeries = o.optString("Type").equals("Series", ignoreCase = true)
        return Title(
            id = id,
            title = o.optString("Name").ifBlank { "Untitled" },
            year = o.optInt("ProductionYear").takeIf { it > 0 },
            runtimeMinutes = if (ticks > 0) (ticks / 600_000_000L).toInt() else null,
            genres = o.optJSONArray("Genres")?.let { g ->
                (0 until g.length()).map { g.optString(it) }
            } ?: emptyList(),
            tagline = "",
            synopsis = o.optString("Overview"),
            posterUrl = "$base/Items/$id/Images/Primary?maxHeight=720&quality=90",
            backdropUrl = "$base/Items/$id/Images/Backdrop?maxHeight=900&quality=85",
            score = 0.0,
            kind = if (isSeries) TitleKind.SERIES else TitleKind.MOVIE,
            source = "jellyfin",
            streamUrl = null,
        )
    }
}
