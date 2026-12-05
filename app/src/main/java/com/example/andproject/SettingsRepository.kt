package com.example.andproject

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsStore by preferencesDataStore(name = "qoyma_settings")

class SettingsRepository(context: Context) {
    private val store = context.applicationContext.settingsStore
    private val darkKey = booleanPreferencesKey("dark_theme")

    val darkTheme = store.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> preferences[darkKey] ?: false }

    suspend fun setDarkTheme(enabled: Boolean) {
        store.edit { preferences -> preferences[darkKey] = enabled }
    }
}