package com.example.infrastructure

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.BuildConfig
import com.example.core.localization.AppLanguage
import com.example.data.preferences.AppPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Schedules periodic, battery-friendly background checks against the configured GitHub
 * Releases endpoint so users receive a timely system notification when a new release is live,
 * even while the app is closed.
 */
object AppUpdateBackgroundScheduler {
    private const val REQUEST_CODE_PERIODIC_UPDATE_CHECK = 900_777
    const val DEFAULT_INTERVAL_HOURS = 12L
    private const val INTERVAL_MILLIS = DEFAULT_INTERVAL_HOURS * 60L * 60L * 1000L

    fun syncSchedule(
        context: Context,
        notificationsEnabled: Boolean,
        updateAlertsEnabled: Boolean,
        configuredRepo: String
    ) {
        val normalizedRepo = AppUpdateChecker.normalizeGitHubRepo(configuredRepo)
        if (notificationsEnabled && updateAlertsEnabled && normalizedRepo != null) {
            scheduleNextCheck(context, delayMillis = INTERVAL_MILLIS)
        } else {
            cancelPeriodicCheck(context)
        }
    }

    fun scheduleNextCheck(context: Context, delayMillis: Long = INTERVAL_MILLIS) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerAt = System.currentTimeMillis() + delayMillis.coerceAtLeast(60_000L)
        val pending = createPendingIntent(context)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
    }

    fun cancelPeriodicCheck(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(createPendingIntent(context))
    }

    private fun createPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, AppUpdateCheckReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_PERIODIC_UPDATE_CHECK,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    internal fun isNetworkConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}

class AppUpdateCheckReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appContext = context.applicationContext
                val prefsRepo = AppPreferencesRepository(appContext)
                val prefs = prefsRepo.preferencesFlow.first()
                val effectiveRepo = prefs.updateRepoOverride
                    .ifBlank { BuildConfig.GITHUB_RELEASE_REPO }
                    .trim()
                val normalizedRepo = AppUpdateChecker.normalizeGitHubRepo(effectiveRepo)

                if (!prefs.notificationsEnabled || !prefs.updateAlertsEnabled || normalizedRepo == null) {
                    AppUpdateBackgroundScheduler.cancelPeriodicCheck(appContext)
                    return@launch
                }

                // Re-arm the next 12-hour check right away so the schedule never lapses.
                AppUpdateBackgroundScheduler.scheduleNextCheck(appContext)

                if (!AppUpdateBackgroundScheduler.isNetworkConnected(appContext)) {
                    return@launch
                }

                val result = AppUpdateChecker.checkLatestGitHubRelease(
                    repoInput = normalizedRepo,
                    currentVersion = BuildConfig.VERSION_NAME
                )
                prefsRepo.setLastUpdateCheckAtMillis(System.currentTimeMillis())

                if (result is UpdateCheckResult.UpdateAvailable) {
                    val release = result.release
                    if (prefs.lastNotifiedUpdateVersion != release.versionName) {
                        val isBangla = prefs.language == AppLanguage.BANGLA
                        val posted = ReminderScheduler.notifyAppUpdateAvailable(
                            context = appContext,
                            versionName = release.versionName,
                            releaseNotes = release.releaseNotes,
                            isBangla = isBangla
                        )
                        if (posted) {
                            prefsRepo.setLastNotifiedUpdateVersion(release.versionName)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
