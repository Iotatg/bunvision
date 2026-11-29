package dev.bunvision.core.data.source

import dev.bunvision.core.model.HomeFeed
import dev.bunvision.core.model.Title

/**
 * Everything Bunvision can play comes through one of these.
 *
 * The player, the detail sheet and the rails never know whether a title comes
 * from a public catalogue or from a server the user owns. That separation is
 * what keeps the UI honest: no screen is allowed to hard-code a vendor, and
 * the player asks for a URL instead of assuming one exists.
 */
interface ContentSource {

    /** Shown in the UI so the user always knows where content is coming from. */
    val label: String

    suspend fun home(): HomeFeed

    suspend fun search(query: String): List<Title>

    suspend fun detail(id: String): Title?

    /**
     * Resolves a playable URL for content the user is entitled to. Catalogue
     * sources return null here on purpose — they describe titles, they do not
     * own them.
     */
    suspend fun resolveStream(title: Title): String?
}

class SourceUnavailableException(message: String) : Exception(message)
