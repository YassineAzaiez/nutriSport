package com.example.domain

import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

sealed interface Result<out T> {
    data class Success<out T>(val data: T) : Result<T>

    sealed interface Error : Result<Nothing> {
        data object NotFound : Error
        data object PermissionDenied : Error
        data object Network : Error
        data object Timeout : Error
        data class Unknown(val message: String? = null) : Error
    }
}

// Any failure of the block becomes a result and is retried. Cancellation is rethrown.
@Suppress("TooGenericExceptionCaught")
suspend fun <T> retryWithExponentialBackoff(
    maxRetries: Int = 3,
    initialDelayMs: Long = 500L,
    factor: Double = 2.0,
    block: suspend () -> Result<T>
): Result<T> {
    var currentDelayMs = initialDelayMs
    var retryCount = 0

    while (true) {
        val result = try {
            block()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.Error.Unknown(e.message)
        }

        if ((result is Result.Success) || (retryCount >= maxRetries)) {
            return result
        }

        retryCount++
        delay(currentDelayMs.milliseconds)
        currentDelayMs = (currentDelayMs * factor).toLong()
    }
}
