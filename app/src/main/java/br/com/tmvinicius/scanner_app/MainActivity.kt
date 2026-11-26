package br.com.tmvinicius.scanner_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import br.com.tmvinicius.scanner_app.scanner.DocumentScanner
import br.com.tmvinicius.scanner_app.scanner.LocalDocumentScanner
import br.com.tmvinicius.scanner_app.ui.navigation.ScannerNavHost
import br.com.tmvinicius.scanner_app.ui.theme.ScannerTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Única Activity do app: aplica o tema e hospeda a navegação entre as telas Compose. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var documentScanner: DocumentScanner

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ScannerTheme {
                CompositionLocalProvider(LocalDocumentScanner provides documentScanner) {
                    ScannerNavHost()
                }
            }
        }
    }
}
