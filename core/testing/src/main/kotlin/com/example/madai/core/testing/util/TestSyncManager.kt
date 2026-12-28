package com.example.madai.core.testing.util

import com.example.madai.core.data.util.SyncManager
import kotlinx.coroutines.flow.MutableStateFlow

/** Test only. [SyncManager] that counts sync requests. */
class TestSyncManager : SyncManager {
    override val isSyncing = MutableStateFlow(false)

    var syncRequests = 0
        private set

    override fun requestSync() {
        syncRequests++
    }
}
