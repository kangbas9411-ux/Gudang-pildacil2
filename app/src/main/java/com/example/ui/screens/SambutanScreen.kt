package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MuqaddimahStyle
import com.example.model.SambutanConfig
import com.example.ui.components.AudienceToggleRow
import com.example.ui.components.CartoonSectionTopBar
import com.example.ui.theme.AmiriFontFamily
import kotlinx.coroutines.launch

@Composable
fun SambutanScreen(
  config: SambutanConfig,
  onSaveConfig: (SambutanConfig) -> Unit,
  modifier: Modifier = Modifier,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var speakerName by remember(config) { mutableStateOf(config.speakerName) }
  var kiaiName by remember(config) { mutableStateOf(config.kiaiName) }
  var eventName by remember(config) { mutableStateOf(config.eventName) }
  var includeUstaz by remember(config) { mutableStateOf(config.includeUstaz) }
  var includeJuri by remember(config) { mutableStateOf(config.includeJuri) }
  var includeHadirin by remember(config) { mutableStateOf(config.includeHadirin) }
  var includeTeman by remember(config) { mutableStateOf(config.includeTeman) }
  var muqaddimahStyle by remember(config) { mutableStateOf(config.muqaddimahStyle) }

  val draftConfig = SambutanConfig(
    speakerName = speakerName,
    kiaiName = kiaiName.ifBlank { "Bapak Kiai Fulan" },
    eventName = eventName,
    includeUstaz = includeUstaz,
    includeJuri = includeJuri,
    includeHadirin = includeHadirin,
    includeTeman = includeTeman,
    muqaddimahStyle = muqaddimahStyle,
  )

  fun resetAll() {
    val reset = SambutanConfig()
    speakerName = reset.speakerName
    kiaiName = reset.kiaiName
    eventName = reset.eventName
    includeUstaz = reset.includeUstaz
    includeJuri = reset.includeJuri
    includeHadirin = reset.includeHadirin
    includeTeman = reset.includeTeman
    muqaddimahStyle = reset.muqaddimahStyle
    onSaveConfig(reset)
    scope.launch { snackbarHostState.showSnackbar("Sambutan dikembalikan ke setelan awal.") }
  }

  fun saveAll() {
    onSaveConfig(draftConfig)
    scope.launch { snackbarHostState.showSnackbar("Sambutan disimpan untuk semua 500 pidato!") }
  }

  Column(modifier = modifier.fillMaxSize()) {
    CartoonSectionTopBar(
      title = "Pembukaan & Sambutan Hadirin",
      subtitle = "Otomatis diterapkan ke seluruh 500 naskah pidato",
      roundedBottom = true,
    )

    BoxWithConstraints(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      contentAlignment = Alignment.TopCenter,
    ) {
      val isWideDesktop = maxWidth >= 840.dp

      if (isWideDesktop) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 1140.dp)
            .padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Column(
            modifier = Modifier
              .weight(1.05f)
              .fillMaxHeight()
              .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            MuqaddimahStyleCard(
              selected = muqaddimahStyle,
              onSelect = { muqaddimahStyle = it },
            )
            AudienceEditorCard(
              kiaiName = kiaiName,
              onKiaiNameChange = { kiaiName = it },
              speakerName = speakerName,
              onSpeakerNameChange = { speakerName = it },
              eventName = eventName,
              onEventNameChange = { eventName = it },
              includeUstaz = includeUstaz,
              onIncludeUstazChange = { includeUstaz = it },
              includeJuri = includeJuri,
              onIncludeJuriChange = { includeJuri = it },
              includeHadirin = includeHadirin,
              onIncludeHadirinChange = { includeHadirin = it },
              includeTeman = includeTeman,
              onIncludeTemanChange = { includeTeman = it },
              onReset = ::resetAll,
              onSave = ::saveAll,
            )
          }

          Column(
            modifier = Modifier
              .weight(0.95f)
              .fillMaxHeight()
              .verticalScroll(rememberScrollState()),
          ) {
            SambutanPreviewCard(draftConfig = draftConfig)
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          item {
            MuqaddimahStyleCard(
              selected = muqaddimahStyle,
              onSelect = { muqaddimahStyle = it },
            )
          }
          item {
            AudienceEditorCard(
              kiaiName = kiaiName,
              onKiaiNameChange = { kiaiName = it },
              speakerName = speakerName,
              onSpeakerNameChange = { speakerName = it },
              eventName = eventName,
              onEventNameChange = { eventName = it },
              includeUstaz = includeUstaz,
              onIncludeUstazChange = { includeUstaz = it },
              includeJuri = includeJuri,
              onIncludeJuriChange = { includeJuri = it },
              includeHadirin = includeHadirin,
              onIncludeHadirinChange = { includeHadirin = it },
              includeTeman = includeTeman,
              onIncludeTemanChange = { includeTeman = it },
              onReset = ::resetAll,
              onSave = ::saveAll,
            )
          }
          item {
            SambutanPreviewCard(draftConfig = draftConfig)
          }
          item { Spacer(modifier = Modifier.height(12.dp)) }
        }
      }

      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(16.dp),
      )
    }
  }
}

