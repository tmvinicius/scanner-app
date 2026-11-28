package br.com.tmvinicius.scanner_app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.tmvinicius.scanner_app.domain.model.ThemeMode
import br.com.tmvinicius.scanner_app.scanner.DocumentScanner
import br.com.tmvinicius.scanner_app.scanner.LocalDocumentScanner
import br.com.tmvinicius.scanner_app.ui.main.MainViewModel
import br.com.tmvinicius.scanner_app.ui.navigation.ScannerNavHost
import br.com.tmvinicius.scanner_app.ui.theme.ScannerTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Única Activity do app: aplica o tema escolhido e hospeda a navegação entre as telas Compose. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var documentScanner: DocumentScanner

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        // Segura a splash até a preferência de tema ser lida (leva milissegundos).
        splashScreen.setKeepOnScreenCondition { viewModel.themeMode.value == null }
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val darkTheme = themeMode.isDark()
            SystemBarsFollowTheme(darkTheme)
            ScannerTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(LocalDocumentScanner provides documentScanner) {
                    ScannerNavHost()
                }
            }
        }
    }

    /** Ícones da barra de status e de navegação claros ou escuros conforme o tema do app (não o do sistema). */
    @Composable
    private fun SystemBarsFollowTheme(darkTheme: Boolean) {
        DisposableEffect(darkTheme) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { darkTheme },
            )
            onDispose {}
        }
    }

    private companion object {
        // Mesmos véus que o enableEdgeToEdge() usa por padrão na barra de navegação de 3 botões.
        val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}

@Composable
private fun ThemeMode?.isDark(): Boolean = when (this) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM, null -> isSystemInDarkTheme()
}
