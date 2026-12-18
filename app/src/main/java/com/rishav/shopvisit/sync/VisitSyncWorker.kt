package com.rishav.shopvisit.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.rishav.shopvisit.di.AppGraph

class VisitSyncWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val syncResult = AppGraph.get(applicationContext).syncRunner.syncPending()
        return if (syncResult.failed == 0) Result.success() else Result.retry()
    }
}
