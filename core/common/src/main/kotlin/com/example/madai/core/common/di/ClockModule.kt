package com.example.madai.core.common.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlin.time.Clock

/** Time is a dependency: injecting [Clock] makes staleness and timestamps deterministic in tests. */
@Module
@InstallIn(SingletonComponent::class)
internal object ClockModule {
    @Provides
    fun providesClock(): Clock = Clock.System
}
