package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppThemePalette
import com.example.data.model.FreeFireVersion
import com.example.data.model.InterfacePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sensi_prefs")

data class StoredUserSettings(
    val isLoaded: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val freeFireVersion: FreeFireVersion = FreeFireVersion.ORIGINAL,
    val themePalette: AppThemePalette = AppThemePalette.CARMESIM_GAMER,
    val interfacePreferences: InterfacePreferences = InterfacePreferences()
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val FREE_FIRE_VERSION = stringPreferencesKey("free_fire_version")
        val THEME_PALETTE = stringPreferencesKey("theme_palette")
        val NEON_EFFECTS = booleanPreferencesKey("neon_effects_enabled")
        val COMPACT_MODE = booleanPreferencesKey("compact_mode_enabled")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback_enabled")
    }

    val userSettings: Flow<StoredUserSettings> = context.dataStore.data.map { prefs ->
        StoredUserSettings(
            isLoaded = true,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            freeFireVersion = FreeFireVersion.fromStored(prefs[Keys.FREE_FIRE_VERSION]),
            themePalette = AppThemePalette.fromStored(prefs[Keys.THEME_PALETTE]),
            interfacePreferences = InterfacePreferences(
                neonEffectsEnabled = prefs[Keys.NEON_EFFECTS] ?: true,
                compactModeEnabled = prefs[Keys.COMPACT_MODE] ?: false,
                hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK] ?: true
            )
        )
    }

    suspend fun completeOnboarding(version: FreeFireVersion) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FREE_FIRE_VERSION] = version.name
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun setFreeFireVersion(version: FreeFireVersion) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FREE_FIRE_VERSION] = version.name
        }
    }

    suspend fun setThemePalette(palette: AppThemePalette) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_PALETTE] = palette.name
        }
    }

    suspend fun setNeonEffectsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NEON_EFFECTS] = enabled
        }
    }

    suspend fun setCompactModeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.COMPACT_MODE] = enabled
        }
    }

    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAPTIC_FEEDBACK] = enabled
        }
    }
}
