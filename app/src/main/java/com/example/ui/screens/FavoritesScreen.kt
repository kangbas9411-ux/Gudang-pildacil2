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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.CartoonSectionTopBar
import com.example.ui.components.SpeechCard
import com.example.viewmodel.SpeechUiState

@Composable
fun FavoritesScreen(
  uiState: SpeechUiState,
  onSpeechClick: (Int) -> Unit,
  onToggleFavorite: (Int) -> Unit,
  modifier: Modifier = Modifier,
  selectedSpeechId: Int? = null,
  isSplitPane: Boolean = false,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  val favoriteSpeeches = uiState.allSpeeches.filter { uiState.userPreferences.favoriteIds.contains(it.id) }
  val practicedSpeeches = uiState.allSpeeches.filter { uiState.userPreferences.practicedIds.contains(it.id) }
  val displayed = if (selectedTab == 0) favoriteSpeeches else practicedSpeeches
  val total = uiState.allSpeeches.size.coerceAtLeast(1)
  val progress = practicedSpeeches.size.toFloat() / total.toFloat()

  Column(modifier = modifier.fillMaxSize()) {
    CartoonSectionTopBar(
      title = "Favorit & Progres Latihan",
      subtitle = "Kelola naskah pilihan & pantau hafalan (${uiState.allSpeeches.size} pidato)",
      roundedBottom = true,
    )

    BoxWithConstraints(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      contentAlignment = Alignment.TopCenter,
    ) {
      val useGrid = !isSplitPane && maxWidth >= 600.dp

      if (useGrid) {
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 300.dp),
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 1120.dp),
          contentPadding = PaddingValues(16.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item(span = { GridItemSpan(maxLineSpan) }) {
            ProgressSummaryCard(
              practicedCount = practicedSpeeches.size,
              totalCount = uiState.allSpeeches.size,
              progress = progress,
            )
          }

          item(span = { GridItemSpan(maxLineSpan) }) {
            FavoritesTabSelector(
              selectedTab = selectedTab,
              favoriteCount = favoriteSpeeches.size,
              practicedCount = practicedSpeeches.size,
              onSelectTab = { selectedTab = it },
            )
          }

          if (displayed.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
              EmptyFavoritesState(selectedTab = selectedTab)
            }
          } else {
            items(displayed, key = { it.id }) { speech ->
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
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            ProgressSummaryCard(
              practicedCount = practicedSpeeches.size,
              totalCount = uiState.allSpeeches.size,
              progress = progress,
            )
          }

          item {
            FavoritesTabSelector(
              selectedTab = selectedTab,
              favoriteCount = favoriteSpeeches.size,
              practicedCount = practicedSpeeches.size,
              onSelectTab = { selectedTab = it },
            )
          }

          if (displayed.isEmpty()) {
            item {
              EmptyFavoritesState(selectedTab = selectedTab)
            }
          } else {
            items(displayed, key = { it.id }) { speech ->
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
      }
    }
  }
}

@Composable
private fun ProgressSummaryCard(
  practicedCount: Int,
  totalCount: Int,
  progress: Float,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
    ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Progres Latihan Pidato",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "$practicedCount / $totalCount",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Tandai pidato yang sudah dihafal atau dipraktikkan agar anak semakin semangat.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun FavoritesTabSelector(
  selectedTab: Int,
  favoriteCount: Int,
  practicedCount: Int,
  onSelectTab: (Int) -> Unit,
) {
  SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
    SegmentedButton(
      selected = selectedTab == 0,
      onClick = { onSelectTab(0) },
      shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
    ) {
      Text("Favorit ($favoriteCount)")
    }
    SegmentedButton(
      selected = selectedTab == 1,
      onClick = { onSelectTab(1) },
      shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
    ) {
      Text("Terlatih ($practicedCount)")
    }
  }
}

@Composable
private fun EmptyFavoritesState(selectedTab: Int) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(
      imageVector = Icons.Outlined.Bookmarks,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(56.dp),
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = if (selectedTab == 0) "Belum ada pidato favorit" else "Belum ada pidato yang ditandai terlatih",
      style = MaterialTheme.typography.titleMedium,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = if (selectedTab == 0) {
        "Ketuk ikon hati pada naskah pidato untuk menyimpannya ke daftar favorit."
      } else {
        "Buka naskah pidato lalu pilih \"Tandai Sudah Dilatih\" di bagian bawah."
      },
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
  }
}
