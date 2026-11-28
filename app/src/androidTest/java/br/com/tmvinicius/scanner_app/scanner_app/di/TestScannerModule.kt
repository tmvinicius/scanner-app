package br.com.tmvinicius.scanner_app.di

import br.com.tmvinicius.scanner_app.scanner.DocumentScanner
import br.com.tmvinicius.scanner_app.scanner.FakeDocumentScanner
import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn

/** Troca o ML Kit pelo [FakeDocumentScanner] em todos os testes com Hilt. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [ScannerModule::class])
abstract class TestScannerModule {

    @Binds
    abstract fun bindDocumentScanner(fake: FakeDocumentScanner): DocumentScanner
}
