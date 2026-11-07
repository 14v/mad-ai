package com.example.madai.sync.work.di

import com.example.madai.core.data.util.SyncManager
import com.example.madai.sync.work.status.WorkManagerSyncManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface SyncModule {
    @Binds
    fun bindsSyncManager(impl: WorkManagerSyncManager): SyncManager
}
