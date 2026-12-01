package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.yesminSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "yesmin_brain_settings"
)

object GeminiModels {
    const val DEFAULT_MODEL = "gemini-2.5-flash"
    val AVAILABLE_MODELS = listOf(
        "gemini-2.5-flash",
        "gemini-2.5-pro",
        "gemini-2.5-flash-lite",
        "gemini-2.0-flash"
    )
}

data class YesminSettings(
    val apiKey: String = "",
    val selectedModel: String = GeminiModels.DEFAULT_MODEL,
    val warmthLevel: Float = 0.78f,
    val ttsEnabled: Boolean = false,
    val lastConnectionVerified: Boolean = false
) {
    val hasApiKey: Boolean get() = apiKey.isNotBlank()
}

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val API_KEY = stringPreferencesKey("gemini_api_key")
        val SELECTED_MODEL = stringPreferencesKey("selected_gemini_model")
        val WARMTH_LEVEL = floatPreferencesKey("warmth_level")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val CONNECTION_VERIFIED = booleanPreferencesKey("connection_verified")
    }

    val settingsFlow: Flow<YesminSettings> = context.yesminSettingsDataStore.data.map { prefs ->
        YesminSettings(
            apiKey = prefs[Keys.API_KEY] ?: "",
            selectedModel = prefs[Keys.SELECTED_MODEL] ?: GeminiModels.DEFAULT_MODEL,
            warmthLevel = prefs[Keys.WARMTH_LEVEL] ?: 0.78f,
            ttsEnabled = prefs[Keys.TTS_ENABLED] ?: false,
            lastConnectionVerified = prefs[Keys.CONNECTION_VERIFIED] ?: false
        )
    }

    suspend fun saveApiKey(apiKey: String) {
        context.yesminSettingsDataStore.edit { prefs ->
            prefs[Keys.API_KEY] = apiKey.trim()
            prefs[Keys.CONNECTION_VERIFIED] = false
        }
    }

    suspend fun saveSelectedModel(model: String) {
        context.yesminSettingsDataStore.edit { prefs ->
            prefs[Keys.SELECTED_MODEL] = model
        }
    }

    suspend fun saveWarmthLevel(warmth: Float) {
        context.yesminSettingsDataStore.edit { prefs ->
            prefs[Keys.WARMTH_LEVEL] = warmth.coerceIn(0f, 1f)
        }
    }

    suspend fun setTtsEnabled(enabled: Boolean) {
        context.yesminSettingsDataStore.edit { prefs ->
            prefs[Keys.TTS_ENABLED] = enabled
        }
    }

    suspend fun setConnectionVerified(verified: Boolean) {
        context.yesminSettingsDataStore.edit { prefs ->
            prefs[Keys.CONNECTION_VERIFIED] = verified
        }
    }
}
