package br.com.tmvinicius.scanner_app.scanner

import androidx.compose.runtime.staticCompositionLocalOf

/** Scanner disponível para as telas; a MainActivity fornece a instância injetada pelo Hilt. */
val LocalDocumentScanner = staticCompositionLocalOf<DocumentScanner> {
    error("Nenhum DocumentScanner fornecido. Envolva as telas em CompositionLocalProvider(LocalDocumentScanner ...).")
}
