package br.com.tmvinicius.scanner_app

import android.app.Application
import android.content.Context
import br.com.tmvinicius.scanner_app.ui.image.PdfPage
import br.com.tmvinicius.scanner_app.ui.image.PdfPageFetcher
import br.com.tmvinicius.scanner_app.ui.image.PdfPageKeyer
import coil3.ImageLoader
import coil3.SingletonImageLoader
import dagger.hilt.android.HiltAndroidApp

/**
 * Ponto de entrada da aplicação; inicializa o grafo de dependências do Hilt e configura o Coil
 * para desenhar miniaturas de PDF (sem nenhum carregamento pela rede).
 */
@HiltAndroidApp
class ScannerApp : Application(), SingletonImageLoader.Factory {

    override fun newImageLoader(context: Context): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                add(PdfPageFetcher.Factory(), PdfPage::class)
                add(PdfPageKeyer(), PdfPage::class)
            }
            .build()
}
