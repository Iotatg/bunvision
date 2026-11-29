package dev.bunvision.core.data.source

import dev.bunvision.core.model.HomeFeed
import dev.bunvision.core.model.Rail
import dev.bunvision.core.model.Title
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Live Internet Archive client.
 *
 * Search  -> https://archive.org/advancedsearch.php   (metadata only, no video)
 * Stream  -> https://archive.org/metadata/{id}        (resolves a file name)
 * Playback-> https://archive.org/download/{id}/{file} (archive.org serves it)
 *
 * Bunvision only ever *links* to archive.org. It does not download, cache or
 * redistribute the films.
 */
class ArchiveOrgSource : ContentSource {

    override val label: String = "Internet Archive · live"

    private val base = "https://archive.org"

    override suspend fun home(): HomeFeed = withContext(Dispatchers.IO) {
        val popular = query("", limit = 24)
        HomeFeed(
            hero = popular.take(4),
            rails = listOf(
                Rail(id = "popular", title = "Popular in the archive", items = popular),
                Rail(
                    id = "rest",
                    title = "More to dig into",
                    items = query("subject:noir", limit = 12),
                ),
            ),
            sourceLabel = label,
        )
    }

    override suspend fun search(query: String): List<Title> = withContext(Dispatchers.IO) {
        query(query, limit = 30)
    }

    override suspend fun detail(id: String): Title? = withContext(Dispatchers.IO) {
        runCatching {
            val json = JSONObject(Http.get("$base/metadata/$id"))
            val meta = json.optJSONObject("metadata") ?: return@runCatching null
            val files = json.optJSONArray("files")
            val video = pickVideoFile(files)
            Title(
                id = id,
                title = meta.optString("title").ifBlank { id },
                year = meta.optString("year").take(4).toIntOrNull()
                    ?: meta.optString("date").take(4).toIntOrNull(),
                runtimeMinutes = null,
                genres = meta.optString("subject")
                    .split(';', ',')
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .take(3),
                tagline = "",
                synopsis = meta.optString("description")
                    .replace(Regex("<[^>]*>"), "")
                    .take(700),
                posterUrl = "$base/services/img/$id",
                backdropUrl = "$base/services/img/$id",
                score = 0.0,
                source = "archive",
                streamUrl = video?.let { "$base/download/$id/$it" },
                archiveId = id,
            )
        }.getOrNull()
    }

    override suspend fun resolveStream(title: Title): String? = withContext(Dispatchers.IO) {
        title.streamUrl?.let { return@withContext it }
        val archiveId = title.archiveId ?: title.id
        runCatching {
            val json = JSONObject(Http.get("$base/metadata/$archiveId"))
            pickVideoFile(json.optJSONArray("files"))?.let { "$base/download/$archiveId/$it" }
        }.getOrNull()
    }

    private fun query(query: String, limit: Int): List<Title> {
        val q = buildString {
            append("mediatype:movies AND collection:feature_films")
            if (query.isNotBlank()) append(" AND (").append(query).append(")")
        }
        val url = buildString {
            append("$base/advancedsearch.php?q=").append(Http.encode(q))
            append("&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=year&fl%5B%5D=date")
            append("&fl%5B%5D=description&fl%5B%5D=subject")
            append("&sort%5B%5D=downloads+desc&rows=").append(limit)
            append("&page=1&output=json")
        }
        return runCatching {
            val docs = JSONObject(Http.get(url))
                .getJSONObject("response")
                .getJSONArray("docs")
            (0 until docs.length()).mapNotNull { i ->
                val doc = docs.optJSONObject(i) ?: return@mapNotNull null
                val id = doc.optString("identifier")
                if (id.isBlank()) return@mapNotNull null
                Title(
                    id = id,
                    title = doc.optString("title").ifBlank { id },
                    year = doc.optString("year").take(4).toIntOrNull()
                        ?: doc.optString("date").take(4).toIntOrNull(),
                    runtimeMinutes = null,
                    genres = doc.optString("subject")
                        .split(';', ',')
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .take(3),
                    tagline = "",
                    synopsis = doc.optString("description")
                        .replace(Regex("<[^>]*>"), "")
                        .take(400),
                    posterUrl = "$base/services/img/$id",
                    backdropUrl = "$base/services/img/$id",
                    score = 0.0,
                    source = "archive",
                    archiveId = id,
                )
            }
        }.getOrDefault(emptyList())
    }

    /** Picks the lightest MP4 so mobile data is not punished. */
    private fun pickVideoFile(files: org.json.JSONArray?): String? {
        if (files == null) return null
        var bestName: String? = null
        var bestSize = Long.MAX_VALUE
        for (i in 0 until files.length()) {
            val file = files.optJSONObject(i) ?: continue
            val name = file.optString("name")
            if (!name.endsWith(".mp4", ignoreCase = true)) continue
            val size = file.optString("size").toLongOrNull() ?: 0L
            if (size in 1 until bestSize) {
                bestSize = size
                bestName = name
            }
        }
        return bestName
    }
}
