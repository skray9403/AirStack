package com.airstack.aqi.data

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.airstack.aqi.widget.AirPebbleGlanceWidget
import com.airstack.aqi.widget.AirQualityGlanceWidget
import com.airstack.aqi.widget.DailyChecklistGlanceWidget
import java.util.concurrent.TimeUnit

class AirSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        NonGovAirRepository(applicationContext).refreshAll()
        updateAllAirStackWidgets(applicationContext)
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "airstack_periodic_sync"

        suspend fun updateAllAirStackWidgets(context: Context) {
            AirQualityGlanceWidget().updateAll(context)
            AirPebbleGlanceWidget().updateAll(context)
            DailyChecklistGlanceWidget().updateAll(context)
        }

        fun enqueue(context: Context) {
            val request = PeriodicWorkRequestBuilder<AirSyncWorker>(30, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request
            )
        }
    }
}
