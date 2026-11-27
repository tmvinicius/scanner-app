package br.com.tmvinicius.scanner_app.ui.components

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import br.com.tmvinicius.scanner_app.R

private const val PDF_MIME_TYPE = "application/pdf"

/**
 * Abre o menu de compartilhamento do Android (WhatsApp, Telegram, Gmail, Drive, Bluetooth...).
 * Sempre pelo seletor do sistema, com permissão de leitura temporária só para este PDF.
 */
fun Context.shareDocument(contentUri: String, documentName: String) {
    val uri = contentUri.toUri()
    val send = Intent(Intent.ACTION_SEND).apply {
        type = PDF_MIME_TYPE
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TITLE, documentName)
        // O ClipData faz a permissão chegar ao app escolhido e à prévia do seletor.
        clipData = ClipData.newRawUri(documentName, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    startActivity(Intent.createChooser(send, getString(R.string.share_chooser_title)))
}

/** Abre o PDF no leitor padrão do aparelho. Devolve `false` se nenhum app abre PDF. */
fun Context.openDocument(contentUri: String): Boolean {
    val view = Intent(Intent.ACTION_VIEW)
        .setDataAndType(contentUri.toUri(), PDF_MIME_TYPE)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    return try {
        startActivity(view)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}
