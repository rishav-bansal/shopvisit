package com.rishav.shopvisit.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.await
import com.rishav.shopvisit.domain.sync.SyncWorkScheduler
import java.util.concurrent.TimeUnit

class SyncScheduler(context: Context) : SyncWorkScheduler {
    private val workManager = WorkManager.getInstance(context)
    private val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    override fun schedule() {
        val request = OneTimeWorkRequestBuilder<VisitSyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(
                androidx.work.BackoffPolicy.EXPONENTIAL,
                10,
                TimeUnit.SECONDS
            )
            .build()
        workManager.enqueueUniqueWork(UNIQUE_NAME, ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }

    override suspend fun syncNow() {
        workManager.cancelUniqueWork(UNIQUE_NAME).await()
        schedule()
    }

    companion object {
        const val UNIQUE_NAME = "visit-sync"
    }
}
