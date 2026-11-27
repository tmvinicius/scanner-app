package br.com.tmvinicius.scanner_app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.tmvinicius.scanner_app.domain.model.DocumentError
import br.com.tmvinicius.scanner_app.domain.usecase.DeleteDocument
import br.com.tmvinicius.scanner_app.domain.usecase.ObserveDocuments
import br.com.tmvinicius.scanner_app.domain.usecase.RenameDocument
import br.com.tmvinicius.scanner_app.domain.usecase.SaveScan
import br.com.tmvinicius.scanner_app.domain.usecase.ShareDocument
import br.com.tmvinicius.scanner_app.scanner.ScanFailure
import br.com.tmvinicius.scanner_app.scanner.ScanOutcome
import br.com.tmvinicius.scanner_app.ui.components.toItemUi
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
class HomeViewModel @Inject constructor(
    observeDocuments: ObserveDocuments,
    private val saveScan: SaveScan,
    private val shareDocument: ShareDocument,
    private val renameDocument: RenameDocument,
    private val deleteDocument: DeleteDocument,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = observeDocuments()
        .map { documents -> HomeUiState(documents = documents.map { it.toItemUi() }) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = HomeUiState(isLoading = true),
        )

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events: Flow<HomeEvent> = _events.receiveAsFlow()

    /** Resultado do scanner: salva o PDF e abre o documento, ou avisa o que deu errado. */
    fun onScanOutcome(outcome: ScanOutcome) {
        when (outcome) {
            ScanOutcome.Cancelled -> Unit
            is ScanOutcome.Failed -> _events.trySend(HomeEvent.ShowMessage(outcome.reason.toMessage()))
            is ScanOutcome.Scanned -> viewModelScope.launch {
                saveScan(outcome.pdf)
                    .onSuccess { document -> _events.send(HomeEvent.OpenDocument(document.id)) }
                    .onFailure { _events.send(HomeEvent.ShowMessage(HomeMessage.SaveFailed)) }
            }
        }
    }

    /** Menu rápido → Compartilhar. */
    fun onShareClick(documentId: Long) {
        val name = uiState.value.documents.firstOrNull { it.id == documentId }?.name ?: return
        viewModelScope.launch {
            shareDocument(documentId)
                .onSuccess { uri -> _events.send(HomeEvent.ShareFile(uri, name)) }
                .onFailure { _events.send(HomeEvent.ShowMessage(HomeMessage.ShareFailed)) }
        }
    }

    /** Menu rápido → Renomear, depois de confirmado no diálogo. */
    fun onRename(documentId: Long, newName: String) {
        viewModelScope.launch {
            renameDocument(documentId, newName).onFailure { error ->
                val message = if (error is DocumentError.InvalidName) HomeMessage.InvalidName else HomeMessage.RenameFailed
                _events.send(HomeEvent.ShowMessage(message))
            }
        }
    }

    /** Menu rápido → Excluir, depois de confirmado no diálogo. */
    fun onDeleteConfirmed(documentId: Long) {
        viewModelScope.launch {
            deleteDocument(documentId).onFailure { _events.send(HomeEvent.ShowMessage(HomeMessage.DeleteFailed)) }
        }
    }

    private fun ScanFailure.toMessage(): HomeMessage = when (this) {
        ScanFailure.ModuleUnavailable -> HomeMessage.ScannerUnavailable
        ScanFailure.Unknown -> HomeMessage.ScannerFailed
    }

    private companion object {
        /** Mantém a coleta viva numa rotação de tela, sem segurar o banco com o app em segundo plano. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
