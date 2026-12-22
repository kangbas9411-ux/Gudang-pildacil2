package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.model.Speech

object SpeechActions {

  private var activePrintWebView: WebView? = null

  fun copyToClipboard(context: Context, label: String, fullText: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, fullText))
  }

  fun shareSpeech(context: Context, speech: Speech, fullText: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, "Pidato Anak Islami #${speech.number}: ${speech.title}")
      putExtra(Intent.EXTRA_TEXT, fullText)
    }
    val shareIntent = Intent.createChooser(sendIntent, "Bagikan Pidato")
    shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(shareIntent)
  }

  fun printSpeech(context: Context, speech: Speech, htmlContent: String, onError: (String) -> Unit) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
    if (printManager == null) {
      onError("Layanan cetak tidak tersedia di perangkat ini.")
      return
    }
    try {
      val webView = WebView(context)
      activePrintWebView = webView
      webView.webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

        override fun onPageFinished(view: WebView?, url: String?) {
          if (view == null) return
          val jobName = "Pidato_${speech.number}_${speech.title.take(24)}"
          val printAdapter = view.createPrintDocumentAdapter(jobName)
          printManager.print(
            jobName,
            printAdapter,
            PrintAttributes.Builder()
              .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
              .build(),
          )
        }
      }
      webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
    } catch (e: Exception) {
      onError("Gagal menyiapkan cetakan: ${e.localizedMessage ?: "Terjadi kesalahan"}")
    }
  }
}
