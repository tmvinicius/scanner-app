package br.com.tmvinicius.scanner_app.testutil

import br.com.tmvinicius.scanner_app.domain.model.AppSettings
import br.com.tmvinicius.scanner_app.domain.model.DocumentNaming
import br.com.tmvinicius.scanner_app.domain.model.ThemeMode
import br.com.tmvinicius.scanner_app.domain.repository.SettingsRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Preferências em memória, com a mesma regra de prefixo do DataStoreSettingsRepository. */
class FakeSettingsRepository(initial: AppSettings = AppSettings()) : SettingsRepository {

    override val settings = MutableStateFlow(initial)

    /** Quando `true`, gravar falha como um erro de disco. */
    var failWrites = false

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        if (failWrites) throw IOException("disk full")
        settings.update { it.copy(themeMode = themeMode) }
    }

    override suspend fun setFileNamePrefix(prefix: String) {
        if (failWrites) throw IOException("disk full")
        val sanitized = DocumentNaming.sanitize(prefix).ifEmpty { DocumentNaming.DEFAULT_PREFIX }
        settings.update { it.copy(fileNamePrefix = sanitized) }
    }
}
