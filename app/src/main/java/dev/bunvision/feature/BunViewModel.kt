package dev.bunvision.feature

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.bunvision.core.data.BunRepository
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
    val catalogue: List<Title> = emptyList(),
    val tab: BunTab = BunTab.HOME,
    val homeTab: Int = 1,
    val category: String? = null,
    val query: String = "",
    val results: List<Title> = emptyList(),
    val searching: Boolean = false,
    val myList: List<Title> = emptyList(),
    val continueWatching: List<Title> = emptyList(),
    val progress: Map<String, WatchProgress> = emptyMap(),
    val mode: SourceMode = SourceMode.CHARTS,
    val signedIn: Boolean = false,
    val email: String = "",
    val smartDownloads: Boolean = true,
    val autoplayNext: Boolean = true,
    val autoplayPreviews: Boolean = true,
    val snack: String? = null,
)

class BunViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = BunRepository(app)
    private var searchJob: Job? = null

    var state by mutableStateOf(BunUiState())
        private set

    init {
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
            state = state.copy(booting = true)
            val feed = repo.feed()
            state = state.copy(
                booting = false,
                feed = feed,
                sourceLabel = feed.sourceLabel,
                catalogue = repo.catalogue(),
            )
            syncLibrary()
        }
    }

    private fun syncLibrary() {
        val saved = repo.settings.myList()
        val progress = repo.settings.allProgress().associateBy { it.titleId }
        val savedTitles = saved.mapNotNull { repo.cached(it) }
        val resumable = progress.keys
            .mapNotNull { repo.cached(it) }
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

    private fun all(): List<Title> =
        (state.catalogue + state.feed?.rails?.flatMap { it.items }.orEmpty())
            .distinctBy { it.id }

    fun films(): List<Title> = all().filter { it.kind == TitleKind.MOVIE }

    fun series(): List<Title> = all().filter { it.kind == TitleKind.SERIES }

    fun featuredFilms(): List<Title> {
        val hero = state.feed?.hero.orEmpty().filter { it.kind == TitleKind.MOVIE }
        return (hero + films()).distinctBy { it.id }.take(4)
    }

    fun featuredSeries(): List<Title> =
        (series() + state.feed?.hero.orEmpty().filter { it.kind == TitleKind.SERIES })
            .distinctBy { it.id }.take(3)

    fun laughs(): List<Title> = films().filter { film ->
        film.genres.any { genre ->
            genre.contains("Comedy", true) || genre.contains("Kids", true) ||
                genre.contains("Animation", true) || genre.contains("Family", true)
        }
    }

    fun news(): List<Title> =
        all().sortedByDescending { it.year ?: 0 }.take(14)

    fun categoryTitles(category: String): List<Title> =
        all().filter { t -> t.genres.any { it.equals(category, ignoreCase = true) } }

    fun genres(): List<String> =
        all().flatMap { it.genres }.filter { it.isNotBlank() }
            .groupingBy { it }.eachCount()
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
            delay(220)
            val results = repo.search(query)
            state = state.copy(results = results, searching = false)
        }
    }

    /* --------------------------------------------------------------- library */

    fun isSaved(id: String): Boolean = state.myList.any { it.id == id }

    fun toggleSaved(title: Title) {
        val added = repo.settings.toggleMyList(title.id)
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

    suspend fun streamUrl(title: Title, episode: Episode? = null): String? =
        repo.playbackUrl(title, episode)

    /** Resolves synopsis, trailer and episode list on demand. */
    suspend fun detail(title: Title): Title = repo.enrich(title)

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
        state = state.copy(mode = mode)
        refresh()
    }

    fun configureJellyfin(url: String, user: String, password: String) {
        repo.settings.jellyfinUrl = url
        repo.settings.jellyfinUser = user
        repo.settings.jellyfinPassword = password
        setMode(SourceMode.JELLYFIN)
    }

    fun disconnectJellyfin() {
        repo.settings.jellyfinUrl = ""
        repo.settings.jellyfinUser = ""
        repo.settings.jellyfinPassword = ""
        setMode(SourceMode.CHARTS)
    }

    fun hasLibrary(): Boolean = repo.settings.jellyfinUrl.isNotBlank()

    fun titleById(id: String): Title? = repo.cached(id)
}
