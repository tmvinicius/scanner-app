package br.com.tmvinicius.scanner_app.ui.document

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.tmvinicius.scanner_app.domain.model.Document
import br.com.tmvinicius.scanner_app.domain.model.DocumentError
import br.com.tmvinicius.scanner_app.domain.usecase.DeleteDocument
import br.com.tmvinicius.scanner_app.domain.usecase.ExportDocument
import br.com.tmvinicius.scanner_app.domain.usecase.ObserveDocument
import br.com.tmvinicius.scanner_app.domain.usecase.RenameDocument
import br.com.tmvinicius.scanner_app.domain.usecase.ShareDocument
import br.com.tmvinicius.scanner_app.ui.components.toItemUi
import br.com.tmvinicius.scanner_app.ui.navigation.DocumentDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class DocumentViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeDocument: ObserveDocument,
    private val shareDocument: ShareDocument,
    private val exportDocument: ExportDocument,
    private val renameDocument: RenameDocument,
    private val deleteDocument: DeleteDocument,
) : ViewModel() {

    /** Argumento da rota [DocumentDestination]. */
    private val documentId: Long? = savedStateHandle[DOCUMENT_ID_KEY]

    private val document: Flow<Document?> = documentId?.let(observeDocument::invoke) ?: flowOf(null)

    val uiState: StateFlow<DocumentUiState> = document
        .map { DocumentUiState(document = it?.toItemUi(), isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = DocumentUiState(isLoading = true),
        )

    private val _events = Channel<DocumentEvent>(Channel.BUFFERED)
    val events: Flow<DocumentEvent> = _events.receiveAsFlow()

    fun onShareClick() = withDocument { id, name ->
        shareDocument(id)
            .onSuccess { uri -> _events.send(DocumentEvent.ShareFile(uri, name)) }
            .onFailure { _events.send(DocumentEvent.ShowMessage(DocumentMessage.ShareFailed)) }
    }

    fun onOpenWithClick() = withDocument { id, _ ->
        shareDocument(id)
            .onSuccess { uri -> _events.send(DocumentEvent.OpenFile(uri)) }
            .onFailure { _events.send(DocumentEvent.ShowMessage(DocumentMessage.ShareFailed)) }
    }

    /** Destino escolhido no seletor "Salvar no aparelho"; `null` quando o usuário desistiu. */
    fun onExportDestinationChosen(destinationUri: String?) {
        if (destinationUri == null) return
        withDocument { id, _ ->
            val message = if (exportDocument(id, destinationUri).isSuccess) {
                DocumentMessage.ExportSucceeded
            } else {
                DocumentMessage.ExportFailed
            }
            _events.send(DocumentEvent.ShowMessage(message))
        }
    }

    /** Novo nome confirmado no diálogo. */
    fun onRename(newName: String) = withDocument { id, _ ->
        renameDocument(id, newName).onFailure { error ->
            val message = if (error is DocumentError.InvalidName) DocumentMessage.InvalidName else DocumentMessage.RenameFailed
            _events.send(DocumentEvent.ShowMessage(message))
        }
    }

    /** Exclusão confirmada no diálogo. */
    fun onDeleteConfirmed() = withDocument { id, _ ->
        deleteDocument(id)
            .onSuccess { _events.send(DocumentEvent.Deleted) }
            .onFailure { _events.send(DocumentEvent.ShowMessage(DocumentMessage.DeleteFailed)) }
    }

    /** Roda [action] com o documento carregado; não faz nada se ele não existe (mais). */
    private fun withDocument(action: suspend (id: Long, name: String) -> Unit) {
        val current = uiState.value.document ?: return
        viewModelScope.launch { action(current.id, current.name) }
    }

    companion object {
        /** Mesmo nome da propriedade em [DocumentDestination]. */
        const val DOCUMENT_ID_KEY = "documentId"

        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
