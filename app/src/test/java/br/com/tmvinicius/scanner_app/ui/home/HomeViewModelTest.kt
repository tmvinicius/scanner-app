package br.com.tmvinicius.scanner_app.ui.home

import br.com.tmvinicius.scanner_app.domain.model.DocumentError
import br.com.tmvinicius.scanner_app.domain.model.ScannedPdf
import br.com.tmvinicius.scanner_app.domain.usecase.DeleteDocument
import br.com.tmvinicius.scanner_app.domain.usecase.ObserveDocuments
import br.com.tmvinicius.scanner_app.domain.usecase.RenameDocument
import br.com.tmvinicius.scanner_app.domain.usecase.SaveScan
import br.com.tmvinicius.scanner_app.domain.usecase.ShareDocument
import br.com.tmvinicius.scanner_app.scanner.ScanFailure
import br.com.tmvinicius.scanner_app.scanner.ScanOutcome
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeDocumentRepository()

    // Criado só quando o teste roda, depois que a MainDispatcherRule trocou o Dispatchers.Main.
    private val viewModel by lazy {
        HomeViewModel(
            ObserveDocuments(repository),
            SaveScan(repository),
            ShareDocument(repository),
            RenameDocument(repository),
            DeleteDocument(repository),
        )
    }

    private val scannedPdf = ScannedPdf(sourceUri = "content://scanner/result.pdf", pageCount = 1)

    /** Mantém o uiState coletado durante o teste (o ViewModel só lê o banco com alguém observando). */
    private fun TestScope.observeState() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }

    /** Coleta os eventos emitidos durante o teste. */
    private fun TestScope.collectEvents(): List<HomeEvent> {
        val events = mutableListOf<HomeEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.collect(events::add) }
        return events
    }

    // --- Lista ---

    @Test
    fun beforeFirstLoad_isLoading() {
        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun emptyRepository_showsEmptyState() = runTest {
        observeState()

        assertEquals(HomeUiState(documents = emptyList(), isLoading = false), viewModel.uiState.value)
    }

    @Test
    fun repositoryChanges_updateList() = runTest {
        observeState()
        val documents = listOf(testDocument(id = 2), testDocument(id = 1))

        repository.documents.value = documents

        assertEquals(documents.map { it.toItemUi() }, viewModel.uiState.value.documents)
    }

    // --- Resultado do scanner ---

    @Test
    fun scanned_savesDocument_andOpensIt() = runTest {
        val events = collectEvents()

        viewModel.onScanOutcome(ScanOutcome.Scanned(scannedPdf))

        val saved = repository.documents.value.single()
        assertEquals(listOf(HomeEvent.OpenDocument(saved.id)), events)
    }

    @Test
    fun cancelled_createsNothing_andStaysQuiet() = runTest {
        val events = collectEvents()

        viewModel.onScanOutcome(ScanOutcome.Cancelled)

        assertTrue(repository.documents.value.isEmpty())
        assertTrue(events.isEmpty())
    }

    @Test
    fun moduleUnavailable_asksForInternetOnce() = runTest {
        val events = collectEvents()

        viewModel.onScanOutcome(ScanOutcome.Failed(ScanFailure.ModuleUnavailable))

        assertEquals(listOf(HomeEvent.ShowMessage(HomeMessage.ScannerUnavailable)), events)
    }

    @Test
    fun otherScannerFailure_showsGenericMessage() = runTest {
        val events = collectEvents()

        viewModel.onScanOutcome(ScanOutcome.Failed(ScanFailure.Unknown))

        assertEquals(listOf(HomeEvent.ShowMessage(HomeMessage.ScannerFailed)), events)
    }

    @Test
    fun saveFails_showsMessage_withoutOpening() = runTest {
        repository.saveScanError = DocumentError.Storage(IOException("disk full"))
        val events = collectEvents()

        viewModel.onScanOutcome(ScanOutcome.Scanned(scannedPdf))

        assertTrue(repository.documents.value.isEmpty())
        assertEquals(listOf(HomeEvent.ShowMessage(HomeMessage.SaveFailed)), events)
    }

    // --- Menu rápido ---

    @Test
    fun share_emitsContentUriAndName() = runTest {
        val document = testDocument(id = 3, name = "Contrato")
        repository.documents.value = listOf(document)
        observeState()
        val events = collectEvents()

        viewModel.onShareClick(document.id)

        val expected = HomeEvent.ShareFile(FakeDocumentRepository.contentUriFor(document.id), "Contrato")
        assertEquals(listOf(expected), events)
    }

    @Test
    fun shareFails_showsMessage() = runTest {
        repository.documents.value = listOf(testDocument(id = 3))
        repository.shareError = DocumentError.Storage(IOException("gone"))
        observeState()
        val events = collectEvents()

        viewModel.onShareClick(3)

        assertEquals(listOf(HomeEvent.ShowMessage(HomeMessage.ShareFailed)), events)
    }

    @Test
    fun rename_updatesList() = runTest {
        repository.documents.value = listOf(testDocument(id = 3))
        observeState()

        viewModel.onRename(3, "Contrato")

        assertEquals("Contrato", viewModel.uiState.value.documents.single().name)
    }

    @Test
    fun renameToBlankName_showsInvalidNameMessage() = runTest {
        repository.documents.value = listOf(testDocument(id = 3))
        val events = collectEvents()

        viewModel.onRename(3, "   ")

        assertEquals(listOf(HomeEvent.ShowMessage(HomeMessage.InvalidName)), events)
    }

    @Test
    fun deleteConfirmed_removesFromList() = runTest {
        repository.documents.value = listOf(testDocument(id = 3), testDocument(id = 4))
        observeState()

        viewModel.onDeleteConfirmed(3)

        assertEquals(listOf(4L), viewModel.uiState.value.documents.map { it.id })
    }

    @Test
    fun deleteFails_showsMessage() = runTest {
        repository.documents.value = listOf(testDocument(id = 3))
        repository.deleteError = DocumentError.Storage(IOException("busy"))
        val events = collectEvents()

        viewModel.onDeleteConfirmed(3)

        assertEquals(listOf(HomeEvent.ShowMessage(HomeMessage.DeleteFailed)), events)
    }
}
