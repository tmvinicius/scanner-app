package br.com.tmvinicius.scanner_app.scanner

import androidx.compose.runtime.Composable

/**
 * Abre a câmera e o recorte de documentos. Isola o ML Kit para que os testes usem um fake
 * (o fluxo de câmera do Google Play services não roda em testes).
 */
interface DocumentScanner {

    /**
     * Prepara o lançamento do scanner na composição atual e devolve a função que o abre.
     * O resultado de cada tentativa chega em [onOutcome].
     */
    @Composable
    fun rememberLauncher(onOutcome: (ScanOutcome) -> Unit): () -> Unit
}
