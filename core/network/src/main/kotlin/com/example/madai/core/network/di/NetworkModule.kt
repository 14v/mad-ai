package com.example.madai.core.network.di

import com.example.madai.core.network.BreezeNetworkDataSource
import com.example.madai.core.network.BuildConfig
import com.example.madai.core.network.ktor.BreezeJson
import com.example.madai.core.network.ktor.KtorBreezeNetwork
import com.example.madai.core.network.ktor.createHttpClient
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.logging.Logger
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import timber.log.Timber

@Module
@InstallIn(SingletonComponent::class)
internal interface NetworkModule {

    @Binds
    fun bindsNetworkDataSource(impl: KtorBreezeNetwork): BreezeNetworkDataSource

    companion object {
        @Provides
        @Singleton
        fun providesJson(): Json = BreezeJson

        @Provides
        @Singleton
        fun providesHttpClient(json: Json): HttpClient = createHttpClient(
            engine = OkHttp.create(),
            json = json,
            logger = if (BuildConfig.DEBUG) {
                object : Logger {
                    override fun log(message: String) = Timber.tag("Ktor").d(message)
                }
            } else {
                null
            },
        )
    }
}
