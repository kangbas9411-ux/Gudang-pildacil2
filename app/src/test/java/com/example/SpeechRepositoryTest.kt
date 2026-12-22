package com.example

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.SpeechRepository
import com.example.model.MuqaddimahStyle
import com.example.model.SambutanConfig
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SpeechRepositoryTest {

  @Test
  fun loadsAll500UniqueSpeeches() = runTest {
    val repo = SpeechRepository(ApplicationProvider.getApplicationContext())
    val speeches = repo.loadSpeeches()

    assertEquals(500, speeches.size)
    assertEquals(500, speeches.map { it.id }.toSet().size)
    assertEquals(500, speeches.map { it.title }.toSet().size)
    assertEquals(20, speeches.map { it.category }.toSet().size)

    speeches.forEach { speech ->
      assertTrue(speech.title.isNotBlank())
      assertTrue(speech.dalilArabic.isNotBlank())
      assertTrue(speech.dalilLatin.isNotBlank())
      assertTrue(speech.dalilTranslation.isNotBlank())
      assertTrue(speech.paragraphs.size >= 4)
      assertTrue(speech.closingPantun.isNotBlank())
    }
  }

  @Test
  fun buildsCompleteFullTextWithMuqaddimahAndCustomizedSambutan() = runTest {
    val repo = SpeechRepository(ApplicationProvider.getApplicationContext())
    val firstSpeech = repo.loadSpeeches().first()

    val config = SambutanConfig(
      speakerName = "Ahmad",
      kiaiName = "KH. Ahmad Dahlan",
      eventName = "Lomba Pildacil",
      includeUstaz = true,
      includeJuri = true,
      includeHadirin = true,
      includeTeman = true,
      muqaddimahStyle = MuqaddimahStyle.LENGKAP,
    )

    val text = SpeechRepository.buildFullSpeechText(
      speech = firstSpeech,
      config = config,
      includeArabic = true,
      includeStageCues = true,
    )

    assertTrue(text.contains("Alhamdulillahi rabbil 'alamin, wa bihi nasta'inu"))
    assertTrue(text.contains("Al-Mukarrom KH. Ahmad Dahlan"))
    assertTrue(text.contains("Dewan Juri"))
    assertTrue(text.contains("Bapak-bapak, Ibu-ibu"))
    assertTrue(text.contains("teman-teman"))
    assertTrue(text.contains("Perkenalkan, nama saya Ahmad."))
    assertTrue(text.contains("Wassalamu'alaikum warahmatullahi wabarakatuh."))
  }
}
