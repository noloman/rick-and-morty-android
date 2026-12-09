package me.manulorenzo.rickandmorty.refresh

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit
import me.manulorenzo.rickandmorty.domain.model.RefreshError
import me.manulorenzo.rickandmorty.domain.model.RefreshResult
import me.manulorenzo.rickandmorty.domain.repository.EpisodeRepository

/** Refreshes the stored episodes in the background, through the same repository (and lock) as the screen. */
class RefreshEpisodesWorker(
    context: Context,
    params: WorkerParameters,
    private val episodeRepository: EpisodeRepository,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = when (episodeRepository.refresh()) {
        RefreshResult.Success -> Result.success()

        // No connection or a server hiccup: WorkManager tries again later, with backoff.
        RefreshError.Network, RefreshError.Server -> Result.retry()

        // Retrying won't help. The next 12-hour run still happens.
        // The repository already turns NotFound into Server; it's listed so the when covers every case.
        RefreshError.NotFound, is RefreshError.Unknown -> Result.failure()
    }

    companion object {
        private const val WORK_NAME = "refresh-episodes"

        /** Once every 12 hours, only online and not on a low battery. UPDATE applies changed settings without resetting the timer. */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()
            val request = PeriodicWorkRequestBuilder<RefreshEpisodesWorker>(12, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
        }
    }
}
