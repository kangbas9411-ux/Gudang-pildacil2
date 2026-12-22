package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesDataStore
import com.example.data.SpeechRepository
import com.example.model.MuqaddimahStyle
import com.example.model.SambutanConfig
import com.example.model.Speech
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SpeechUiState(
  val isLoading: Boolean = true,
  val allSpeeches: List<Speech> = emptyList(),
  val filteredSpeeches: List<Speech> = emptyList(),
  val categories: List<String> = emptyList(),
  val selectedCategory: String = CATEGORY_ALL,
  val selectedLevel: String = LEVEL_ALL,
  val searchQuery: String = "",
  val userPreferences: UserPreferences = UserPreferences(),
  val errorMessage: String? = null,
) {
  companion object {
    const val CATEGORY_ALL = "Semua"
    const val LEVEL_ALL = "Semua Tingkat"
  }
}

class SpeechViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = SpeechRepository(application.applicationContext)
  private val preferencesStore = PreferencesDataStore(application.applicationContext)

  private val allSpeeches = MutableStateFlow<List<Speech>>(emptyList())
  private val isLoading = MutableStateFlow(true)
  private val errorMessage = MutableStateFlow<String?>(null)
  private val searchQuery = MutableStateFlow("")
  private val selectedCategory = MutableStateFlow(SpeechUiState.CATEGORY_ALL)
  private val selectedLevel = MutableStateFlow(SpeechUiState.LEVEL_ALL)

  val uiState: StateFlow<SpeechUiState> = combine(
    isLoading,
    allSpeeches,
    searchQuery,
    selectedCategory,
    selectedLevel,
    preferencesStore.userPreferencesFlow,
    errorMessage,
  ) { values ->
    val loading = values[0] as Boolean
    @Suppress("UNCHECKED_CAST")
    val speeches = values[1] as List<Speech>
    val query = values[2] as String
    val category = values[3] as String
    val level = values[4] as String
    val prefs = values[5] as UserPreferences
    val error = values[6] as String?

    val trimmedQuery = query.trim().lowercase()
    val filtered = speeches.filter { speech ->
      val matchesCategory = category == SpeechUiState.CATEGORY_ALL || speech.category == category
      val matchesLevel = level == SpeechUiState.LEVEL_ALL || speech.level == level
      val matchesQuery = trimmedQuery.isEmpty() ||
        speech.title.lowercase().contains(trimmedQuery) ||
        speech.category.lowercase().contains(trimmedQuery) ||
        speech.number.toString() == trimmedQuery ||
        speech.dalilTranslation.lowercase().contains(trimmedQuery) ||
        speech.paragraphs.any { it.lowercase().contains(trimmedQuery) }
      matchesCategory && matchesLevel && matchesQuery
    }

    val categories = listOf(SpeechUiState.CATEGORY_ALL) + speeches.map { it.category }.distinct()

    SpeechUiState(
      isLoading = loading,
      allSpeeches = speeches,
      filteredSpeeches = filtered,
      categories = categories,
      selectedCategory = category,
      selectedLevel = level,
      searchQuery = query,
      userPreferences = prefs,
      errorMessage = error,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = SpeechUiState(),
  )

  init {
    loadData()
  }

  private fun loadData() {
    viewModelScope.launch {
      try {
        val loaded = repository.loadSpeeches()
        allSpeeches.value = loaded
        isLoading.value = false
      } catch (e: Exception) {
        errorMessage.value = "Gagal memuat daftar pidato: ${e.localizedMessage}"
        isLoading.value = false
      }
    }
  }

  fun onSearchQueryChange(query: String) {
    searchQuery.value = query
  }

  fun onCategorySelected(category: String) {
    selectedCategory.value = category
  }

  fun onLevelSelected(level: String) {
    selectedLevel.value = level
  }

  fun toggleFavorite(speechId: Int) {
    viewModelScope.launch { preferencesStore.toggleFavorite(speechId) }
  }

  fun togglePracticed(speechId: Int) {
    viewModelScope.launch { preferencesStore.togglePracticed(speechId) }
  }

  fun markAsLastRead(speechId: Int) {
    viewModelScope.launch { preferencesStore.setLastRead(speechId) }
  }

  fun updateFontSize(sizeSp: Float) {
    viewModelScope.launch { preferencesStore.setFontSize(sizeSp) }
  }

  fun setShowArabic(show: Boolean) {
    viewModelScope.launch { preferencesStore.setShowArabic(show) }
  }

  fun setShowStageCues(show: Boolean) {
    viewModelScope.launch { preferencesStore.setShowStageCues(show) }
  }

  fun updateSambutanConfig(config: SambutanConfig) {
    viewModelScope.launch { preferencesStore.updateSambutanConfig(config) }
  }

  fun setMuqaddimahStyle(style: MuqaddimahStyle) {
    val current = uiState.value.userPreferences.sambutanConfig
    updateSambutanConfig(current.copy(muqaddimahStyle = style))
  }

  fun findSpeechById(speechId: Int): Speech? =
    uiState.value.allSpeeches.firstOrNull { it.id == speechId }
}
