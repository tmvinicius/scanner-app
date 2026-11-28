package br.com.tmvinicius.scanner_app.ui.settings

import br.com.tmvinicius.scanner_app.domain.model.AppSettings
import br.com.tmvinicius.scanner_app.domain.model.ThemeMode
import br.com.tmvinicius.scanner_app.domain.repository.Clock
import br.com.tmvinicius.scanner_app.domain.usecase.ObserveSettings
import br.com.tmvinicius.scanner_app.domain.usecase.SetFileNamePrefix
import br.com.tmvinicius.scanner_app.domain.usecase.SetThemeMode
import br.com.tmvinicius.scanner_app.testutil.FakeSettingsRepository
import br.com.tmvinicius.scanner_app.testutil.MainDispatcherRule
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
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val now = 1_796_390_100_000
    private val repository = FakeSettingsRepository(AppSettings(ThemeMode.DARK, "Contrato"))

    // Criado só quando o teste roda, depois que a MainDispatcherRule trocou o Dispatchers.Main.
    private val viewModel by lazy {
        SettingsViewModel(
            ObserveSettings(repository),
            SetThemeMode(repository),
            SetFileNamePrefix(repository),
            Clock { now },
        )
    }

    private fun TestScope.observeState() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }

    private fun TestScope.collectEvents(): List<SettingsEvent> {
        val events = mutableListOf<SettingsEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.collect(events::add) }
        return events
    }

    @Test
    fun beforeFirstLoad_isLoading() {
        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun showsSavedPreferences_andCurrentTimeForPreview() = runTest {
        observeState()

        assertEquals(
            SettingsUiState(themeMode = ThemeMode.DARK, fileNamePrefix = "Contrato", nowMillis = now, isLoading = false),
            viewModel.uiState.value,
        )
    }

    @Test
    fun selectingTheme_savesIt() = runTest {
        observeState()

        viewModel.onThemeModeSelected(ThemeMode.LIGHT)

        assertEquals(ThemeMode.LIGHT, viewModel.uiState.value.themeMode)
    }

    @Test
    fun prefix_isSanitized_andBlankFallsBackToDefault() = runTest {
        observeState()

        viewModel.onFileNamePrefixChanged("Nota/fiscal")
        assertEquals("Nota_fiscal", viewModel.uiState.value.fileNamePrefix)

        viewModel.onFileNamePrefixChanged("   ")
        assertEquals("Documento", viewModel.uiState.value.fileNamePrefix)
    }

    @Test
    fun saveFails_showsMessage_andKeepsPreviousValue() = runTest {
        repository.failWrites = true
        observeState()
        val events = collectEvents()

        viewModel.onThemeModeSelected(ThemeMode.LIGHT)

        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)
        assertEquals(listOf(SettingsEvent.SaveFailed), events)
    }
}
