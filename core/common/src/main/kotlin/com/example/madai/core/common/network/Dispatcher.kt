package com.example.madai.core.common.network

import javax.inject.Qualifier

/** Qualifier for injecting [kotlinx.coroutines.CoroutineDispatcher]s so tests can swap them. */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class Dispatcher(val dispatcher: BreezeDispatchers)

enum class BreezeDispatchers { Default, IO }
