package br.com.tmvinicius.scanner_app.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.tmvinicius.scanner_app.domain.model.ThemeMode
import br.com.tmvinicius.scanner_app.domain.usecase.ObserveSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Estado da Activity: o tema escolhido nas Configurações. */
@HiltViewModel
class MainViewModel @Inject constructor(
    observeSettings: ObserveSettings,
) : ViewModel() {

    /**
     * `null` até a preferência ser lida: a splash screen fica na tela enquanto isso, para o app
     * não abrir no tema errado e trocar em seguida.
     */
    val themeMode: StateFlow<ThemeMode?> = observeSettings()
        .map { it.themeMode }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)
}
