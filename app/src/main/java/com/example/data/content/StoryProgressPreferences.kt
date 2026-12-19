package com.example.data.content

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.storyProgressDataStore by preferencesDataStore(
    name = "story_progress_prefs",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

class StoryProgressPreferences(private val context: Context) {

    private object Keys {
        val READ_STORY_KEYS: Preferences.Key<Set<String>> = stringSetPreferencesKey("read_story_keys")
    }

    val readStoryKeysFlow: Flow<Set<String>> = context.storyProgressDataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs -> prefs[Keys.READ_STORY_KEYS].orEmpty() }

    suspend fun markRead(storyKey: String) {
        if (storyKey.isBlank()) return
        runCatching {
            context.storyProgressDataStore.edit { prefs ->
                val current = prefs[Keys.READ_STORY_KEYS].orEmpty()
                if (!current.contains(storyKey)) {
                    prefs[Keys.READ_STORY_KEYS] = current + storyKey
                }
            }
        }
    }

    suspend fun toggleRead(storyKey: String) {
        if (storyKey.isBlank()) return
        runCatching {
            context.storyProgressDataStore.edit { prefs ->
                val current = prefs[Keys.READ_STORY_KEYS].orEmpty()
                prefs[Keys.READ_STORY_KEYS] = if (current.contains(storyKey)) {
                    current - storyKey
                } else {
                    current + storyKey
                }
            }
        }
    }
}
