package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SpeechRepository
import com.example.model.SambutanConfig
import com.example.model.Speech
import com.example.model.UserPreferences
import com.example.ui.components.CartoonSectionTopBar
import com.example.ui.components.SambutanEditorBottomSheet
import com.example.ui.theme.AmiriFontFamily
import com.example.util.SpeechActions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeechDetailScreen(
  speech: Speech?,
  preferences: UserPreferences,
  onBack: () -> Unit,
  onToggleFavorite: (Int) -> Unit,
  onTogglePracticed: (Int) -> Unit,
  onUpdateFontSize: (Float) -> Unit,
  onSetShowArabic: (Boolean) -> Unit,
  onSetShowStageCues: (Boolean) -> Unit,
  onUpdateSambutan: (SambutanConfig) -> Unit,
  onMarkLastRead: (Int) -> Unit,
  showBackButton: Boolean = true,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var showReaderSettings by remember { mutableStateOf(false) }
  var showSambutanEditor by remember { mutableStateOf(false) }
  var showMuqaddimahMeaning by remember { mutableStateOf(false) }

  var isTimerRunning by remember { mutableStateOf(false) }
  var elapsedSeconds by remember { mutableIntStateOf(0) }
  var showTimerBar by remember { mutableStateOf(false) }

  LaunchedEffect(speech?.id) {
    if (speech != null) {
      onMarkLastRead(speech.id)
    }
  }

  LaunchedEffect(isTimerRunning) {
    while (isTimerRunning) {
      delay(1000L)
      elapsedSeconds += 1
    }
  }

  if (speech == null) {
    Scaffold(
      containerColor = Color.Transparent,
      topBar = {
        CartoonSectionTopBar(
          title = "Pidato Tidak Ditemukan",
          subtitle = "Pilih naskah dari daftar",
          applyStatusBarPadding = showBackButton,
          roundedBottom = false,
          navigationIcon = if (showBackButton) {
            {
              IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Kembali",
                  tint = Color.White,
                )
              }
            }
          } else {
            null
          },
        )
      },
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        Text("Maaf, naskah pidato tidak ditemukan.")
      }
    }
    return
  }

  val isFavorite = preferences.favoriteIds.contains(speech.id)
  val isPracticed = preferences.practicedIds.contains(speech.id)
  val config = preferences.sambutanConfig
  val bodyFontSize = preferences.fontSizeSp.sp
  val bodyLineHeight = (preferences.fontSizeSp * 1.62f).sp

  fun fullText(): String = SpeechRepository.buildFullSpeechText(
    speech = speech,
    config = config,
    includeArabic = preferences.showArabic,
    includeStageCues = preferences.showStageCues,
  )

  fun triggerPrint() {
    val html = SpeechRepository.buildPrintableHtml(
      speech = speech,
      config = config,
      includeArabic = preferences.showArabic,
      includeStageCues = preferences.showStageCues,
    )
    SpeechActions.printSpeech(context, speech, html) { err ->
      scope.launch { snackbarHostState.showSnackbar(err) }
    }
  }

  fun triggerShare() {
    SpeechActions.shareSpeech(context, speech, fullText())
  }

  fun triggerCopy() {
    SpeechActions.copyToClipboard(context, speech.title, fullText())
    scope.launch {
      snackbarHostState.showSnackbar("Naskah Pidato #${speech.number} berhasil disalin!")
    }
  }

  Scaffold(
    containerColor = Color.Transparent,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      topBar = {
        CartoonSectionTopBar(
          title = "Pidato #${speech.number} • ${speech.title}",
          subtitle = "${speech.category} • ${speech.level}",
          applyStatusBarPadding = showBackButton,
          roundedBottom = false,
          navigationIcon = if (showBackButton) {
            {
              IconButton(
                onClick = onBack,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Kembali ke daftar",
                  tint = Color.White,
                )
              }
            }
          } else {
            null
          },
          actions = {
            IconButton(
              onClick = { showTimerBar = !showTimerBar },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = "Timer latihan pidato",
                tint = if (showTimerBar || isTimerRunning) {
                  Color(0xFFFCE9C5)
                } else {
                  Color.White
                },
              )
            }
            IconButton(
              onClick = { showReaderSettings = true },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Rounded.FormatSize,
                contentDescription = "Pengaturan tampilan teks",
                tint = Color.White,
              )
            }
            IconButton(
              onClick = { onToggleFavorite(speech.id) },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("detail_favorite_button"),
            ) {
              Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (isFavorite) "Hapus favorit" else "Tambah ke favorit",
                tint = if (isFavorite) Color(0xFFFFD166) else Color.White,
              )
            }
          },
        )
      },
      bottomBar = {
        // 3-Column Action Bar: 1. Print, 2. Bagikan, 3. Salin
        Surface(
          tonalElevation = 4.dp,
          shadowElevation = 8.dp,
          color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.96f),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .then(if (showBackButton) Modifier.navigationBarsPadding() else Modifier),
            contentAlignment = Alignment.Center,
          ) {
            Column(modifier = Modifier.widthIn(max = 820.dp)) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                BottomActionColumn(
                  number = "1",
                  icon = Icons.Rounded.Print,
                  label = "Print",
                  onClick = { triggerPrint() },
                  modifier = Modifier
                    .weight(1f)
                    .testTag("action_print_button"),
                )
                BottomActionColumn(
                  number = "2",
                  icon = Icons.Rounded.Share,
                  label = "Bagikan",
                  onClick = { triggerShare() },
                  modifier = Modifier
                    .weight(1f)
                    .testTag("action_share_button"),
                )
                BottomActionColumn(
                  number = "3",
                  icon = Icons.Rounded.ContentCopy,
                  label = "Salin",
                  onClick = { triggerCopy() },
                  isPrimary = true,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("action_copy_button"),
                )
              }
            }
          }
        }
      },
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 800.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          AnimatedVisibility(visible = showTimerBar) {
            PracticeTimerCard(
              elapsedSeconds = elapsedSeconds,
              targetMinutes = speech.durationMinutes,
              isRunning = isTimerRunning,
              onToggleRun = { isTimerRunning = !isTimerRunning },
              onReset = {
                isTimerRunning = false
                elapsedSeconds = 0
              },
            )
          }

          // Judul & Info Pidato
          Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(18.dp)) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(99.dp),
                  color = MaterialTheme.colorScheme.primary,
                ) {
                  Text(
                    text = "Pidato #${speech.number}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Surface(
                  shape = RoundedCornerShape(99.dp),
                  color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                  Text(
                    text = speech.level,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Text(
                  text = "~${speech.durationMinutes} menit",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = speech.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          // 1. Pembukaan (Muqaddimah Lengkap)
          SectionCard(
            badge = "1. PEMBUKAAN (MUQADDIMAH)",
            actionLabel = config.muqaddimahStyle.label,
            onActionClick = { showSambutanEditor = true },
          ) {
            Text(
              text = "Assalamu'alaikum warahmatullahi wabarakatuh.",
              style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = bodyFontSize,
                lineHeight = bodyLineHeight,
                fontWeight = FontWeight.Bold,
              ),
              color = MaterialTheme.colorScheme.primary,
            )

            if (preferences.showArabic) {
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = config.muqaddimahStyle.arabic,
                style = MaterialTheme.typography.bodyLarge.copy(
                  fontFamily = AmiriFontFamily,
                  fontSize = (preferences.fontSizeSp + 5f).sp,
                  lineHeight = (preferences.fontSizeSp * 2.15f).sp,
                ),
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
              text = config.muqaddimahStyle.latin,
              style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = bodyFontSize,
                lineHeight = bodyLineHeight,
                fontStyle = FontStyle.Italic,
              ),
              color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
              onClick = { showMuqaddimahMeaning = !showMuqaddimahMeaning },
              contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
            ) {
              Text(if (showMuqaddimahMeaning) "Sembunyikan Arti" else "Lihat Arti Muqaddimah")
            }
            AnimatedVisibility(visible = showMuqaddimahMeaning) {
              Text(
                text = config.muqaddimahStyle.translation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          // 2. Sambutan & Penghormatan Hadirin
          SectionCard(
            badge = "2. SAMBUTAN HADIRIN",
            actionLabel = "Sesuaikan Nama",
            actionIcon = Icons.Rounded.EditNote,
            actionTestTag = "customize_sambutan_button",
            onActionClick = { showSambutanEditor = true },
          ) {
            val sambutanLines = config.buildSambutanLines(speech.title)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              sambutanLines.forEach { line ->
                Text(
                  text = line,
                  style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = bodyFontSize,
                    lineHeight = bodyLineHeight,
                  ),
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          // 3. Isi Pidato & Dalil
          SectionCard(badge = "3. ISI PIDATO") {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
              speech.paragraphs.forEachIndexed { index, raw ->
                val (cue, body) = SpeechRepository.splitStageCue(raw)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  if (preferences.showStageCues && cue != null) {
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                      Text(
                        text = "Ekspresi: $cue",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                      )
                    }
                  }
                  Text(
                    text = body,
                    style = MaterialTheme.typography.bodyLarge.copy(
                      fontSize = bodyFontSize,
                      lineHeight = bodyLineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }

                if (index == 0) {
                  Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(
                      modifier = Modifier.padding(14.dp),
                      verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Text(
                        text = "DALIL PILIHAN",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                      )
                      if (preferences.showArabic) {
                        Text(
                          text = speech.dalilArabic,
                          style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = (preferences.fontSizeSp + 4f).sp,
                            lineHeight = (preferences.fontSizeSp * 2.1f).sp,
                          ),
                          textAlign = TextAlign.End,
                          color = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.fillMaxWidth(),
                        )
                      }
                      Text(
                        text = speech.dalilLatin,
                        style = MaterialTheme.typography.bodyLarge.copy(
                          fontSize = bodyFontSize,
                          lineHeight = bodyLineHeight,
                          fontStyle = FontStyle.Italic,
                        ),
                      )
                      Text(
                        text = speech.dalilTranslation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }
          }

          // 4. Penutup (Khatimah)
          SectionCard(badge = "4. PENUTUP (KHATIMAH)") {
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = speech.closingPantun,
                style = MaterialTheme.typography.bodyLarge.copy(
                  fontSize = bodyFontSize,
                  lineHeight = bodyLineHeight,
                  fontStyle = FontStyle.Italic,
                ),
                modifier = Modifier.padding(14.dp),
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "Demikian pidato yang dapat saya sampaikan. Mohon maaf apabila ada tutur kata yang kurang berkenan di hati Bapak, Ibu, dan hadirin sekalian. Billahit-taufiq wal-hidayah, war-ridha wal-'inayah.",
              style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = bodyFontSize,
                lineHeight = bodyLineHeight,
              ),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "Wassalamu'alaikum warahmatullahi wabarakatuh.",
              style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = bodyFontSize,
                lineHeight = bodyLineHeight,
                fontWeight = FontWeight.Bold,
              ),
              color = MaterialTheme.colorScheme.primary,
            )
          }

          // Tandai Sudah Dilatih
          Card(
            onClick = { onTogglePracticed(speech.id) },
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
              containerColor = if (isPracticed) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)
              } else {
                MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f)
              },
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("mark_practiced_button"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = if (isPracticed) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (isPracticed) "Pidato Sudah Dihafal / Dilatih" else "Tandai Sudah Dilatih",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = if (isPracticed) {
                    "Ketuk lagi jika ingin menghapus tanda selesai."
                  } else {
                    "Catat kemajuan latihan anak di perangkat ini."
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))
        }
      }
    }

  if (showSambutanEditor) {
    SambutanEditorBottomSheet(
      initialConfig = config,
      onSave = onUpdateSambutan,
      onDismiss = { showSambutanEditor = false },
    )
  }

  if (showReaderSettings) {
    ModalBottomSheet(onDismissRequest = { showReaderSettings = false }) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = "Pengaturan Tampilan Naskah",
          style = MaterialTheme.typography.titleLarge,
        )
        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Ukuran Huruf", style = MaterialTheme.typography.titleSmall)
            Text("${preferences.fontSizeSp.toInt()} sp", color = MaterialTheme.colorScheme.primary)
          }
          Slider(
            value = preferences.fontSizeSp,
            onValueChange = onUpdateFontSize,
            valueRange = 14f..24f,
            steps = 9,
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Tampilkan Tulisan Arab", style = MaterialTheme.typography.bodyLarge)
          Switch(checked = preferences.showArabic, onCheckedChange = onSetShowArabic)
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Tampilkan Petunjuk Ekspresi Panggung", style = MaterialTheme.typography.bodyLarge)
          Switch(checked = preferences.showStageCues, onCheckedChange = onSetShowStageCues)
        }
      }
    }
  }
}

