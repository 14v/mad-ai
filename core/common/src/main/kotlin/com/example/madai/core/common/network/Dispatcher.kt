package com.example.madai.core.common.network

import javax.inject.Qualifier

/**
 * Selects which [kotlinx.coroutines.CoroutineDispatcher] Hilt injects.
 * Injected rather than hardcoded so tests can replace it.
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class Dispatcher(val dispatcher: BreezeDispatchers)

enum class BreezeDispatchers { Default, IO }
