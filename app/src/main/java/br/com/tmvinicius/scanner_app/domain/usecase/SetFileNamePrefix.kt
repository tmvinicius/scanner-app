package br.com.tmvinicius.scanner_app.domain.usecase

import br.com.tmvinicius.scanner_app.domain.repository.SettingsRepository
import javax.inject.Inject

/**
 * Guarda o prefixo do nome dos arquivos novos (ex.: "Contrato" → `Contrato_2026-12-03_1015.pdf`).
 * O repositório saneia o texto; vazio volta ao padrão "Documento". Documentos já salvos não mudam.
 */
class SetFileNamePrefix @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(prefix: String): Result<Unit> =
        runSuspendCatching { repository.setFileNamePrefix(prefix) }
}
