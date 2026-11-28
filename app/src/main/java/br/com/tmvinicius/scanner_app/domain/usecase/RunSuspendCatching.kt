package br.com.tmvinicius.scanner_app.domain.usecase

import kotlin.coroutines.cancellation.CancellationException

/** Como [runCatching], mas sem engolir o cancelamento da coroutine. */
internal suspend fun <T> runSuspendCatching(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
