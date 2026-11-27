package com.example.myapplication.data.sync

import android.content.Context
import androidx.work.*
import com.example.myapplication.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

object SyncManager {
    fun requestSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val workRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "agritrack_sync_work",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    fun schedulePeriodicSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val periodicRequest = PeriodicWorkRequestBuilder<SyncWorker>(6, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "agritrack_periodic_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            periodicRequest
        )
    }

    fun stopSyncAndClearData(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork("agritrack_sync_work")
        WorkManager.getInstance(context).cancelUniqueWork("agritrack_periodic_sync")
    }

    suspend fun clearLocalDatabase(context: Context) = withContext(Dispatchers.IO) {
        val db = AppDatabase.getInstance(context)
        db.clearAllTables()
    }
}
