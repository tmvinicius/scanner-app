package br.com.tmvinicius.scanner_app.ui.main

import br.com.tmvinicius.scanner_app.domain.model.AppSettings
import br.com.tmvinicius.scanner_app.domain.model.ThemeMode
import br.com.tmvinicius.scanner_app.domain.repository.SettingsRepository
import br.com.tmvinicius.scanner_app.domain.usecase.ObserveSettings
import br.com.tmvinicius.scanner_app.testutil.FakeSettingsRepository
import br.com.tmvinicius.scanner_app.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun themeMode_followsSettings() = runTest {
        val repository = FakeSettingsRepository(AppSettings(themeMode = ThemeMode.DARK))
        val viewModel = MainViewModel(ObserveSettings(repository))

        assertEquals(ThemeMode.DARK, viewModel.themeMode.value)

        repository.setThemeMode(ThemeMode.LIGHT)
        assertEquals(ThemeMode.LIGHT, viewModel.themeMode.value)
    }

    @Test
    fun beforeSettingsAreRead_themeModeIsNull() = runTest {
        // Preferências que ainda não chegaram: a splash screen continua na tela.
        val slowRepository = object : SettingsRepository {
            override val settings = MutableSharedFlow<AppSettings>()
            override suspend fun setThemeMode(themeMode: ThemeMode) = Unit
            override suspend fun setFileNamePrefix(prefix: String) = Unit
        }

        val viewModel = MainViewModel(ObserveSettings(slowRepository))

        assertNull(viewModel.themeMode.value)
    }
}
