package com.example.coloria.utils

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private const val SETTINGS_DATASTORE_NAME = "coloria_settings"
private val Context.settingsDataStore by preferencesDataStore(name = SETTINGS_DATASTORE_NAME)
private val SOUND_ENABLED_KEY = booleanPreferencesKey("sound_enabled")
private val VIBRATION_ENABLED_KEY = booleanPreferencesKey("vibration_enabled")
private val PREPARATION_TIMER_ENABLED_KEY = booleanPreferencesKey("preparation_timer_enabled")

data class AppSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val preparationTimerEnabled: Boolean = true,
)

class SettingsStorage(context: Context) {
    private val dataStore = context.applicationContext.settingsDataStore

    val settingsFlow: Flow<AppSettings> = dataStore.data
        .catch { cause ->
            if (cause is IOException) emit(emptyPreferences()) else throw cause
        }
        .map { preferences ->
            AppSettings(
                soundEnabled = preferences[SOUND_ENABLED_KEY] ?: true,
                vibrationEnabled = preferences[VIBRATION_ENABLED_KEY] ?: true,
                preparationTimerEnabled = preferences[PREPARATION_TIMER_ENABLED_KEY] ?: true,
            )
        }

    suspend fun setSoundEnabled(enabled: Boolean) = dataStore.edit { it[SOUND_ENABLED_KEY] = enabled }
    suspend fun setVibrationEnabled(enabled: Boolean) = dataStore.edit { it[VIBRATION_ENABLED_KEY] = enabled }
    suspend fun setPreparationTimerEnabled(enabled: Boolean) = dataStore.edit { it[PREPARATION_TIMER_ENABLED_KEY] = enabled }
}

val LocalAppSettings = compositionLocalOf { AppSettings() }
val LocalSettingsStorage = compositionLocalOf<SettingsStorage?> { null }

@Composable
fun SettingsProvider(content: @Composable () -> Unit) {
    val context = LocalContext.current.applicationContext
    val storage = remember(context) { SettingsStorage(context) }
    val settings by storage.settingsFlow.collectAsState(initial = null)
    val loadedSettings = settings ?: return

    CompositionLocalProvider(
        LocalAppSettings provides loadedSettings,
        LocalSettingsStorage provides storage,
        content = content,
    )
}