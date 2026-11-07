package com.example.madai.sync.work

import com.example.madai.sync.work.status.WorkManagerSyncManager
import javax.inject.Inject

/** Call once from `Application.onCreate()` (after Hilt injection) to start background sync. */
class SyncInitializer @Inject internal constructor(private val syncManager: WorkManagerSyncManager) {
    fun initialize() {
        syncManager.schedulePeriodicSync()
        syncManager.requestSync()
    }
}
