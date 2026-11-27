package br.com.tmvinicius.scanner_app.ui.components

import br.com.tmvinicius.scanner_app.domain.model.Document

/**
 * Dados de um documento no formato que as telas exibem.
 *
 * @property filePath caminho do PDF, usado para desenhar a miniatura e a prévia.
 */
data class DocumentItemUi(
    val id: Long,
    val name: String,
    val filePath: String,
    val createdAtMillis: Long,
    val sizeBytes: Long,
)

fun Document.toItemUi(): DocumentItemUi = DocumentItemUi(
    id = id,
    name = name,
    filePath = filePath,
    createdAtMillis = createdAtMillis,
    sizeBytes = sizeBytes,
)
