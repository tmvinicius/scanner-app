package br.com.tmvinicius.scanner_app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.tmvinicius.scanner_app.domain.model.ThemeMode
import br.com.tmvinicius.scanner_app.domain.repository.Clock
import br.com.tmvinicius.scanner_app.domain.usecase.ObserveSettings
import br.com.tmvinicius.scanner_app.domain.usecase.SetFileNamePrefix
import br.com.tmvinicius.scanner_app.domain.usecase.SetThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeSettings: ObserveSettings,
    private val setThemeMode: SetThemeMode,
    private val setFileNamePrefix: SetFileNamePrefix,
    private val clock: Clock,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = observeSettings()
        .map { settings ->
            SettingsUiState(
                themeMode = settings.themeMode,
                fileNamePrefix = settings.fileNamePrefix,
                nowMillis = clock.nowMillis(),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SettingsUiState(isLoading = true),
        )

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events: Flow<SettingsEvent> = _events.receiveAsFlow()

    fun onThemeModeSelected(themeMode: ThemeMode) {
        viewModelScope.launch {
            setThemeMode(themeMode).onFailure { _events.send(SettingsEvent.SaveFailed) }
        }
    }

    /** Prefixo confirmado no diálogo. */
    fun onFileNamePrefixChanged(prefix: String) {
        viewModelScope.launch {
            setFileNamePrefix(prefix).onFailure { _events.send(SettingsEvent.SaveFailed) }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

/** Eventos únicos da tela Configurações. */
sealed interface SettingsEvent {
    /** Não foi possível gravar a preferência. */
    data object SaveFailed : SettingsEvent
}
