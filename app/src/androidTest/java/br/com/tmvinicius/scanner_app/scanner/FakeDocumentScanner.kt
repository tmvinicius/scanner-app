package br.com.tmvinicius.scanner_app.scanner

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import javax.inject.Inject
import javax.inject.Singleton

/** Scanner dos testes: devolve na hora o resultado configurado em [nextOutcome], sem câmera. */
@Singleton
class FakeDocumentScanner @Inject constructor() : DocumentScanner {

    var nextOutcome: ScanOutcome = ScanOutcome.Cancelled

    /** Quantas vezes o scanner foi aberto. */
    var launchCount = 0
        private set

    @Composable
    override fun rememberLauncher(onOutcome: (ScanOutcome) -> Unit): () -> Unit {
        val currentOnOutcome by rememberUpdatedState(onOutcome)
        return remember {
            {
                launchCount++
                currentOnOutcome(nextOutcome)
            }
        }
    }
}

/** Scanner dos testes: devolve na hora o resultado configurado em [nextOutcome], sem câmera. */
@Singleton
class FakeDocumentScanner @Inject constructor() : DocumentScanner {

    var nextOutcome: ScanOutcome = ScanOutcome.Cancelled

    /** Quantas vezes o scanner foi aberto. */
    var launchCount = 0
        private set

    @Composable
    override fun rememberLauncher(onOutcome: (ScanOutcome) -> Unit): () -> Unit {
        val currentOnOutcome by rememberUpdatedState(onOutcome)
        return remember {
            {
                launchCount++
                currentOnOutcome(nextOutcome)
            }
        }
    }
}