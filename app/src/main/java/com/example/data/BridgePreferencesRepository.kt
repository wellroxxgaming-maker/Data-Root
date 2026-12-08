package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.UiLayoutPreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bridgeDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "tv_copy_bridge_prefs"
)

data class BridgeUserPrefs(
  val language: AppLanguage = AppLanguage.MALAYALAM,
  val uiLayoutPreference: UiLayoutPreference = UiLayoutPreference.AUTO,
  val autoCopyOnReceive: Boolean = true,
  val lastPeerHost: String = "",
  val lastPeerPort: Int = 8765,
)

class BridgePreferencesRepository(private val context: Context) {

  private object Keys {
    val LANGUAGE = stringPreferencesKey("language")
    val UI_LAYOUT = stringPreferencesKey("ui_layout")
    val AUTO_COPY = booleanPreferencesKey("auto_copy")
    val LAST_PEER_HOST = stringPreferencesKey("last_peer_host")
    val LAST_PEER_PORT = intPreferencesKey("last_peer_port")
  }

  val prefsFlow: Flow<BridgeUserPrefs> =
    context.bridgeDataStore.data.map { prefs ->
      BridgeUserPrefs(
        language =
          prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
            ?: AppLanguage.MALAYALAM,
        uiLayoutPreference =
          prefs[Keys.UI_LAYOUT]?.let { runCatching { UiLayoutPreference.valueOf(it) }.getOrNull() }
            ?: UiLayoutPreference.AUTO,
        autoCopyOnReceive = prefs[Keys.AUTO_COPY] ?: true,
        lastPeerHost = prefs[Keys.LAST_PEER_HOST] ?: "",
        lastPeerPort = prefs[Keys.LAST_PEER_PORT] ?: 8765,
      )
    }

  suspend fun setLanguage(language: AppLanguage) {
    context.bridgeDataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun setUiLayoutPreference(preference: UiLayoutPreference) {
    context.bridgeDataStore.edit { it[Keys.UI_LAYOUT] = preference.name }
  }

  suspend fun setAutoCopyOnReceive(enabled: Boolean) {
    context.bridgeDataStore.edit { it[Keys.AUTO_COPY] = enabled }
  }

  suspend fun saveLastPeer(host: String, port: Int) {
    context.bridgeDataStore.edit {
      it[Keys.LAST_PEER_HOST] = host
      it[Keys.LAST_PEER_PORT] = port
    }
  }
}
