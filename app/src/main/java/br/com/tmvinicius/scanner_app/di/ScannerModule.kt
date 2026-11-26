package br.com.tmvinicius.scanner_app.di

import br.com.tmvinicius.scanner_app.scanner.DocumentScanner
import br.com.tmvinicius.scanner_app.scanner.DocumentScannerLauncher
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Scanner do ML Kit. Nos testes instrumentados é trocado por um fake. */
@Module
@InstallIn(SingletonComponent::class)
abstract class ScannerModule {

    @Binds
    abstract fun bindDocumentScanner(impl: DocumentScannerLauncher): DocumentScanner
}
