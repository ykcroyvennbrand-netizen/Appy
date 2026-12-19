package com.example.localization

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "islamic_quiz_prefs",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

class LanguagePreferences(private val context: Context) {
    private object Keys {
        val SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        val LANGUAGE_ONBOARDED = booleanPreferencesKey("language_onboarded")
    }

    private val safePreferencesFlow: Flow<Preferences> = context.dataStore.data.catch { error ->
        if (error is IOException) {
            Log.w("LanguagePreferences", "Recovered from DataStore read error", error)
            emit(emptyPreferences())
        } else {
            throw error
        }
    }

    val languageFlow: Flow<AppLanguage> = safePreferencesFlow.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.SELECTED_LANGUAGE])
    }

    val isLanguageSelectedFlow: Flow<Boolean> = safePreferencesFlow.map { prefs ->
        prefs[Keys.LANGUAGE_ONBOARDED] == true
    }

    suspend fun previewLanguage(language: AppLanguage) {
        try {
            context.dataStore.edit { prefs ->
                prefs[Keys.SELECTED_LANGUAGE] = language.code
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("LanguagePreferences", "Unable to save preview language", e)
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        try {
            context.dataStore.edit { prefs ->
                prefs[Keys.SELECTED_LANGUAGE] = language.code
                prefs[Keys.LANGUAGE_ONBOARDED] = true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("LanguagePreferences", "Unable to save language preference", e)
        }
    }
}
