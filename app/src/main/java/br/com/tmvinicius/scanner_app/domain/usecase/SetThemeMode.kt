package br.com.tmvinicius.scanner_app.domain.usecase

import br.com.tmvinicius.scanner_app.domain.model.ThemeMode
import br.com.tmvinicius.scanner_app.domain.repository.SettingsRepository
import javax.inject.Inject

/** Guarda o tema escolhido nas Configurações. */
class SetThemeMode @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(themeMode: ThemeMode): Result<Unit> =
        runSuspendCatching { repository.setThemeMode(themeMode) }
}

