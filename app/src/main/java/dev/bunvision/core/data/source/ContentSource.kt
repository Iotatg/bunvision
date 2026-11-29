package dev.bunvision.core.data.source

import dev.bunvision.core.model.HomeFeed
import dev.bunvision.core.model.Title

/**
 * Everything Bunvision can play comes through one of these.
 *
 * The player, the detail sheet and the rails never know whether a title lives
 * on archive.org, on your own Jellyfin server, or in the bundled demo set.
 * That separation is what keeps the UI honest: no screen is allowed to
 * hard-code a content vendor.
 */
interface ContentSource {

    /** Shown in the UI so the user always knows where content is coming from. */
    val label: String

    suspend fun home(): HomeFeed

    suspend fun search(query: String): List<Title>

    suspend fun detail(id: String): Title?

    /**
     * Resolves a playable URL. Sources that already know the URL return it;
     * others (archive.org, Jellyfin) look it up on demand so the catalog can
     * be listed without touching a single byte of video.
     */
    suspend fun resolveStream(title: Title): String?
}

class SourceUnavailableException(message: String) : Exception(message)
