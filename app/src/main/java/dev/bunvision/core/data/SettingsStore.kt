package dev.bunvision.core.data

import android.content.Context
import dev.bunvision.core.model.WatchProgress

enum class SourceMode { ARCHIVE_CATALOG, ARCHIVE_LIVE, JELLYFIN }

/**
 * Small, boring, synchronous preference store. No DataStore dependency needed
 * for four keys, and reads happen on the main thread at startup only.
 */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("bunvision.settings", Context.MODE_PRIVATE)

    var mode: SourceMode
        get() = runCatching {
            SourceMode.valueOf(prefs.getString(KEY_MODE, SourceMode.ARCHIVE_CATALOG.name)!!)
        }.getOrDefault(SourceMode.ARCHIVE_CATALOG)
        set(value) = prefs.edit().putString(KEY_MODE, value.name).apply()

    var signedIn: Boolean
        get() = prefs.getBoolean(KEY_SIGNED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_SIGNED_IN, value).apply()

    var email: String
        get() = prefs.getString(KEY_EMAIL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_EMAIL, value).apply()

    var smartDownloads: Boolean
        get() = prefs.getBoolean(KEY_SMART_DL, true)
        set(value) = prefs.edit().putBoolean(KEY_SMART_DL, value).apply()

    var autoplayNext: Boolean
        get() = prefs.getBoolean(KEY_AUTOPLAY_NEXT, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTOPLAY_NEXT, value).apply()

    var autoplayPreviews: Boolean
        get() = prefs.getBoolean(KEY_AUTOPLAY_PREV, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTOPLAY_PREV, value).apply()

    var onboarded: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDED, value).apply()

    var jellyfinUrl: String
        get() = prefs.getString(KEY_JF_URL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_JF_URL, value).apply()

    var jellyfinUser: String
        get() = prefs.getString(KEY_JF_USER, "") ?: ""
        set(value) = prefs.edit().putString(KEY_JF_USER, value).apply()

    var jellyfinPassword: String
        get() = prefs.getString(KEY_JF_PASS, "") ?: ""
        set(value) = prefs.edit().putString(KEY_JF_PASS, value).apply()

    fun myList(): Set<String> =
        prefs.getStringSet(KEY_LIST, emptySet())?.toSet() ?: emptySet()

    /** @return true when the title is now saved. */
    fun toggleMyList(id: String): Boolean {
        val current = myList().toMutableSet()
        val added = if (current.contains(id)) {
            current.remove(id); false
        } else {
            current.add(id); true
        }
        prefs.edit().putStringSet(KEY_LIST, current).apply()
        return added
    }

    fun progress(id: String): WatchProgress? {
        val raw = prefs.getStringSet(KEY_PROGRESS, emptySet())?.firstOrNull { it.startsWith("$id|") } ?: return null
        val parts = raw.split('|')
        if (parts.size != 3) return null
        val position = parts[1].toLongOrNull() ?: return null
        val duration = parts[2].toLongOrNull() ?: return null
        return WatchProgress(id, position, duration)
    }

    fun saveProgress(progress: WatchProgress) {
        val current = prefs.getStringSet(KEY_PROGRESS, emptySet())
            ?.filterNot { it.startsWith("${progress.titleId}|") }
            ?.toMutableSet() ?: mutableSetOf()
        current.add("${progress.titleId}|${progress.positionMs}|${progress.durationMs}")
        prefs.edit().putStringSet(KEY_PROGRESS, current).apply()
    }

    fun allProgress(): List<WatchProgress> =
        prefs.getStringSet(KEY_PROGRESS, emptySet())?.mapNotNull { raw ->
            val parts = raw.split('|')
            if (parts.size != 3) return@mapNotNull null
            val position = parts[1].toLongOrNull() ?: return@mapNotNull null
            val duration = parts[2].toLongOrNull() ?: return@mapNotNull null
            WatchProgress(parts[0], position, duration)
        }?.sortedByDescending { it.positionMs } ?: emptyList()

    fun clearProgress() = prefs.edit().remove(KEY_PROGRESS).apply()

    private companion object {
        const val KEY_SIGNED_IN = "signed_in"
        const val KEY_EMAIL = "email"
        const val KEY_SMART_DL = "smart_downloads"
        const val KEY_AUTOPLAY_NEXT = "autoplay_next"
        const val KEY_AUTOPLAY_PREV = "autoplay_previews"
        const val KEY_MODE = "source_mode"
        const val KEY_ONBOARDED = "onboarded"
        const val KEY_LIST = "my_list"
        const val KEY_PROGRESS = "progress"
        const val KEY_JF_URL = "jellyfin_url"
        const val KEY_JF_USER = "jellyfin_user"
        const val KEY_JF_PASS = "jellyfin_pass"
    }
}
