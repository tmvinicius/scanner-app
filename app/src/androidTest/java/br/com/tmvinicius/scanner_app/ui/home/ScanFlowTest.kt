package br.com.tmvinicius.scanner_app.ui.home

import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.tmvinicius.scanner_app.MainActivity
import br.com.tmvinicius.scanner_app.R
import br.com.tmvinicius.scanner_app.data.local.DocumentDao
import br.com.tmvinicius.scanner_app.domain.model.DocumentNaming
import br.com.tmvinicius.scanner_app.domain.model.ScannedPdf
import br.com.tmvinicius.scanner_app.scanner.FakeDocumentScanner
import br.com.tmvinicius.scanner_app.scanner.ScanFailure
import br.com.tmvinicius.scanner_app.scanner.ScanOutcome
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Fluxo Escanear com o app de verdade e um scanner falso: o resultado passa pelo ViewModel,
 * pelo repositório (cópia real do arquivo) e pelo banco em memória do TestDatabaseModule.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class ScanFlowTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var fakeScanner: FakeDocumentScanner

    @Inject
    lateinit var documentDao: DocumentDao

    private val activity get() = composeRule.activity
    private val scanSource by lazy { File(activity.cacheDir, "scan-flow-test.pdf") }

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @After
    fun tearDown() {
        // O repositório copia de verdade para filesDir/documentos; não deixa sobras entre testes.
        File(activity.filesDir, "documentos").deleteRecursively()
        scanSource.delete()
    }

    private fun string(id: Int) = activity.getString(id)

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun clickScan() {
        composeRule.onNode(hasClickAction() and hasContentDescription(string(R.string.action_scan))).performClick()
    }

    private fun savedDocuments() = runBlocking { documentDao.observeAll().first() }

    @Test
    fun scanConfirmed_savesPdf_andOpensDocument() {
        scanSource.writeBytes("%PDF-1.7 escaneamento de teste".toByteArray())
        fakeScanner.nextOutcome = ScanOutcome.Scanned(
            ScannedPdf(sourceUri = Uri.fromFile(scanSource).toString(), pageCount = 1),
        )

        clickScan()
        waitForText(string(R.string.action_share))

        val saved = savedDocuments().single()
        assertTrue(saved.name.startsWith("${DocumentNaming.DEFAULT_PREFIX}_"))
        assertEquals(scanSource.length(), File(saved.filePath).length())
        // O nome aparece no título e no conteúdo da tela Documento.
        composeRule.onAllNodesWithText(saved.name).onFirst().assertIsDisplayed()
    }

    @Test
    fun scanCancelled_staysOnHome_withoutCreatingAnything() {
        fakeScanner.nextOutcome = ScanOutcome.Cancelled

        clickScan()

        assertEquals(1, fakeScanner.launchCount)
        waitForText(string(R.string.home_empty_message))
        assertTrue(savedDocuments().isEmpty())
    }

    @Test
    fun scannerModuleUnavailable_asksToConnectOnce() {
        fakeScanner.nextOutcome = ScanOutcome.Failed(ScanFailure.ModuleUnavailable)

        clickScan()

        waitForText(string(R.string.scanner_unavailable))
        assertTrue(savedDocuments().isEmpty())
    }
}
