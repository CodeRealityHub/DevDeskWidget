package com.devdesk.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.devDeskDataStore by preferencesDataStore(name = "devdesk_settings")

class ThemePreferences(private val context: Context) {
    private val darkKey = booleanPreferencesKey("dark_mode")

    val darkMode: Flow<Boolean> = context.devDeskDataStore.data.map { preferences ->
        preferences[darkKey] ?: true
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.devDeskDataStore.edit { it[darkKey] = enabled }
    }
}
