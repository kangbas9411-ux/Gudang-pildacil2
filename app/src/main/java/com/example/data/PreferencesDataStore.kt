package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.MuqaddimahStyle
import com.example.model.SambutanConfig
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pidato_anak_prefs")

class PreferencesDataStore(private val context: Context) {

  private object Keys {
    val SPEAKER_NAME = stringPreferencesKey("speaker_name")
    val KIAI_NAME = stringPreferencesKey("kiai_name")
    val EVENT_NAME = stringPreferencesKey("event_name")
    val INCLUDE_USTAZ = booleanPreferencesKey("include_ustaz")
    val INCLUDE_JURI = booleanPreferencesKey("include_juri")
    val INCLUDE_HADIRIN = booleanPreferencesKey("include_hadirin")
    val INCLUDE_TEMAN = booleanPreferencesKey("include_teman")
    val MUQADDIMAH_STYLE = stringPreferencesKey("muqaddimah_style")
    val FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
    val PRACTICED_IDS = stringSetPreferencesKey("practiced_ids")
    val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
    val SHOW_ARABIC = booleanPreferencesKey("show_arabic")
    val SHOW_STAGE_CUES = booleanPreferencesKey("show_stage_cues")
    val LAST_READ_ID = intPreferencesKey("last_read_id")
  }

  val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
    val styleName = prefs[Keys.MUQADDIMAH_STYLE] ?: MuqaddimahStyle.LENGKAP.name
    val style = MuqaddimahStyle.entries.firstOrNull { it.name == styleName } ?: MuqaddimahStyle.LENGKAP

    UserPreferences(
      sambutanConfig = SambutanConfig(
        speakerName = prefs[Keys.SPEAKER_NAME] ?: "",
        kiaiName = prefs[Keys.KIAI_NAME] ?: "Bapak Kiai Fulan",
        eventName = prefs[Keys.EVENT_NAME] ?: "",
        includeUstaz = prefs[Keys.INCLUDE_USTAZ] ?: true,
        includeJuri = prefs[Keys.INCLUDE_JURI] ?: true,
        includeHadirin = prefs[Keys.INCLUDE_HADIRIN] ?: true,
        includeTeman = prefs[Keys.INCLUDE_TEMAN] ?: true,
        muqaddimahStyle = style,
      ),
      favoriteIds = (prefs[Keys.FAVORITE_IDS] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet(),
      practicedIds = (prefs[Keys.PRACTICED_IDS] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet(),
      fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 17f).coerceIn(14f, 24f),
      showArabic = prefs[Keys.SHOW_ARABIC] ?: true,
      showStageCues = prefs[Keys.SHOW_STAGE_CUES] ?: true,
      lastReadId = prefs[Keys.LAST_READ_ID],
    )
  }

  suspend fun updateSambutanConfig(config: SambutanConfig) {
    context.dataStore.edit { prefs ->
      prefs[Keys.SPEAKER_NAME] = config.speakerName
      prefs[Keys.KIAI_NAME] = config.kiaiName
      prefs[Keys.EVENT_NAME] = config.eventName
      prefs[Keys.INCLUDE_USTAZ] = config.includeUstaz
      prefs[Keys.INCLUDE_JURI] = config.includeJuri
      prefs[Keys.INCLUDE_HADIRIN] = config.includeHadirin
      prefs[Keys.INCLUDE_TEMAN] = config.includeTeman
      prefs[Keys.MUQADDIMAH_STYLE] = config.muqaddimahStyle.name
    }
  }

  suspend fun toggleFavorite(speechId: Int) {
    context.dataStore.edit { prefs ->
      val current = (prefs[Keys.FAVORITE_IDS] ?: emptySet()).toMutableSet()
      val key = speechId.toString()
      if (current.contains(key)) current.remove(key) else current.add(key)
      prefs[Keys.FAVORITE_IDS] = current
    }
  }

  suspend fun togglePracticed(speechId: Int) {
    context.dataStore.edit { prefs ->
      val current = (prefs[Keys.PRACTICED_IDS] ?: emptySet()).toMutableSet()
      val key = speechId.toString()
      if (current.contains(key)) current.remove(key) else current.add(key)
      prefs[Keys.PRACTICED_IDS] = current
    }
  }

  suspend fun setFontSize(sizeSp: Float) {
    context.dataStore.edit { prefs ->
      prefs[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(14f, 24f)
    }
  }

  suspend fun setShowArabic(show: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.SHOW_ARABIC] = show
    }
  }

  suspend fun setShowStageCues(show: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.SHOW_STAGE_CUES] = show
    }
  }

  suspend fun setLastRead(speechId: Int) {
    context.dataStore.edit { prefs ->
      prefs[Keys.LAST_READ_ID] = speechId
    }
  }
}
