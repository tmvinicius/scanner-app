package br.com.tmvinicius.scanner_app.ui.image

/**
 * Modelo de imagem do Coil: a primeira página do PDF em [filePath], desenhada pelo
 * [PdfPageFetcher]. Use em `AsyncImage(model = PdfPage(caminho), ...)`.
 */
data class PdfPage(val filePath: String)
