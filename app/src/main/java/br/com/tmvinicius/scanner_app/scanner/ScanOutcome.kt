package br.com.tmvinicius.scanner_app.scanner

import br.com.tmvinicius.scanner_app.domain.model.ScannedPdf

/** Como terminou uma tentativa de escanear. */
sealed interface ScanOutcome {

    /** O usuário confirmou o recorte e o scanner entregou o PDF. */
    data class Scanned(val pdf: ScannedPdf) : ScanOutcome

    /** O usuário voltou da câmera ou do recorte: nada deve ser criado. */
    data object Cancelled : ScanOutcome

    /** O scanner não abriu ou não devolveu um PDF. */
    data class Failed(val reason: ScanFailure, val cause: Throwable? = null) : ScanOutcome
}

enum class ScanFailure {
    /** O módulo do scanner ainda não foi baixado pelo Google Play services (primeiro uso sem internet). */
    ModuleUnavailable,

    /** Qualquer outra falha (sem Google Play services, resultado sem PDF etc.). */
    Unknown,
}
