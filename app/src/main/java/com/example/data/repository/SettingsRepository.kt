package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ClockSettings
import com.example.model.StopwatchState
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException

private val Context.chronoDataStore: DataStore<Preferences> by preferencesDataStore(name = "chrono_preferences")

class SettingsRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour_format")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val STOPWATCH_STATE = stringPreferencesKey("stopwatch_state_json")
    }

    val settings: Flow<ClockSettings> = context.chronoDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw exception
        }
        .map { prefs ->
            ClockSettings(
                is24HourFormat = prefs[Keys.IS_24_HOUR] ?: false,
                themeMode = runCatching {
                    ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
                }.getOrDefault(ThemeMode.SYSTEM),
                showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
                useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false
            )
        }

    val stopwatchState: Flow<StopwatchState> = context.chronoDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw exception
        }
        .map { prefs ->
            val raw = prefs[Keys.STOPWATCH_STATE]
            if (raw.isNullOrBlank()) {
                StopwatchState()
            } else {
                runCatching { json.decodeFromString<StopwatchState>(raw) }
                    .getOrDefault(StopwatchState())
            }
        }

    suspend fun set24HourFormat(is24Hour: Boolean) {
        context.chronoDataStore.edit { prefs ->
            prefs[Keys.IS_24_HOUR] = is24Hour
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.chronoDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setShowSeconds(show: Boolean) {
        context.chronoDataStore.edit { prefs ->
            prefs[Keys.SHOW_SECONDS] = show
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.chronoDataStore.edit { prefs ->
            prefs[Keys.USE_DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun saveStopwatchState(state: StopwatchState) {
        context.chronoDataStore.edit { prefs ->
            prefs[Keys.STOPWATCH_STATE] = json.encodeToString(state)
        }
    }
}
