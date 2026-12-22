package com.example.data

import android.content.Context
import android.text.Html
import com.example.model.SambutanConfig
import com.example.model.Speech
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class SpeechRepository(private val context: Context) {

  @Volatile
  private var cachedSpeeches: List<Speech>? = null

  suspend fun loadSpeeches(): List<Speech> {
    cachedSpeeches?.let { return it }
    return withContext(Dispatchers.IO) {
      cachedSpeeches?.let { return@withContext it }
      val jsonText = context.assets.open("pidato_500.json").bufferedReader().use { it.readText() }
      val array = JSONArray(jsonText)
      val list = ArrayList<Speech>(array.length())
      for (i in 0 until array.length()) {
        val obj = array.getJSONObject(i)
        val paraArr = obj.getJSONArray("paragraphs")
        val paragraphs = List(paraArr.length()) { pIdx -> paraArr.getString(pIdx) }
        list.add(
          Speech(
            id = obj.getInt("id"),
            number = obj.getInt("number"),
            title = obj.getString("title"),
            category = obj.getString("category"),
            level = obj.getString("level"),
            durationMinutes = obj.getInt("durationMinutes"),
            dalilArabic = obj.getString("dalilArabic"),
            dalilLatin = obj.getString("dalilLatin"),
            dalilTranslation = obj.getString("dalilTranslation"),
            paragraphs = paragraphs,
            closingPantun = obj.getString("closingPantun"),
          )
        )
      }
      cachedSpeeches = list
      list
    }
  }

  companion object {
    private val cueRegex = Regex("^\\[([^\\]]+)]\\s*")

    fun splitStageCue(paragraph: String): Pair<String?, String> {
      val match = cueRegex.find(paragraph)
      return if (match != null) {
        match.groupValues[1] to paragraph.removeRange(match.range).trimStart()
      } else {
        null to paragraph
      }
    }

    fun buildFullSpeechText(
      speech: Speech,
      config: SambutanConfig,
      includeArabic: Boolean,
      includeStageCues: Boolean,
    ): String {
      val sb = StringBuilder()
      sb.appendLine("GUDANG PIDATO ISLAMI ANAK #${speech.number}")
      sb.appendLine(speech.title.uppercase())
      sb.appendLine("Kategori: ${speech.category} • ${speech.level} (~${speech.durationMinutes} menit)")
      sb.appendLine("=".repeat(36))
      sb.appendLine()

      sb.appendLine("Assalamu'alaikum warahmatullahi wabarakatuh.")
      sb.appendLine()
      if (includeArabic) {
        sb.appendLine(config.muqaddimahStyle.arabic)
        sb.appendLine()
      }
      sb.appendLine(config.muqaddimahStyle.latin)
      sb.appendLine()

      sb.appendLine("--- SAMBUTAN HADIRIN ---")
      config.buildSambutanLines(speech.title).forEach { line ->
        sb.appendLine(line)
      }
      sb.appendLine()

      sb.appendLine("--- ISI PIDATO ---")
      speech.paragraphs.forEachIndexed { index, raw ->
        val (cue, body) = splitStageCue(raw)
        if (includeStageCues && cue != null) {
          sb.appendLine("[$cue]")
        }
        sb.appendLine(body)
        sb.appendLine()

        if (index == 0) {
          sb.appendLine("Dalil:")
          if (includeArabic) sb.appendLine(speech.dalilArabic)
          sb.appendLine(speech.dalilLatin)
          sb.appendLine("Artinya: ${speech.dalilTranslation}")
          sb.appendLine()
        }
      }

      sb.appendLine("--- PENUTUP ---")
      sb.appendLine(speech.closingPantun)
      sb.appendLine()
      sb.appendLine("Demikian pidato yang dapat saya sampaikan. Mohon maaf apabila ada tutur kata yang kurang berkenan. Billahit-taufiq wal-hidayah, war-ridha wal-'inayah.")
      sb.appendLine("Wassalamu'alaikum warahmatullahi wabarakatuh.")
      return sb.toString().trim()
    }

    fun buildPrintableHtml(
      speech: Speech,
      config: SambutanConfig,
      includeArabic: Boolean,
      includeStageCues: Boolean,
    ): String {
      fun esc(text: String) = Html.escapeHtml(text)

      val sambutanHtml = config.buildSambutanLines(speech.title).joinToString("") {
        "<p class=\"sambutan\">${esc(it)}</p>"
      }

      val bodyHtml = buildString {
        speech.paragraphs.forEachIndexed { index, raw ->
          val (cue, body) = splitStageCue(raw)
          if (includeStageCues && cue != null) {
            append("<div class=\"cue\">Petunjuk Ekspresi: ${esc(cue)}</div>")
          }
          append("<p class=\"body\">${esc(body)}</p>")
          if (index == 0) {
            append("<div class=\"dalil-box\">")
            if (includeArabic) {
              append("<div class=\"arabic\">${esc(speech.dalilArabic)}</div>")
            }
            append("<div class=\"latin\">${esc(speech.dalilLatin)}</div>")
            append("<div class=\"trans\">${esc(speech.dalilTranslation)}</div>")
            append("</div>")
          }
        }
      }

      return """
        <!DOCTYPE html>
        <html lang="id">
        <head>
          <meta charset="utf-8" />
          <style>
            body { font-family: sans-serif; color: #14241E; line-height: 1.65; padding: 20px; }
            .badge { display: inline-block; background: #D2EFE4; color: #0F5C46; font-weight: bold; font-size: 12px; padding: 4px 10px; border-radius: 12px; }
            h1 { color: #0F5C46; font-size: 22px; margin: 10px 0 4px 0; }
            .meta { color: #4A5C54; font-size: 13px; margin-bottom: 18px; }
            .section-label { color: #B87A14; font-size: 12px; font-weight: bold; letter-spacing: 0.8px; text-transform: uppercase; margin-top: 18px; margin-bottom: 6px; border-bottom: 1px solid #ECE5D6; padding-bottom: 4px; }
            .arabic { direction: rtl; text-align: right; font-size: 20px; line-height: 1.9; color: #0F5C46; margin: 8px 0; }
            .latin { font-style: italic; color: #2B3D35; margin-bottom: 8px; }
            .sambutan { margin: 6px 0; }
            .cue { display: inline-block; background: #FCE9C5; color: #6E4706; font-size: 12px; font-weight: bold; padding: 2px 8px; border-radius: 6px; margin-top: 8px; }
            .body { margin: 6px 0 12px 0; text-align: justify; }
            .dalil-box { background: #F5EFE3; border-left: 4px solid #0F5C46; padding: 12px 14px; margin: 14px 0; border-radius: 6px; }
            .trans { font-size: 13px; color: #394A42; }
            .pantun { background: #FAF6EE; border: 1px solid #D99B26; padding: 10px 14px; border-radius: 8px; white-space: pre-line; font-style: italic; margin: 12px 0; }
            .salam { font-weight: bold; color: #0F5C46; }
          </style>
        </head>
        <body>
          <div class="badge">Gudang Pidato Islami Anak #${speech.number} • ${esc(speech.category)}</div>
          <h1>${esc(speech.title)}</h1>
          <div class="meta">Tingkat: ${esc(speech.level)} • Estimasi durasi: ~${speech.durationMinutes} menit</div>

          <div class="section-label">Pembukaan (Muqaddimah)</div>
          <p class="salam">Assalamu'alaikum warahmatullahi wabarakatuh.</p>
          ${if (includeArabic) "<div class=\"arabic\">${esc(config.muqaddimahStyle.arabic)}</div>" else ""}
          <p class="latin">${esc(config.muqaddimahStyle.latin)}</p>

          <div class="section-label">Sambutan &amp; Penghormatan Hadirin</div>
          $sambutanHtml

          <div class="section-label">Isi Pidato</div>
          $bodyHtml

          <div class="section-label">Penutup (Khatimah)</div>
          <div class="pantun">${esc(speech.closingPantun)}</div>
          <p>Demikian pidato yang dapat saya sampaikan. Mohon maaf apabila ada tutur kata yang kurang berkenan. Billahit-taufiq wal-hidayah, war-ridha wal-'inayah.</p>
          <p class="salam">Wassalamu'alaikum warahmatullahi wabarakatuh.</p>
        </body>
        </html>
      """.trimIndent()
    }
  }
}
