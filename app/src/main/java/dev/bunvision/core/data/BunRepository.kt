package dev.bunvision.core.data

import android.content.Context
import dev.bunvision.core.data.source.ArchiveOrgSource
import dev.bunvision.core.data.source.CatalogSource
import dev.bunvision.core.data.source.ContentSource
import dev.bunvision.core.data.source.JellyfinSource
import dev.bunvision.core.model.HomeFeed
import dev.bunvision.core.model.Title

class BunRepository(context: Context) {

    val settings = SettingsStore(context)

    private val catalogSource = CatalogSource()
    private val liveSource = ArchiveOrgSource()

    /** The source currently selected in settings, with a safe fallback. */
    fun source(): ContentSource = when (settings.mode) {
        SourceMode.ARCHIVE_CATALOG -> catalogSource
        SourceMode.ARCHIVE_LIVE -> liveSource
        SourceMode.JELLYFIN -> {
            val url = settings.jellyfinUrl
            if (url.isNotBlank()) {
                JellyfinSource(
                    JellyfinSource.Config(
                        baseUrl = url,
                        username = settings.jellyfinUser,
                        password = settings.jellyfinPassword,
                    )
                )
            } else {
                catalogSource
            }
        }
    }

    suspend fun feed(): HomeFeed =
        runCatching { source().home() }.getOrElse { catalogSource.home() }

    suspend fun search(query: String): List<Title> =
        runCatching { source().search(query) }.getOrDefault(emptyList())

    suspend fun detail(id: String): Title? =
        runCatching { source().detail(id) }.getOrNull()

    suspend fun streamUrl(title: Title): String? =
        runCatching { source().resolveStream(title) }.getOrNull()
}
