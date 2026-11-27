package br.com.tmvinicius.scanner_app.ui.document

import androidx.lifecycle.SavedStateHandle
import br.com.tmvinicius.scanner_app.domain.model.DocumentError
import br.com.tmvinicius.scanner_app.domain.usecase.DeleteDocument
import br.com.tmvinicius.scanner_app.domain.usecase.ExportDocument
import br.com.tmvinicius.scanner_app.domain.usecase.ObserveDocument
import br.com.tmvinicius.scanner_app.domain.usecase.RenameDocument
import br.com.tmvinicius.scanner_app.domain.usecase.ShareDocument
import br.com.tmvinicius.scanner_app.testutil.FakeDocumentRepository
import br.com.tmvinicius.scanner_app.testutil.MainDispatcherRule
import br.com.tmvinicius.scanner_app.testutil.testDocument
import br.com.tmvinicius.scanner_app.ui.components.toItemUi
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DocumentViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val document = testDocument(id = 5)
    private val repository = FakeDocumentRepository(listOf(document))

    private fun createViewModel(documentId: Long?) = DocumentViewModel(
        SavedStateHandle(mapOf(DocumentViewModel.DOCUMENT_ID_KEY to documentId)),
        ObserveDocument(repository),
        ShareDocument(repository),
        ExportDocument(repository),
        RenameDocument(repository),
        DeleteDocument(repository),
    )

    /** Cria o ViewModel e mantém o [DocumentViewModel.uiState] coletado durante o teste. */
    private fun TestScope.viewModelFor(documentId: Long?): DocumentViewModel {
        val viewModel = createViewModel(documentId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    /** Coleta os eventos emitidos durante o teste. */
    private fun TestScope.eventsOf(viewModel: DocumentViewModel): List<DocumentEvent> {
        val events = mutableListOf<DocumentEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.collect(events::add) }
        return events
    }

    @Test
    fun beforeFirstLoad_isLoading() {
        val state = createViewModel(document.id).uiState.value

        assertNull(state.document)
        assertTrue(state.isLoading)
    }

    @Test
    fun knownId_showsDocument() = runTest {
        val state = viewModelFor(document.id).uiState.value

        assertEquals(DocumentUiState(document = document.toItemUi(), isLoading = false), state)
    }

    @Test
    fun unknownId_showsNotFound() = runTest {
        val state = viewModelFor(documentId = 99).uiState.value

        assertEquals(DocumentUiState(document = null, isLoading = false), state)
    }

    @Test
    fun missingId_showsNotFound() = runTest {
        val state = viewModelFor(documentId = null).uiState.value

        assertEquals(DocumentUiState(document = null, isLoading = false), state)
    }

    @Test
    fun documentDeleted_switchesToNotFound() = runTest {
        val viewModel = viewModelFor(document.id)
        assertEquals(document.toItemUi(), viewModel.uiState.value.document)

        repository.delete(document.id)

        val state = viewModel.uiState.value
        assertNull(state.document)
        assertFalse(state.isLoading)
    }

    // --- Ações ---

    @Test
    fun share_emitsContentUriAndName() = runTest {
        val viewModel = viewModelFor(document.id)
        val events = eventsOf(viewModel)

        viewModel.onShareClick()

        val expected = DocumentEvent.ShareFile(FakeDocumentRepository.contentUriFor(document.id), document.name)
        assertEquals(listOf(expected), events)
    }

    @Test
    fun shareFails_showsMessage() = runTest {
        repository.shareError = DocumentError.Storage(IOException("gone"))
        val viewModel = viewModelFor(document.id)
        val events = eventsOf(viewModel)

        viewModel.onShareClick()

        assertEquals(listOf(DocumentEvent.ShowMessage(DocumentMessage.ShareFailed)), events)
    }

    @Test
    fun openWith_emitsContentUri() = runTest {
        val viewModel = viewModelFor(document.id)
        val events = eventsOf(viewModel)

        viewModel.onOpenWithClick()

        assertEquals(listOf(DocumentEvent.OpenFile(FakeDocumentRepository.contentUriFor(document.id))), events)
    }

    @Test
    fun exportToChosenDestination_confirms() = runTest {
        val viewModel = viewModelFor(document.id)
        val events = eventsOf(viewModel)

        viewModel.onExportDestinationChosen("content://downloads/Documento.pdf")

        assertEquals(listOf("content://downloads/Documento.pdf"), repository.exportedTo)
        assertEquals(listOf(DocumentEvent.ShowMessage(DocumentMessage.ExportSucceeded)), events)
    }

    @Test
    fun exportPickerCancelled_doesNothing() = runTest {
        val viewModel = viewModelFor(document.id)
        val events = eventsOf(viewModel)

        viewModel.onExportDestinationChosen(null)

        assertTrue(repository.exportedTo.isEmpty())
        assertTrue(events.isEmpty())
    }

    @Test
    fun exportFails_showsMessage() = runTest {
        repository.exportError = DocumentError.Storage(IOException("disk full"))
        val viewModel = viewModelFor(document.id)
        val events = eventsOf(viewModel)

        viewModel.onExportDestinationChosen("content://downloads/Documento.pdf")

        assertEquals(listOf(DocumentEvent.ShowMessage(DocumentMessage.ExportFailed)), events)
    }

    @Test
    fun rename_updatesState() = runTest {
        val viewModel = viewModelFor(document.id)

        viewModel.onRename("Contrato")

        assertEquals("Contrato", viewModel.uiState.value.document?.name)
    }

    @Test
    fun renameToBlankName_showsInvalidNameMessage() = runTest {
        val viewModel = viewModelFor(document.id)
        val events = eventsOf(viewModel)

        viewModel.onRename("  ...  ")

        assertEquals(document.name, viewModel.uiState.value.document?.name)
        assertEquals(listOf(DocumentEvent.ShowMessage(DocumentMessage.InvalidName)), events)
    }

    @Test
    fun renameFails_showsMessage() = runTest {
        repository.renameError = DocumentError.Storage(IOException("disk full"))
        val viewModel = viewModelFor(document.id)
        val events = eventsOf(viewModel)

        viewModel.onRename("Contrato")

        assertEquals(listOf(DocumentEvent.ShowMessage(DocumentMessage.RenameFailed)), events)
    }

    @Test
    fun deleteConfirmed_removesDocument_andLeaves() = runTest {
        val viewModel = viewModelFor(document.id)
        val events = eventsOf(viewModel)

        viewModel.onDeleteConfirmed()

        assertTrue(repository.documents.value.isEmpty())
        assertEquals(listOf(DocumentEvent.Deleted), events)
    }

    @Test
    fun deleteFails_showsMessage_andStays() = runTest {
        repository.deleteError = DocumentError.Storage(IOException("busy"))
        val viewModel = viewModelFor(document.id)
        val events = eventsOf(viewModel)

        viewModel.onDeleteConfirmed()

        assertEquals(listOf(document), repository.documents.value)
        assertEquals(listOf(DocumentEvent.ShowMessage(DocumentMessage.DeleteFailed)), events)
    }
}
