package br.com.tmvinicius.scanner_app.domain.usecase

import br.com.tmvinicius.scanner_app.domain.repository.DocumentRepository
import javax.inject.Inject

/** Salva uma cópia do PDF no destino escolhido pelo usuário (Downloads, Drive etc.). */
class ExportDocument @Inject constructor(
    private val repository: DocumentRepository,
) {
    suspend operator fun invoke(id: Long, destinationUri: String): Result<Unit> =
        repository.export(id, destinationUri)
}
