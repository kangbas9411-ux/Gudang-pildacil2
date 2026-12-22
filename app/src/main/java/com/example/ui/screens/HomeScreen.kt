package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CartoonHeroTopBar
import com.example.ui.components.SpeechCard
import com.example.viewmodel.SpeechUiState

@Composable
fun HomeScreen(
  uiState: SpeechUiState,
  onSearchQueryChange: (String) -> Unit,
  onCategorySelected: (String) -> Unit,
  onLevelSelected: (String) -> Unit,
  onSpeechClick: (Int) -> Unit,
  onToggleFavorite: (Int) -> Unit,
  modifier: Modifier = Modifier,
  selectedSpeechId: Int? = null,
  isSplitPane: Boolean = false,
) {
  val levels = listOf(SpeechUiState.LEVEL_ALL, "Pemula", "Menengah", "Lomba Pildacil")

  BoxWithConstraints(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    if (uiState.isLoading) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          CircularProgressIndicator()
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Memuat 500 pidato anak Islami…",
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }
      return@BoxWithConstraints
    }

    val useGrid = !isSplitPane && maxWidth >= 600.dp

    if (useGrid) {
      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 300.dp),
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 1120.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          CartoonHeroTopBar(
            totalSpeeches = uiState.allSpeeches.size,
            practicedCount = uiState.userPreferences.practicedIds.size,
            favoriteCount = uiState.userPreferences.favoriteIds.size,
            lastReadId = uiState.userPreferences.lastReadId,
            onOpenLastRead = onSpeechClick,
          )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
          SearchField(
            query = uiState.searchQuery,
            onQueryChange = onSearchQueryChange,
          )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
          FilterChipsSection(
            uiState = uiState,
            levels = levels,
            onCategorySelected = onCategorySelected,
            onLevelSelected = onLevelSelected,
            horizontalContentPadding = 0.dp,
          )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
          SpeechListHeader(
            shownCount = uiState.filteredSpeeches.size,
            totalCount = uiState.allSpeeches.size,
          )
        }

        if (uiState.filteredSpeeches.isEmpty()) {
          item(span = { GridItemSpan(maxLineSpan) }) {
            EmptySearchState(
              totalCount = uiState.allSpeeches.size,
              onReset = {
                onSearchQueryChange("")
                onCategorySelected(SpeechUiState.CATEGORY_ALL)
                onLevelSelected(SpeechUiState.LEVEL_ALL)
              },
            )
          }
        } else {
          items(
            items = uiState.filteredSpeeches,
            key = { it.id },
          ) { speech ->
            SpeechCard(
              speech = speech,
              isFavorite = uiState.userPreferences.favoriteIds.contains(speech.id),
              isPracticed = uiState.userPreferences.practicedIds.contains(speech.id),
              isSelected = selectedSpeechId == speech.id,
              onClick = { onSpeechClick(speech.id) },
              onToggleFavorite = { onToggleFavorite(speech.id) },
            )
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 760.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        item {
          CartoonHeroTopBar(
            totalSpeeches = uiState.allSpeeches.size,
            practicedCount = uiState.userPreferences.practicedIds.size,
            favoriteCount = uiState.userPreferences.favoriteIds.size,
            lastReadId = uiState.userPreferences.lastReadId,
            onOpenLastRead = onSpeechClick,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
          )
        }

        item {
          SearchField(
            query = uiState.searchQuery,
            onQueryChange = onSearchQueryChange,
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }

        item {
          FilterChipsSection(
            uiState = uiState,
            levels = levels,
            onCategorySelected = onCategorySelected,
            onLevelSelected = onLevelSelected,
            horizontalContentPadding = 16.dp,
          )
        }

        item {
          SpeechListHeader(
            shownCount = uiState.filteredSpeeches.size,
            totalCount = uiState.allSpeeches.size,
            modifier = Modifier.padding(horizontal = 20.dp),
          )
        }

        if (uiState.filteredSpeeches.isEmpty()) {
          item {
            EmptySearchState(
              totalCount = uiState.allSpeeches.size,
              onReset = {
                onSearchQueryChange("")
                onCategorySelected(SpeechUiState.CATEGORY_ALL)
                onLevelSelected(SpeechUiState.LEVEL_ALL)
              },
            )
          }
        } else {
          items(
            items = uiState.filteredSpeeches,
            key = { it.id },
          ) { speech ->
            SpeechCard(
              speech = speech,
              isFavorite = uiState.userPreferences.favoriteIds.contains(speech.id),
              isPracticed = uiState.userPreferences.practicedIds.contains(speech.id),
              isSelected = selectedSpeechId == speech.id,
              onClick = { onSpeechClick(speech.id) },
              onToggleFavorite = { onToggleFavorite(speech.id) },
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SearchField(
  query: String,
  onQueryChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    placeholder = { Text(stringResource(R.string.search_hint)) },
    leadingIcon = {
      Icon(
        imageVector = Icons.Rounded.Search,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    trailingIcon = {
      if (query.isNotEmpty()) {
        IconButton(onClick = { onQueryChange("") }) {
          Icon(
            imageVector = Icons.Rounded.Clear,
            contentDescription = "Hapus pencarian",
          )
        }
      }
    },
    singleLine = true,
    shape = RoundedCornerShape(18.dp),
    colors = OutlinedTextFieldDefaults.colors(
      focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.96f),
      unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
    ),
    modifier = modifier
      .fillMaxWidth()
      .testTag("search_input"),
  )
}

@Composable
private fun FilterChipsSection(
  uiState: SpeechUiState,
  levels: List<String>,
  onCategorySelected: (String) -> Unit,
  onLevelSelected: (String) -> Unit,
  horizontalContentPadding: androidx.compose.ui.unit.Dp,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    LazyRow(
      contentPadding = PaddingValues(horizontal = horizontalContentPadding),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(uiState.categories) { category ->
        val selected = uiState.selectedCategory == category
        val label = if (category == SpeechUiState.CATEGORY_ALL) {
          "Semua (${uiState.allSpeeches.size})"
        } else {
          category
        }
        FilterChip(
          selected = selected,
          onClick = { onCategorySelected(category) },
          label = { Text(label) },
          colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.9f),
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
          ),
        )
      }
    }

    LazyRow(
      contentPadding = PaddingValues(horizontal = horizontalContentPadding),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(levels) { level ->
        val selected = uiState.selectedLevel == level
        FilterChip(
          selected = selected,
          onClick = { onLevelSelected(level) },
          label = { Text(level) },
          colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.9f),
            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
          ),
        )
      }
    }
  }
}

@Composable
private fun SpeechListHeader(
  shownCount: Int,
  totalCount: Int,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = "Daftar Pidato",
      style = MaterialTheme.typography.titleMedium,
    )
    Text(
      text = "Menampilkan $shownCount dari $totalCount",
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun EmptySearchState(
  totalCount: Int,
  onReset: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(
      imageVector = Icons.Rounded.SearchOff,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(56.dp),
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = "Tidak ada pidato yang cocok",
      style = MaterialTheme.typography.titleMedium,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = "Coba ubah kata kunci pencarian atau pilih kategori lain.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(14.dp))
    Button(onClick = onReset) {
      Text("Tampilkan Semua $totalCount Pidato")
    }
  }
}
