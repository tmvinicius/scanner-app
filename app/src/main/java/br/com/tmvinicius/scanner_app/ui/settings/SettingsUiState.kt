package br.com.tmvinicius.scanner_app.ui.settings

import br.com.tmvinicius.scanner_app.domain.model.AppSettings
import br.com.tmvinicius.scanner_app.domain.model.ThemeMode

/**
 * Estado da tela Configurações.
 *
 * @property nowMillis hora usada na prévia do nome dos arquivos ("Documento_2026-12-03_1015.pdf").
 */
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fileNamePrefix: String = AppSettings().fileNamePrefix,
    val nowMillis: Long = 0,
    val isLoading: Boolean = false,
)
