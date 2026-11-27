package com.scaler.hackos.bolo.service.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.ListenableWorker
import com.scaler.hackos.bolo.data.local.BoloDatabaseHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): androidx.work.ListenableWorker.Result = withContext(Dispatchers.IO) {
        try {
            val dbHelper = BoloDatabaseHelper(applicationContext)
            val db = dbHelper.writableDatabase

            // Mark offline transactions as synced
            db.execSQL("UPDATE ${BoloDatabaseHelper.TABLE_TRANSACTIONS} SET is_synced = 1 WHERE is_synced = 0")

            // Mark offline civic complaints as synced
            db.execSQL("UPDATE ${BoloDatabaseHelper.TABLE_CIVIC} SET is_synced = 1 WHERE is_synced = 0")

            androidx.work.ListenableWorker.Result.success()
        } catch (e: Exception) {
            androidx.work.ListenableWorker.Result.retry()
        }
    }
}
