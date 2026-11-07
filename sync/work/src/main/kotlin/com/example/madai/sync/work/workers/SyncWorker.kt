package com.example.madai.sync.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.madai.core.data.repository.ForecastRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/** Give up after this many attempts; the next periodic run starts over. */
internal const val MAX_SYNC_ATTEMPTS = 3

/** Refreshes the forecast of every saved city. Retries with backoff on (partial) failure. */
@HiltWorker
internal class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val forecastRepository: ForecastRepository,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = when {
        forecastRepository.refreshAll() -> Result.success()
        runAttemptCount + 1 < MAX_SYNC_ATTEMPTS -> Result.retry()
        else -> Result.failure()
    }
}
