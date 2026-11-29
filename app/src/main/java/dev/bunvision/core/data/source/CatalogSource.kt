package dev.bunvision.core.data.source

import dev.bunvision.core.data.Catalog
import dev.bunvision.core.model.HomeFeed
import dev.bunvision.core.model.Rail
import dev.bunvision.core.model.RailLayout
import dev.bunvision.core.model.Title

/**
 * Bundled catalog: ships with the app so first launch is instant and offline-safe.
 * Streams are still resolved against archive.org at playback time, so the app
 * never proxies or re-hosts a single frame.
 */
class CatalogSource(
    private val archive: ArchiveOrgSource = ArchiveOrgSource(),
) : ContentSource {

    override val label: String = "Internet Archive · public domain"

    override suspend fun home(): HomeFeed {
        val all = Catalog.all
        val hero = listOf(Catalog.hisGirlFriday, Catalog.sita, Catalog.hauntedHill, Catalog.theStranger)

        val rails = buildList {
            add(
                Rail(
                    id = "feature",
                    title = "Tonight's feature",
                    items = listOf(Catalog.mclintock, Catalog.jungleBook, Catalog.theStranger, Catalog.hisGirlFriday, Catalog.sita),
                    layout = RailLayout.WIDE,
                )
            )
            add(
                Rail(
                    id = "noir",
                    title = "Noir after dark",
                    items = all.filter { t -> t.genres.any { it in setOf("Noir", "Thriller", "Crime", "Mystery") } },
                )
            )
            add(
                Rail(
                    id = "laughs",
                    title = "Laugh track",
                    items = all.filter { t -> t.genres.contains("Comedy") },
                )
            )
            add(
                Rail(
                    id = "cult",
                    title = "Cheap seats, big monsters",
                    items = all.filter { t -> t.genres.any { it in setOf("Horror", "Sci-Fi", "B-Movie", "Cult") } },
                )
            )
            add(
                Rail(
                    id = "essentials",
                    title = "The archive essentials",
                    items = all.sortedByDescending { it.score }.take(8),
                    layout = RailLayout.RANKED,
                )
            )
            add(
                Rail(
                    id = "all",
                    title = "Everything in the archive",
                    items = all,
                )
            )
        }

        return HomeFeed(hero = hero, rails = rails, sourceLabel = label)
    }

    override suspend fun search(query: String): List<Title> {
        val q = query.trim()
        if (q.isEmpty()) return Catalog.all
        return Catalog.all.filter { title ->
            title.title.contains(q, ignoreCase = true) ||
                title.genres.any { it.contains(q, ignoreCase = true) } ||
                title.cast.any { it.contains(q, ignoreCase = true) } ||
                title.synopsis.contains(q, ignoreCase = true)
        }
    }

    override suspend fun detail(id: String): Title? = Catalog.byId(id)

    override suspend fun resolveStream(title: Title): String? =
        title.streamUrl ?: archive.resolveStream(title)
}
