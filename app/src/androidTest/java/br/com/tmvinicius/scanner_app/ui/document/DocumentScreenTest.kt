package br.com.tmvinicius.scanner_app.ui.document

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DocumentScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val document = SampleDocuments.items.first()

    private fun string(id: Int) = context.getString(id)

    private fun setDocumentScreen(
        uiState: DocumentUiState = DocumentUiState(document = document),
        onShareClick: () -> Unit = {},
        onSaveClick: (String) -> Unit = {},
        onOpenWithClick: () -> Unit = {},
        onRename: (String) -> Unit = {},
        onDeleteConfirmed: () -> Unit = {},
    ) {
        composeRule.setContent {
            ScannerTheme {
                DocumentScreen(
                    uiState = uiState,
                    onBack = {},
                    onShareClick = onShareClick,
                    onSaveClick = onSaveClick,
                    onOpenWithClick = onOpenWithClick,
                    onRename = onRename,
                    onDeleteConfirmed = onDeleteConfirmed,
                )
            }
        }
    }

    @Test
    fun showsNameSizeAndActions() {
        setDocumentScreen()

        composeRule.onAllNodesWithText(document.name).onFirst().assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.action_share)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.action_save_to_device)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.action_open_with)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.action_delete)).assertIsDisplayed()
        // "Tamanho: ..." aparece antes de compartilhar.
        composeRule.onNodeWithText(context.getString(R.string.document_size, ""), substring = true).assertIsDisplayed()
    }

    @Test
    fun actionButtons_invokeCallbacks() {
        var shared = false
        var savedName: String? = null
        var opened = false
        setDocumentScreen(
            onShareClick = { shared = true },
            onSaveClick = { savedName = it },
            onOpenWithClick = { opened = true },
        )

        composeRule.onNodeWithText(string(R.string.action_share)).performClick()
        composeRule.onNodeWithText(string(R.string.action_save_to_device)).performClick()
        composeRule.onNodeWithText(string(R.string.action_open_with)).performClick()

        assertTrue(shared)
        assertEquals(document.name, savedName)
        assertTrue(opened)
    }

    @Test
    fun delete_asksForConfirmation() {
        var deleted = false
        setDocumentScreen(onDeleteConfirmed = { deleted = true })

        composeRule.onNodeWithText(string(R.string.action_delete)).performClick()
        composeRule.onNodeWithText(string(R.string.delete_title)).assertIsDisplayed()
        assertFalse("Excluiu antes da confirmação", deleted)

        composeRule.onNodeWithText(string(R.string.action_cancel)).performClick()
        assertFalse(deleted)

        composeRule.onNodeWithText(string(R.string.action_delete)).performClick()
        // Com o diálogo aberto há dois "Excluir": o da tela e o de confirmar, dentro do diálogo.
        composeRule.onNode(hasText(string(R.string.action_delete)) and hasAnyAncestor(isDialog())).performClick()
        assertTrue(deleted)
    }

    @Test
    fun rename_sendsNewName() {
        var newName: String? = null
        setDocumentScreen(onRename = { newName = it })

        composeRule.onNodeWithContentDescription(string(R.string.action_rename)).performClick()
        composeRule.onNodeWithTag(RENAME_FIELD_TAG).performTextReplacement("Contrato de aluguel")
        composeRule.onNodeWithText(string(R.string.action_save)).performClick()

        assertEquals("Contrato de aluguel", newName)
    }

    @Test
    fun rename_blankName_cannotBeSaved() {
        setDocumentScreen()

        composeRule.onNodeWithContentDescription(string(R.string.action_rename)).performClick()
        composeRule.onNodeWithTag(RENAME_FIELD_TAG).performTextReplacement("   ")

        composeRule.onNodeWithText(string(R.string.action_save)).assertIsNotEnabled()
        composeRule.onNodeWithText(string(R.string.rename_empty_error)).assertIsDisplayed()
    }

    @Test
    fun missingDocument_showsNotFound() {
        setDocumentScreen(uiState = DocumentUiState(document = null))

        composeRule.onNodeWithText(string(R.string.document_not_found)).assertIsDisplayed()
    }
}
