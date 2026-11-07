package com.example.madai.core.network.ktor

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Builds the shared [HttpClient]. The engine is a parameter so tests can pass a `MockEngine`
 * and still exercise the exact production configuration.
 */
internal fun createHttpClient(
    engine: HttpClientEngine,
    json: Json,
    logger: Logger? = null,
    config: HttpClientConfig<*>.() -> Unit = {},
): HttpClient = HttpClient(engine) {
    expectSuccess = true
    install(ContentNegotiation) { json(json) }
    install(HttpTimeout) {
        connectTimeoutMillis = 10_000
        requestTimeoutMillis = 20_000
    }
    install(HttpRequestRetry) {
        retryOnServerErrors(maxRetries = 2)
        exponentialDelay()
    }
    if (logger != null) {
        install(Logging) {
            this.logger = logger
            level = LogLevel.INFO
        }
    }
    config()
}

internal val BreezeJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}
