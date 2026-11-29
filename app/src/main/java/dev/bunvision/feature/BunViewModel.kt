package dev.bunvision.feature

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.bunvision.core.data.BunRepository
import dev.bunvision.core.data.Catalog
import dev.bunvision.core.data.SourceMode
import dev.bunvision.core.model.Episode
import dev.bunvision.core.model.HomeFeed
import dev.bunvision.core.model.Title
import dev.bunvision.core.model.TitleKind
import dev.bunvision.core.model.WatchProgress
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class BunTab(val label: String) {
    HOME("Home & Hot"),
    NEWS("News & Trends"),
    LAUGHS("Fast Laughs"),
    DOWNLOADS("Downloads"),
}

data class BunUiState(
    val booting: Boolean = true,
    val feed: HomeFeed? = null,
    val sourceLabel: String = "",
    val tab: BunTab = BunTab.HOME,
    val homeTab: Int = 1,
    val category: String? = null,
    val query: String = "",
    val results: List<Title> = emptyList(),
    val searching: Boolean = false,
    val myList: List<Title> = emptyList(),
    val continueWatching: List<Title> = emptyList(),
    val progress: Map<String, WatchProgress> = emptyMap(),
    val mode: SourceMode = SourceMode.ARCHIVE_CATALOG,
    val signedIn: Boolean = false,
    val email: String = "",
    val smartDownloads: Boolean = true,
    val autoplayNext: Boolean = true,
    val autoplayPreviews: Boolean = true,
    val snack: String? = null,
)

class BunViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = BunRepository(app)
    private val index = mutableMapOf<String, Title>()
    private var searchJob: Job? = null

    var state by mutableStateOf(BunUiState())
        private set

    init {
        index.putAll(Catalog.all.associateBy { it.id })
        state = state.copy(
            mode = repo.settings.mode,
            signedIn = repo.settings.signedIn,
            email = repo.settings.email,
            smartDownloads = repo.settings.smartDownloads,
            autoplayNext = repo.settings.autoplayNext,
            autoplayPreviews = repo.settings.autoplayPreviews,
        )
        refresh()
    }

    /* ------------------------------------------------------------------ auth */

    fun signIn(email: String) {
        val clean = email.trim().ifBlank { "guest@bunvision.app" }
        repo.settings.signedIn = true
        repo.settings.email = clean
        state = state.copy(signedIn = true, email = clean)
    }

    fun signOut() {
        repo.settings.signedIn = false
        state = state.copy(signedIn = false, email = "")
    }

    val displayName: String
        get() = state.email.substringBefore('@')
            .replaceFirstChar { it.uppercase() }
            .ifBlank { "Guest" }

    /* ------------------------------------------------------------------ feed */

    fun refresh() {
        viewModelScope.launch {
            val feed = repo.feed()
            feed.hero.forEach { index[it.id] = it }
            feed.rails.forEach { rail -> rail.items.forEach { index[it.id] = it } }
            state = state.copy(booting = false, feed = feed, sourceLabel = feed.sourceLabel)
            syncLibrary()
        }
    }

    private fun syncLibrary() {
        val saved = repo.settings.myList()
        val progress = repo.settings.allProgress().associateBy { it.titleId }
        val savedTitles = saved.mapNotNull { index[it] ?: Catalog.byId(it) }
        val resumable = progress.keys
            .mapNotNull { index[it] ?: Catalog.byId(it) }
            .filter { (progress[it.id]?.fraction ?: 0f) < 0.97f }
        state = state.copy(
            myList = savedTitles,
            progress = progress,
            continueWatching = resumable,
        )
    }

    /* -------------------------------------------------------------- browsing */

    fun selectTab(tab: BunTab) {
        state = state.copy(tab = tab)
    }

    fun selectHomeTab(index: Int) {
        state = state.copy(homeTab = index, category = null)
    }

    fun selectCategory(category: String?) {
        state = state.copy(category = category)
    }

    /** Films shown on the home shelf, respecting the source when it has data. */
    fun films(): List<Title> {
        val fromFeed = state.feed?.rails?.flatMap { it.items }?.filter { it.kind == TitleKind.MOVIE }.orEmpty()
        return (fromFeed + Catalog.films).distinctBy { it.id }
    }

    fun series(): List<Title> {
        val fromFeed = state.feed?.rails?.flatMap { it.items }?.filter { it.kind == TitleKind.SERIES }.orEmpty()
        return (fromFeed + Catalog.series).distinctBy { it.id }
    }

    fun featuredFilms(): List<Title> {
        val hero = state.feed?.hero.orEmpty().filter { it.kind == TitleKind.MOVIE }
        return (hero + Catalog.films).distinctBy { it.id }.take(4)
    }

    fun featuredSeries(): List<Title> =
        (Catalog.series + state.feed?.hero.orEmpty().filter { it.kind == TitleKind.SERIES })
            .distinctBy { it.id }.take(3)

    fun laughs(): List<Title> =
        Catalog.films.filter { t ->
            t.genres.any { it in setOf("Comedy", "Animation", "Cult") }
        }

    fun news(): List<Title> =
        Catalog.all.sortedByDescending { it.year ?: 0 }.take(12)

    fun categoryTitles(category: String): List<Title> =
        Catalog.all.filter { t -> t.genres.any { it.equals(category, ignoreCase = true) } }

    fun genres(): List<String> =
        Catalog.all.flatMap { it.genres }.groupingBy { it }.eachCount()
            .entries.sortedByDescending { it.value }
            .map { it.key }
            .take(12)

    /* ---------------------------------------------------------------- search */

    fun onQueryChange(query: String) {
        state = state.copy(query = query, searching = query.isNotBlank())
        searchJob?.cancel()
        if (query.isBlank()) {
            state = state.copy(results = emptyList(), searching = false)
            return
        }
        searchJob = viewModelScope.launch {
            delay(180)
            val results = repo.search(query)
            results.forEach { index[it.id] = it }
            state = state.copy(results = results, searching = false)
        }
    }

    /* --------------------------------------------------------------- library */

    fun isSaved(id: String): Boolean = state.myList.any { it.id == id }

    fun toggleSaved(title: Title) {
        val added = repo.settings.toggleMyList(title.id)
        index[title.id] = title
        syncLibrary()
        state = state.copy(snack = if (added) "Added to My List" else "Removed from My List")
    }

    fun consumeSnack() {
        state = state.copy(snack = null)
    }

    fun setSmartDownloads(value: Boolean) {
        repo.settings.smartDownloads = value
        state = state.copy(smartDownloads = value)
    }

    fun setAutoplayNext(value: Boolean) {
        repo.settings.autoplayNext = value
        state = state.copy(autoplayNext = value)
    }

    fun setAutoplayPreviews(value: Boolean) {
        repo.settings.autoplayPreviews = value
        state = state.copy(autoplayPreviews = value)
    }

    /* -------------------------------------------------------------- playback */

    suspend fun streamUrl(title: Title, episode: Episode? = null): String? {
        val direct = episode?.streamUrl
        if (!direct.isNullOrBlank()) return direct
        return repo.streamUrl(title)
    }

    fun saveProgress(titleId: String, positionMs: Long, durationMs: Long) {
        if (durationMs <= 0L) return
        repo.settings.saveProgress(WatchProgress(titleId, positionMs, durationMs))
        syncLibrary()
    }

    fun clearHistory() {
        repo.settings.clearProgress()
        syncLibrary()
    }

    /* ---------------------------------------------------------------- source */

    fun setMode(mode: SourceMode) {
        repo.settings.mode = mode
        state = state.copy(mode = mode, booting = true)
        refresh()
    }

    fun configureJellyfin(url: String, user: String, password: String) {
        repo.settings.jellyfinUrl = url
        repo.settings.jellyfinUser = user
        repo.settings.jellyfinPassword = password
        setMode(SourceMode.JELLYFIN)
    }

    fun titleById(id: String): Title? = index[id] ?: Catalog.byId(id)
}
