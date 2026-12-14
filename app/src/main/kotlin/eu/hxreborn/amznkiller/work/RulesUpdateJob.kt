package eu.hxreborn.amznkiller.work

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.util.Log
import eu.hxreborn.amznkiller.App
import eu.hxreborn.amznkiller.selectors.RefreshResult
import eu.hxreborn.amznkiller.selectors.RulesRefresher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

/** Refreshes the blocking rules once a day, without the app being opened. */
class RulesUpdateJob : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var running: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        running =
            scope.launch {
                val app = App.from(this@RulesUpdateJob)
                val result = runCatching { RulesRefresher.refresh(app.prefsRepository) }
                Log.i(TAG, "background update result=${result.getOrElse { it.message }}")
                // the rules reach Amazon once the framework binds, which can lag behind a cold start
                withTimeoutOrNull(BIND_TIMEOUT) { app.xposedState.first { it.active } }
                jobFinished(params, result.getOrNull() !is RefreshResult.Updated)
            }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        running?.cancel()
        return true
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "AmznKiller"
        private const val JOB_ID = 1001
        private val PERIOD = 24.hours
        private val BIND_TIMEOUT = 10.seconds

        /** Keeps an already scheduled job, so opening the app does not restart its period. */
        fun sync(
            context: Context,
            enabled: Boolean,
        ) {
            val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
            if (!enabled) {
                scheduler.cancel(JOB_ID)
                return
            }
            if (scheduler.getPendingJob(JOB_ID) != null) return
            val job =
                JobInfo
                    .Builder(JOB_ID, ComponentName(context, RulesUpdateJob::class.java))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(PERIOD.inWholeMilliseconds)
                    .setPersisted(true)
                    .build()
            runCatching { scheduler.schedule(job) }
                .onFailure { Log.w(TAG, "cannot schedule rule updates", it) }
        }
    }
}
