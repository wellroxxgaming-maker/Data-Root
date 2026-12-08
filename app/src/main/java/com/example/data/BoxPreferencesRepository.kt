package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.FocusRingStyle
import com.example.model.TargetDensity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.boxControlDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "box_control_prefs"
)

data class BoxUserPreferences(
  val language: AppLanguage = AppLanguage.MALAYALAM,
  val focusRingStyle: FocusRingStyle = FocusRingStyle.CYAN,
  val targetDensity: TargetDensity = TargetDensity.LARGE_TV_BOX,
  val hapticEnabled: Boolean = true,
  val soundEnabled: Boolean = true,
  val screenDimmer: Float = 0f,
  val favoritePackages: Set<String> = emptySet(),
)

class BoxPreferencesRepository(private val context: Context) {

  private object Keys {
    val LANGUAGE = stringPreferencesKey("language")
    val FOCUS_RING = stringPreferencesKey("focus_ring")
    val TARGET_DENSITY = stringPreferencesKey("target_density")
    val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val SCREEN_DIMMER = floatPreferencesKey("screen_dimmer")
    val FAVORITE_PACKAGES = stringSetPreferencesKey("favorite_packages")
  }

  val preferencesFlow: Flow<BoxUserPreferences> =
    context.boxControlDataStore.data.map { prefs ->
      BoxUserPreferences(
        language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
          ?: AppLanguage.MALAYALAM,
        focusRingStyle =
          prefs[Keys.FOCUS_RING]?.let { runCatching { FocusRingStyle.valueOf(it) }.getOrNull() }
            ?: FocusRingStyle.CYAN,
        targetDensity =
          prefs[Keys.TARGET_DENSITY]?.let { runCatching { TargetDensity.valueOf(it) }.getOrNull() }
            ?: TargetDensity.LARGE_TV_BOX,
        hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
        soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
        screenDimmer = (prefs[Keys.SCREEN_DIMMER] ?: 0f).coerceIn(0f, 0.7f),
        favoritePackages = prefs[Keys.FAVORITE_PACKAGES] ?: emptySet(),
      )
    }

  suspend fun setLanguage(language: AppLanguage) {
    context.boxControlDataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun setFocusRingStyle(style: FocusRingStyle) {
    context.boxControlDataStore.edit { it[Keys.FOCUS_RING] = style.name }
  }

  suspend fun setTargetDensity(density: TargetDensity) {
    context.boxControlDataStore.edit { it[Keys.TARGET_DENSITY] = density.name }
  }

  suspend fun setHapticEnabled(enabled: Boolean) {
    context.boxControlDataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
  }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.boxControlDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
  }

  suspend fun setScreenDimmer(level: Float) {
    context.boxControlDataStore.edit { it[Keys.SCREEN_DIMMER] = level.coerceIn(0f, 0.7f) }
  }

  suspend fun toggleFavoritePackage(packageName: String) {
    context.boxControlDataStore.edit { prefs ->
      val current = prefs[Keys.FAVORITE_PACKAGES] ?: emptySet()
      prefs[Keys.FAVORITE_PACKAGES] =
        if (packageName in current) current - packageName else current + packageName
    }
  }
}
