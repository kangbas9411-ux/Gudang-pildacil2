package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.MuqaddimahStyle
import com.example.model.SambutanConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SambutanEditorBottomSheet(
  initialConfig: SambutanConfig,
  onSave: (SambutanConfig) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var speakerName by remember(initialConfig) { mutableStateOf(initialConfig.speakerName) }
  var kiaiName by remember(initialConfig) { mutableStateOf(initialConfig.kiaiName) }
  var eventName by remember(initialConfig) { mutableStateOf(initialConfig.eventName) }
  var includeUstaz by remember(initialConfig) { mutableStateOf(initialConfig.includeUstaz) }
  var includeJuri by remember(initialConfig) { mutableStateOf(initialConfig.includeJuri) }
  var includeHadirin by remember(initialConfig) { mutableStateOf(initialConfig.includeHadirin) }
  var includeTeman by remember(initialConfig) { mutableStateOf(initialConfig.includeTeman) }
  var muqaddimahStyle by remember(initialConfig) { mutableStateOf(initialConfig.muqaddimahStyle) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Sesuaikan Pembukaan & Sambutan",
        style = MaterialTheme.typography.headlineSmall,
      )
      Text(
        text = "Pengaturan ini otomatis diterapkan ke seluruh 500 naskah pidato.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Text(
        text = "Pilih Gaya Muqaddimah",
        style = MaterialTheme.typography.titleSmall,
      )
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        MuqaddimahStyle.entries.forEach { style ->
          FilterChip(
            selected = muqaddimahStyle == style,
            onClick = { muqaddimahStyle = style },
            label = { Text("${style.label} — ${style.subtitle}") },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      OutlinedTextField(
        value = kiaiName,
        onValueChange = { kiaiName = it },
        label = { Text("Nama Al-Mukarrom Kiai / Ustaz") },
        placeholder = { Text("Contoh: Bapak Kiai Haji Ahmad") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("input_kiai_name"),
      )

      OutlinedTextField(
        value = speakerName,
        onValueChange = { speakerName = it },
        label = { Text("Nama Anak / Pembicara (Opsional)") },
        placeholder = { Text("Contoh: Muhammad Fatih") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("input_speaker_name"),
      )

      OutlinedTextField(
        value = eventName,
        onValueChange = { eventName = it },
        label = { Text("Nama Acara (Opsional)") },
        placeholder = { Text("Contoh: Lomba Pildacil / Pengajian") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("input_event_name"),
      )

      HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

      Text(
        text = "Sambutan Hadirin yang Ditampilkan",
        style = MaterialTheme.typography.titleSmall,
      )

      AudienceToggleRow(
        title = "Al-Mukarrom Kiai / Ustaz & Ulama",
        checked = includeUstaz,
        onCheckedChange = { includeUstaz = it },
      )
      AudienceToggleRow(
        title = "Dewan Juri, Kepala Sekolah & Guru",
        checked = includeJuri,
        onCheckedChange = { includeJuri = it },
      )
      AudienceToggleRow(
        title = "Bapak-bapak, Ibu-ibu & Hadirin",
        checked = includeHadirin,
        onCheckedChange = { includeHadirin = it },
      )
      AudienceToggleRow(
        title = "Teman-teman & Adik-adik",
        checked = includeTeman,
        onCheckedChange = { includeTeman = it },
      )

      Spacer(modifier = Modifier.height(6.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        TextButton(onClick = onDismiss) {
          Text("Batal")
        }
        Button(
          onClick = {
            onSave(
              SambutanConfig(
                speakerName = speakerName,
                kiaiName = kiaiName.ifBlank { "Bapak Kiai Fulan" },
                eventName = eventName,
                includeUstaz = includeUstaz,
                includeJuri = includeJuri,
                includeHadirin = includeHadirin,
                includeTeman = includeTeman,
                muqaddimahStyle = muqaddimahStyle,
              )
            )
            onDismiss()
          },
          modifier = Modifier.testTag("save_sambutan_button"),
        ) {
          Text("Simpan Pengaturan")
        }
      }
    }
  }
}

@Composable
fun AudienceToggleRow(
  title: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.bodyMedium,
      modifier = Modifier
        .weight(1f)
        .padding(end = 12.dp),
    )
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
    )
  }
}
