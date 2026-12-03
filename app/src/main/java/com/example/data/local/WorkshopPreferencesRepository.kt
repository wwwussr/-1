package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.workshopDataStore: DataStore<Preferences> by preferencesDataStore(name = "workshop_prefs")

class WorkshopPreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_item_ids")
        val DARK_THEME = booleanPreferencesKey("dark_theme_enabled")
    }

    val favoriteIds: Flow<Set<String>> = context.workshopDataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_IDS] ?: setOf("thread_m8", "thread_m10", "brg_6204", "metal_st45")
    }

    val isDarkTheme: Flow<Boolean> = context.workshopDataStore.data.map { prefs ->
        prefs[Keys.DARK_THEME] ?: true
    }

    suspend fun toggleFavorite(itemId: String) {
        context.workshopDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS] ?: setOf("thread_m8", "thread_m10", "brg_6204", "metal_st45")
            prefs[Keys.FAVORITE_IDS] = if (itemId in current) current - itemId else current + itemId
        }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.workshopDataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = dark
        }
    }
}
