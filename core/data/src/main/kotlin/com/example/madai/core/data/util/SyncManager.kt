package com.example.madai.core.data.util

import kotlinx.coroutines.flow.Flow

/** Background synchronization of all saved cities. Implemented by `:sync:work`. */
interface SyncManager {
    val isSyncing: Flow<Boolean>

    fun requestSync()
}
