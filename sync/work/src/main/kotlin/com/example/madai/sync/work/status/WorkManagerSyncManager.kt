package com.example.madai.sync.work.status

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkQuery
import com.example.madai.core.data.util.SyncManager
import com.example.madai.sync.work.workers.SyncWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal const val ONE_TIME_SYNC_WORK = "ForecastSyncOneTime"
internal const val PERIODIC_SYNC_WORK = "ForecastSyncPeriodic"

private val SyncConstraints = Constraints.Builder()
    .setRequiredNetworkType(NetworkType.CONNECTED)
    .build()

@Singleton
internal class WorkManagerSyncManager @Inject constructor(@ApplicationContext private val context: Context) :
    SyncManager {
    private val workManager get() = WorkManager.getInstance(context)

    override val isSyncing: Flow<Boolean>
        get() = workManager
            .getWorkInfosFlow(WorkQuery.fromUniqueWorkNames(ONE_TIME_SYNC_WORK, PERIODIC_SYNC_WORK))
            .map { infos -> infos.any { it.state == WorkInfo.State.RUNNING } }
            .conflate()
            .distinctUntilChanged()

    override fun requestSync() {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(SyncConstraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30.seconds.toJavaDuration())
            .build()
        // KEEP: a sync that's already queued or running covers this request.
        workManager.enqueueUniqueWork(ONE_TIME_SYNC_WORK, ExistingWorkPolicy.KEEP, request)
    }

    /** Hourly refresh while the app isn't in use, so cached data is reasonably fresh on open. */
    fun schedulePeriodicSync() {
        val request = PeriodicWorkRequestBuilder<SyncWorker>(1.hours.toJavaDuration())
            .setConstraints(SyncConstraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30.seconds.toJavaDuration())
            .build()
        // UPDATE: keeps the schedule but applies changed constraints after an app update.
        workManager.enqueueUniquePeriodicWork(PERIODIC_SYNC_WORK, ExistingPeriodicWorkPolicy.UPDATE, request)
    }
}
