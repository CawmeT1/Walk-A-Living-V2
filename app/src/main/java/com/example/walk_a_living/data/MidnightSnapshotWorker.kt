package com.example.walk_a_living.data

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MidnightSnapshotWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repository = WalkRepository(applicationContext)
        val state = repository.loadState()
        if (state.consent != null) {
            val lastDate = state.lastKnownDate
            if (lastDate != null) {
                val currentDay = state.days[lastDate]
                if (currentDay != null && !currentDay.finalized) {
                    val updatedDay = currentDay.copy(finalized = true)
                    val updatedDays = state.days.toMutableMap()
                    updatedDays[lastDate] = updatedDay
                    repository.saveState(state.copy(days = updatedDays))
                }
            }
        }
        scheduleMidnightWorker(applicationContext)
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "MidnightSnapshotWorker"

        fun scheduleMidnightWorker(context: Context) {
            val now = Calendar.getInstance()
            val midnight = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val initialDelay = midnight.timeInMillis - now.timeInMillis

            val request = OneTimeWorkRequestBuilder<MidnightSnapshotWorker>()
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .setConstraints(Constraints.Builder().build())
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
