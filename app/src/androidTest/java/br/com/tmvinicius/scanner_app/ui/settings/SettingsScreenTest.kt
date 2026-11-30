package br.com.tmvinicius.scanner_app.ui.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import br.com.tmvinicius.scanner_app.R
import br.com.tmvinicius.scanner_app.domain.model.DocumentNaming
import br.com.tmvinicius.scanner_app.domain.model.ThemeMode
import br.com.tmvinicius.scanner_app.ui.theme.ScannerTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val now = 1_796_390_100_000

    private fun string(id: Int) = context.getString(id)

    private fun setSettingsScreen(
        uiState: SettingsUiState = SettingsUiState(themeMode = ThemeMode.SYSTEM, fileNamePrefix = "Documento", nowMillis = now),
        onThemeModeSelected: (ThemeMode) -> Unit = {},
        onFileNamePrefixChanged: (String) -> Unit = {},
        onOpenPrivacyPolicy: (() -> Unit)? = null,
    ) {
        composeRule.setContent {
            ScannerTheme {
                SettingsScreen(
                    uiState = uiState,
                    versionName = "9.8.7",
                    onBack = {},
                    onThemeModeSelected = onThemeModeSelected,
                    onFileNamePrefixChanged = onFileNamePrefixChanged,
                    onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                )
            }
        }
    }

    @Test
    fun showsCurrentTheme_fileNamePreview_andVersion() {
        setSettingsScreen(uiState = SettingsUiState(themeMode = ThemeMode.DARK, fileNamePrefix = "Contrato", nowMillis = now))

        composeRule.onNodeWithText(string(R.string.theme_dark)).assertIsSelected()
        composeRule.onNodeWithText(DocumentNaming.fileName(DocumentNaming.defaultName("Contrato", now))).assertIsDisplayed()
        composeRule.onNodeWithText("9.8.7").assertIsDisplayed()
    }

    @Test
    fun selectingTheme_reportsChoice() {
        var selected: ThemeMode? = null
        setSettingsScreen(onThemeModeSelected = { selected = it })

        composeRule.onNodeWithText(string(R.string.theme_light)).performClick()

        assertEquals(ThemeMode.LIGHT, selected)
    }

    @Test
    fun prefixDialog_showsLivePreview_andSaves() {
        var savedPrefix: String? = null
        setSettingsScreen(onFileNamePrefixChanged = { savedPrefix = it })

        composeRule.onNodeWithText(string(R.string.settings_file_name)).performClick()
        composeRule.onNodeWithTag(PREFIX_FIELD_TAG).performTextReplacement("Recibo")

        val example = context.getString(
            R.string.settings_file_name_example,
            DocumentNaming.fileName(DocumentNaming.defaultName("Recibo", now)),
        )
        composeRule.onNodeWithText(example).assertIsDisplayed()

        composeRule.onNodeWithText(string(R.string.action_save)).performClick()
        assertEquals("Recibo", savedPrefix)
    }

    @Test
    fun privacyPolicy_showsSummary_withoutLinkUntilPublished() {
        setSettingsScreen(onOpenPrivacyPolicy = null)

        composeRule.onNodeWithText(string(R.string.settings_privacy_policy)).performClick()

        composeRule.onNodeWithText(string(R.string.privacy_policy_text)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.settings_privacy_open_full)).assertDoesNotExist()
    }

    @Test
    fun privacyPolicy_withPublishedUrl_offersFullPolicy() {
        var opened = false
        setSettingsScreen(onOpenPrivacyPolicy = { opened = true })

        composeRule.onNodeWithText(string(R.string.settings_privacy_policy)).performClick()
        composeRule.onNodeWithText(string(R.string.settings_privacy_open_full)).performClick()

        assertTrue(opened)
    }
}