@Composable
private fun BottomActionColumn(
  number: String,
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isPrimary: Boolean = false,
) {
  val containerColor = if (isPrimary) {
    MaterialTheme.colorScheme.primary
  } else {
    MaterialTheme.colorScheme.surfaceContainerHighest
  }
  val contentColor = if (isPrimary) {
    MaterialTheme.colorScheme.onPrimary
  } else {
    MaterialTheme.colorScheme.onSurface
  }

  Surface(
    shape = MaterialTheme.shapes.medium,
    color = containerColor,
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(MaterialTheme.shapes.medium)
      .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = "$number. $label",
        tint = contentColor,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = "$number. $label",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = contentColor,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun PracticeTimerCard(
  elapsedSeconds: Int,
  targetMinutes: Int,
  isRunning: Boolean,
  onToggleRun: () -> Unit,
  onReset: () -> Unit,
) {
  val mins = elapsedSeconds / 60
  val secs = elapsedSeconds % 60
  val formatted = "%02d:%02d".format(mins, secs)

  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = "Timer Latihan Panggung",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        Text(
          text = "$formatted  / Target ~${targetMinutes}:00",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        IconButton(onClick = onToggleRun, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(
            imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (isRunning) "Jeda timer" else "Mulai timer",
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
        IconButton(onClick = onReset, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = "Ulang timer",
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
      }
    }
  }
}

@Composable
private fun SectionCard(
  badge: String,
  actionLabel: String? = null,
  actionIcon: ImageVector? = null,
  actionTestTag: String? = null,
  onActionClick: (() -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = badge,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.secondary,
          fontWeight = FontWeight.Bold,
        )
        if (actionLabel != null && onActionClick != null) {
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = (if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier)
              .clip(RoundedCornerShape(99.dp))
              .clickable(onClick = onActionClick),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              if (actionIcon != null) {
                Icon(
                  imageVector = actionIcon,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(14.dp),
                )
              }
              Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
      content()
    }
  }
}
