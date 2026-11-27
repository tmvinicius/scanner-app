package br.com.tmvinicius.scanner_app.domain.usecase

import br.com.tmvinicius.scanner_app.domain.repository.DocumentRepository
import javax.inject.Inject

/**
 * URI do PDF para compartilhar ou abrir em outro app. A UI monta a intent
 * (`ACTION_SEND` pelo menu do sistema ou `ACTION_VIEW`).
 */
class ShareDocument @Inject constructor(
    private val repository: DocumentRepository,
) {
    suspend operator fun invoke(id: Long): Result<String> = repository.contentUri(id)
}