@Composable
private fun MuqaddimahStyleCard(
  selected: MuqaddimahStyle,
  onSelect: (MuqaddimahStyle) -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "1. Gaya Pembukaan (Muqaddimah)",
        style = MaterialTheme.typography.titleMedium,
      )
      MuqaddimahStyle.entries.forEach { style ->
        FilterChip(
          selected = selected == style,
          onClick = { onSelect(style) },
          label = {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
              Text(style.label, fontWeight = FontWeight.SemiBold)
              Text(style.subtitle, style = MaterialTheme.typography.bodySmall)
            }
          },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun AudienceEditorCard(
  kiaiName: String,
  onKiaiNameChange: (String) -> Unit,
  speakerName: String,
  onSpeakerNameChange: (String) -> Unit,
  eventName: String,
  onEventNameChange: (String) -> Unit,
  includeUstaz: Boolean,
  onIncludeUstazChange: (Boolean) -> Unit,
  includeJuri: Boolean,
  onIncludeJuriChange: (Boolean) -> Unit,
  includeHadirin: Boolean,
  onIncludeHadirinChange: (Boolean) -> Unit,
  includeTeman: Boolean,
  onIncludeTemanChange: (Boolean) -> Unit,
  onReset: () -> Unit,
  onSave: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "2. Nama Tokoh & Hadirin",
        style = MaterialTheme.typography.titleMedium,
      )
      OutlinedTextField(
        value = kiaiName,
        onValueChange = onKiaiNameChange,
        label = { Text("Nama Al-Mukarrom Kiai / Ustaz") },
        placeholder = { Text("Bapak Kiai Fulan") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = speakerName,
        onValueChange = onSpeakerNameChange,
        label = { Text("Nama Anak / Pembicara (Opsional)") },
        placeholder = { Text("Contoh: Siti Zahra") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = eventName,
        onValueChange = onEventNameChange,
        label = { Text("Nama Acara (Opsional)") },
        placeholder = { Text("Contoh: Pengajian Anak Sholeh") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      HorizontalDivider()

      Text(
        text = "Kelompok Hadirin yang Disapa:",
        style = MaterialTheme.typography.titleSmall,
      )
      AudienceToggleRow(
        title = "Al-Mukarrom Kiai / Ustaz & Para Ulama",
        checked = includeUstaz,
        onCheckedChange = onIncludeUstazChange,
      )
      AudienceToggleRow(
        title = "Dewan Juri, Kepala Sekolah & Bapak/Ibu Guru",
        checked = includeJuri,
        onCheckedChange = onIncludeJuriChange,
      )
      AudienceToggleRow(
        title = "Bapak-bapak, Ibu-ibu & Hadirin",
        checked = includeHadirin,
        onCheckedChange = onIncludeHadirinChange,
      )
      AudienceToggleRow(
        title = "Teman-teman & Adik-adik Seperjuangan",
        checked = includeTeman,
        onCheckedChange = onIncludeTemanChange,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onReset,
          modifier = Modifier.weight(1f),
        ) {
          Text("Reset")
        }
        Button(
          onClick = onSave,
          modifier = Modifier.weight(1f),
        ) {
          Text("Simpan")
        }
      }
    }
  }
}

@Composable
private fun SambutanPreviewCard(draftConfig: SambutanConfig) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
    ),
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "PRATINJAU PEMBUKAAN & SAMBUTAN",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "Assalamu'alaikum warahmatullahi wabarakatuh.",
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = draftConfig.muqaddimahStyle.arabic,
        style = MaterialTheme.typography.bodyLarge.copy(
          fontFamily = AmiriFontFamily,
          fontSize = 20.sp,
          lineHeight = 36.sp,
        ),
        textAlign = TextAlign.End,
        modifier = Modifier.fillMaxWidth(),
      )
      Text(
        text = draftConfig.muqaddimahStyle.latin,
        style = MaterialTheme.typography.bodyMedium,
        fontStyle = FontStyle.Italic,
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
      draftConfig.buildSambutanLines("Berbakti kepada Kedua Orang Tua").forEach { line ->
        Text(
          text = line,
          style = MaterialTheme.typography.bodyMedium,
        )
      }
    }
  }
}
