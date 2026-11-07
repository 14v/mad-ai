package com.example.madai.core.common.result

import kotlin.coroutines.cancellation.CancellationException

/**
 * Like [runCatching], but rethrows [CancellationException] so structured concurrency keeps working.
 * Use it wherever a suspend call's failure should become a value instead of an exception.
 */
suspend inline fun <T> suspendRunCatching(crossinline block: suspend () -> T): kotlin.Result<T> = try {
    kotlin.Result.success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (@Suppress("TooGenericExceptionCaught") throwable: Throwable) {
    kotlin.Result.failure(throwable)
}
