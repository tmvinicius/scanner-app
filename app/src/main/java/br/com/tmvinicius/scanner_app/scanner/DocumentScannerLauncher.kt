package br.com.tmvinicius.scanner_app.scanner

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import br.com.tmvinicius.scanner_app.domain.model.ScannedPdf
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import javax.inject.Inject

/**
 * [DocumentScanner] com o ML Kit Document Scanner. Toda a configuração do scanner fica aqui.
 *
 * A câmera e o recorte rodam dentro do Google Play services, por isso o app não pede
 * permissão de câmera nem de armazenamento.
 */
class DocumentScannerLauncher @Inject constructor() : DocumentScanner {

    private val options = GmsDocumentScannerOptions.Builder()
        .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_BASE)
        .setPageLimit(MAX_PAGES)
        .setGalleryImportAllowed(false)
        .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_PDF)
        .build()

    @Composable
    override fun rememberLauncher(onOutcome: (ScanOutcome) -> Unit): () -> Unit {
        val activity = LocalActivity.current
        val currentOnOutcome by rememberUpdatedState(onOutcome)
        val resultLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult(),
        ) { result ->
            currentOnOutcome(parseResult(result.resultCode, result.data))
        }

        return remember(activity, resultLauncher) {
            launch@{
                if (activity == null) {
                    currentOnOutcome(ScanOutcome.Failed(ScanFailure.Unknown))
                    return@launch
                }
                GmsDocumentScanning.getClient(options)
                    .getStartScanIntent(activity)
                    .addOnSuccessListener { intentSender ->
                        resultLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
                    }
                    .addOnFailureListener { error ->
                        currentOnOutcome(ScanOutcome.Failed(error.toScanFailure(), error))
                    }
            }
        }
    }

    private fun parseResult(resultCode: Int, data: Intent?): ScanOutcome {
        if (resultCode != Activity.RESULT_OK) return ScanOutcome.Cancelled
        val pdf = GmsDocumentScanningResult.fromActivityResultIntent(data)?.pdf
            ?: return ScanOutcome.Failed(ScanFailure.Unknown)
        return ScanOutcome.Scanned(ScannedPdf(sourceUri = pdf.uri.toString(), pageCount = pdf.pageCount))
    }

    private fun Exception.toScanFailure(): ScanFailure =
        if (this is MlKitException && errorCode == MlKitException.UNAVAILABLE) {
            ScanFailure.ModuleUnavailable
        } else {
            ScanFailure.Unknown
        }

    companion object {
        /** Páginas por documento. Na v1 é uma; a v1.1 (várias páginas) só muda este valor. */
        const val MAX_PAGES = 1
    }
}
