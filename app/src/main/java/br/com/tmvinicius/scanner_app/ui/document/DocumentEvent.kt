package br.com.tmvinicius.scanner_app.ui.document

/** Eventos únicos da tela Documento (não fazem parte do estado). */
sealed interface DocumentEvent {

    /** Abrir o menu de compartilhamento do Android para este PDF. */
    data class ShareFile(val contentUri: String, val documentName: String) : DocumentEvent

    /** Abrir o PDF no leitor padrão do aparelho. */
    data class OpenFile(val contentUri: String) : DocumentEvent

    /** O documento foi excluído: voltar para a tela inicial. */
    data object Deleted : DocumentEvent

    data class ShowMessage(val message: DocumentMessage) : DocumentEvent
}

/** Mensagens mostradas em snackbar; o texto de cada uma está no strings.xml. */
enum class DocumentMessage {
    ShareFailed,
    ExportSucceeded,
    ExportFailed,
    InvalidName,
    RenameFailed,
    DeleteFailed,
}
