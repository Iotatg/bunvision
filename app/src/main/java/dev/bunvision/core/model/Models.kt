package dev.bunvision.core.model

enum class TitleKind { MOVIE, SERIES }

enum class RailLayout { POSTER, WIDE, RANKED }

data class Episode(
    val id: String,
    val number: Int,
    val title: String,
    val runtimeMinutes: Int?,
    val streamUrl: String?,
    val season: Int = 1,
)

/**
 * One catalogue entry.
 *
 * [streamUrl] is a full-length stream the user is entitled to (their own
 * Jellyfin library, or a direct link they supplied). [trailerUrl] is an
 * official trailer. A title with neither is browse-only: Bunvision will show
 * the artwork, synopsis and episodes, and say plainly that no source is
 * connected instead of pretending to have one.
 */
data class Title(
    val id: String,
    val title: String,
    val year: Int?,
    val runtimeMinutes: Int?,
    val genres: List<String>,
    val tagline: String,
    val synopsis: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val score: Double,
    val kind: TitleKind = TitleKind.MOVIE,
    /** "apple", "tvmaze", "tmdb", "jellyfin" or "link". */
    val source: String,
    val streamUrl: String? = null,
    val trailerUrl: String? = null,
    /** Provider id, used to fetch detail lazily. */
    val externalId: String? = null,
    val episodes: List<Episode> = emptyList(),
    val cast: List<String> = emptyList(),
) {
    val runtimeLabel: String
        get() = when {
            runtimeMinutes == null -> ""
            runtimeMinutes >= 60 -> "${runtimeMinutes / 60}h ${runtimeMinutes % 60}m"
            else -> "${runtimeMinutes}m"
        }

    val episodeCount: Int get() = episodes.size

    val metaLine: String
        get() = listOfNotNull(
            year?.toString(),
            runtimeLabel.ifBlank { null },
            genres.firstOrNull(),
        ).joinToString("  ·  ")

    /** True when the user actually owns a full-length copy. */
    val owned: Boolean get() = !streamUrl.isNullOrBlank()

    val playable: Boolean get() = owned || !trailerUrl.isNullOrBlank()
}

data class Rail(
    val id: String,
    val title: String,
    val items: List<Title>,
    val layout: RailLayout = RailLayout.POSTER,
)

data class HomeFeed(
    val hero: List<Title>,
    val rails: List<Rail>,
    val sourceLabel: String,
)

data class WatchProgress(
    val titleId: String,
    val positionMs: Long,
    val durationMs: Long,
) {
    val fraction: Float
        get() = if (durationMs <= 0L) 0f else (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
}
