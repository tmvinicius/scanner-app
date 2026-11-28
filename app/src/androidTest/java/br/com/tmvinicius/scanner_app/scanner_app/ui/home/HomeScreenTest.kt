package br.com.tmvinicius.scanner_app.ui.home

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import br.com.tmvinicius.scanner_app.R
import br.com.tmvinicius.scanner_app.ui.components.RENAME_FIELD_TAG
import br.com.tmvinicius.scanner_app.ui.sample.SampleDocuments
import br.com.tmvinicius.scanner_app.ui.theme.ScannerTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun setHomeScreen(
        uiState: HomeUiState = HomeUiState(),
        onScanClick: () -> Unit = {},
        onDocumentClick: (Long) -> Unit = {},
        onSettingsClick: () -> Unit = {},
        onShareClick: (Long) -> Unit = {},
        onRename: (Long, String) -> Unit = { _, _ -> },
        onDeleteConfirmed: (Long) -> Unit = {},
    ) {
        composeRule.setContent {
            ScannerTheme {
                HomeScreen(
                    uiState = uiState,
                    onScanClick = onScanClick,
                    onDocumentClick = onDocumentClick,
                    onSettingsClick = onSettingsClick,
                    onShareClick = onShareClick,
                    onRename = onRename,
                    onDeleteConfirmed = onDeleteConfirmed,
                )
            }
        }
    }

    @Test
    fun emptyState_showsMessageAndScanButton() {
        setHomeScreen()

        composeRule.onNodeWithText(context.getString(R.string.home_empty_message)).assertIsDisplayed()
        scanButton().assertIsDisplayed()
    }

    @Test
    fun scanButton_click_invokesCallback() {
        var clicked = false
        setHomeScreen(onScanClick = { clicked = true })

        scanButton().performClick()

        assertTrue(clicked)
    }

    @Test
    fun withDocuments_showsListInsteadOfEmptyState() {
        setHomeScreen(uiState = HomeUiState(documents = SampleDocuments.items))

        SampleDocuments.items.forEach { composeRule.onNodeWithText(it.name).assertIsDisplayed() }
        composeRule.onNodeWithText(context.getString(R.string.home_empty_message)).assertDoesNotExist()
    }

    @Test
    fun documentClick_passesDocumentId() {
        val target = SampleDocuments.items[1]
        var clickedId: Long? = null
        setHomeScreen(
            uiState = HomeUiState(documents = SampleDocuments.items),
            onDocumentClick = { clickedId = it },
        )

        composeRule.onNodeWithText(target.name).performClick()

        assertEquals(target.id, clickedId)
    }

    @Test
    fun settingsButton_click_invokesCallback() {
        var clicked = false
        setHomeScreen(onSettingsClick = { clicked = true })

        composeRule.onNodeWithContentDescription(context.getString(R.string.action_settings)).performClick()

        assertTrue(clicked)
    }

    /** O botão Escanear, encontrado como o TalkBack o anuncia: clicável e com a descrição "Escanear". */
    private fun scanButton(): SemanticsNodeInteraction = composeRule.onNode(
        hasClickAction() and hasContentDescription(context.getString(R.string.action_scan)),
    )

    // --- Menu rápido ---

    private val target = SampleDocuments.items[1]

    private fun openQuickMenu() {
        composeRule.onNodeWithContentDescription(context.getString(R.string.document_more_options, target.name))
            .performClick()
    }

    @Test
    fun quickMenu_share_passesDocumentId() {
        var sharedId: Long? = null
        setHomeScreen(uiState = HomeUiState(documents = SampleDocuments.items), onShareClick = { sharedId = it })

        openQuickMenu()
        composeRule.onNodeWithText(context.getString(R.string.action_share)).performClick()

        assertEquals(target.id, sharedId)
    }

    @Test
    fun quickMenu_rename_confirmsNewNameInDialog() {
        var renamed: Pair<Long, String>? = null
        setHomeScreen(
            uiState = HomeUiState(documents = SampleDocuments.items),
            onRename = { id, name -> renamed = id to name },
        )

        openQuickMenu()
        composeRule.onNodeWithText(context.getString(R.string.action_rename)).performClick()
        composeRule.onNodeWithTag(RENAME_FIELD_TAG).performTextReplacement("Contrato")
        composeRule.onNodeWithText(context.getString(R.string.action_save)).performClick()

        assertEquals(target.id to "Contrato", renamed)
    }

    @Test
    fun quickMenu_delete_onlyAfterConfirmation() {
        var deletedId: Long? = null
        setHomeScreen(uiState = HomeUiState(documents = SampleDocuments.items), onDeleteConfirmed = { deletedId = it })

        openQuickMenu()
        composeRule.onNodeWithText(context.getString(R.string.action_delete)).performClick()
        assertNull("Excluiu antes da confirmação", deletedId)

        // No diálogo, o botão de confirmar é o único "Excluir" que sobra na tela.
        composeRule.onNodeWithText(context.getString(R.string.action_delete)).performClick()

        assertEquals(target.id, deletedId)
    }
}
