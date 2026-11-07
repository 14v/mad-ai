package com.example.madai.sync.work.workers

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.example.madai.core.testing.repository.TestForecastRepository
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SyncWorkerTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val forecastRepository = TestForecastRepository()

    private fun worker(runAttemptCount: Int = 0) = TestListenableWorkerBuilder<SyncWorker>(context)
        .setRunAttemptCount(runAttemptCount)
        .setWorkerFactory(
            object : WorkerFactory() {
                override fun createWorker(
                    appContext: Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters,
                ) = SyncWorker(appContext, workerParameters, forecastRepository)
            },
        )
        .build()

    @Test
    fun `succeeds when all cities refresh`() = runTest {
        assertEquals(ListenableWorker.Result.success(), worker().doWork())
    }

    @Test
    fun `retries on failure until the attempt limit`() = runTest {
        forecastRepository.refreshError = IOException()

        assertEquals(ListenableWorker.Result.retry(), worker(runAttemptCount = 0).doWork())
        assertEquals(ListenableWorker.Result.failure(), worker(runAttemptCount = MAX_SYNC_ATTEMPTS - 1).doWork())
    }
}
