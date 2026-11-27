package br.com.tmvinicius.scanner_app.ui.home

/** Eventos únicos da tela inicial (não fazem parte do estado). */
sealed interface HomeEvent {

    /** Escaneamento salvo: abrir a tela Documento direto. */
    data class OpenDocument(val documentId: Long) : HomeEvent

    /** Abrir o menu de compartilhamento do Android para este PDF. */
    data class ShareFile(val contentUri: String, val documentName: String) : HomeEvent

    data class ShowMessage(val message: HomeMessage) : HomeEvent
}

/** Mensagens mostradas em snackbar; o texto de cada uma está no strings.xml. */
enum class HomeMessage {
    ScannerUnavailable,
    ScannerFailed,
    SaveFailed,
    ShareFailed,
    InvalidName,
    RenameFailed,
    DeleteFailed,
}
