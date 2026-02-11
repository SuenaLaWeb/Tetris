package com.emergentai.tetris3d.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "tetris_settings")

class PreferencesRepository(private val context: Context) {

    val highScore: Flow<Int> = context.dataStore.data.map { it[Keys.HighScore] ?: 0 }
    val musicEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.MusicEnabled] ?: true }
    val musicVolume: Flow<Float> = context.dataStore.data.map { it[Keys.MusicVolume] ?: 0.45f }

    suspend fun saveHighScore(score: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.HighScore] ?: 0
            if (score > current) prefs[Keys.HighScore] = score
        }
    }

    suspend fun saveMusic(enabled: Boolean, volume: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MusicEnabled] = enabled
            prefs[Keys.MusicVolume] = volume.coerceIn(0f, 1f)
        }
    }

    private object Keys {
        val HighScore: Preferences.Key<Int> = intPreferencesKey("high_score")
        val MusicEnabled: Preferences.Key<Boolean> = booleanPreferencesKey("music_enabled")
        val MusicVolume: Preferences.Key<Float> = floatPreferencesKey("music_volume")
    }
}
