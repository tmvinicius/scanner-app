package br.com.tmvinicius.scanner_app.ui.accessibility

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.tmvinicius.scanner_app.domain.model.ThemeMode
import br.com.tmvinicius.scanner_app.ui.document.DocumentScreen
import br.com.tmvinicius.scanner_app.ui.document.DocumentUiState
import br.com.tmvinicius.scanner_app.ui.home.HomeScreen
import br.com.tmvinicius.scanner_app.ui.home.HomeUiState
import br.com.tmvinicius.scanner_app.ui.sample.SampleDocuments
import br.com.tmvinicius.scanner_app.ui.settings.SettingsScreen
import br.com.tmvinicius.scanner_app.ui.settings.SettingsUiState
import br.com.tmvinicius.scanner_app.ui.theme.ScannerTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Passa o Accessibility Test Framework do Google em cada tela, nos temas claro e escuro:
 * alvo de toque menor que 48 dp, contraste baixo, elemento clicável sem rótulo etc. fazem o
 * teste falhar com a explicação do problema.
 */
@RunWith(AndroidJUnit4::class)
class AccessibilityChecksTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        composeRule.enableAccessibilityChecks()
    }

    private fun check(darkTheme: Boolean, content: @Composable () -> Unit) {
        composeRule.setContent {
            // Paleta própria (sem cores dinâmicas) para o contraste checado ser sempre o mesmo.
            ScannerTheme(darkTheme = darkTheme, dynamicColor = false, content = content)
        }
        composeRule.onRoot().tryPerformAccessibilityChecks()
    }

    @Composable
    private fun Home(uiState: HomeUiState) = HomeScreen(
        uiState = uiState,
        onScanClick = {},
        onDocumentClick = {},
        onSettingsClick = {},
        onShareClick = {},
        onRename = { _, _ -> },
        onDeleteConfirmed = {},
    )

    @Composable
    private fun Document() = DocumentScreen(
        uiState = DocumentUiState(document = SampleDocuments.items.first()),
        onBack = {},
        onShareClick = {},
        onSaveClick = {},
        onOpenWithClick = {},
        onRename = {},
        onDeleteConfirmed = {},
    )

    @Composable
    private fun Settings() = SettingsScreen(
        uiState = SettingsUiState(themeMode = ThemeMode.SYSTEM, nowMillis = 1_796_390_100_000),
        versionName = "0.1.0",
        onBack = {},
        onThemeModeSelected = {},
        onFileNamePrefixChanged = {},
        onOpenPrivacyPolicy = null,
    )

    @Test fun homeEmpty_light() = check(darkTheme = false) { Home(HomeUiState()) }

    @Test fun homeEmpty_dark() = check(darkTheme = true) { Home(HomeUiState()) }

    @Test fun homeWithDocuments_light() = check(darkTheme = false) { Home(HomeUiState(documents = SampleDocuments.items)) }

    @Test fun homeWithDocuments_dark() = check(darkTheme = true) { Home(HomeUiState(documents = SampleDocuments.items)) }

    @Test fun document_light() = check(darkTheme = false) { Document() }

    @Test fun document_dark() = check(darkTheme = true) { Document() }

    @Test fun settings_light() = check(darkTheme = false) { Settings() }

    @Test fun settings_dark() = check(darkTheme = true) { Settings() }
}
