package com.example.madai.core.common.di

import com.example.madai.core.common.network.BreezeDispatchers.Default
import com.example.madai.core.common.network.Dispatcher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * Scope that lives as long as the app process; for work that must outlive a screen.
 *
 * `viewModelScope` and `lifecycleScope` are cancelled with their screen, which would stop app-wide
 * singletons such as DataStore. Neither Hilt nor coroutines has an injectable scope for this, and
 * `GlobalScope` is hardcoded, so tests can't replace or cancel it.
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
internal object CoroutineScopesModule {
    @Provides
    @Singleton
    @ApplicationScope
    fun providesCoroutineScope(@Dispatcher(Default) dispatcher: CoroutineDispatcher): CoroutineScope =
        CoroutineScope(SupervisorJob() + dispatcher)
}
