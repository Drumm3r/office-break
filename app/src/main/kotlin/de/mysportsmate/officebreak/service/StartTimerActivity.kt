package de.mysportsmate.officebreak.service

import android.app.Activity
import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import de.mysportsmate.officebreak.MainActivity
import de.mysportsmate.officebreak.data.SettingsRepository
import de.mysportsmate.officebreak.data.dataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * Invisible target of the work-start reminder's "Start" action: starts the timer and opens the app.
 * Android 12+ blocks activity starts from a notification's broadcast receiver. A separate activity
 * (instead of an extra on [MainActivity]) keeps the action non-exported and prevents the timer from
 * being restarted when [MainActivity] is recreated with its original intent.
 */
class StartTimerActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        getSystemService(NotificationManager::class.java).cancel(WorkScheduleReceiver.NOTIFICATION_ID)
        try {
            // Blocking on purpose: the start must be requested before MainActivity is launched, so the
            // app opens on the running timer instead of briefly showing the start screen.
            runBlocking {
                startTimerFromReminder(
                    dataStore = applicationContext.dataStore,
                    timerStateHolder = TimerStateHolder.instance,
                    serviceController = DefaultTimerServiceController(applicationContext),
                )
            }
        } catch (e: Exception) {
            Log.e("StartTimerActivity", "Failed to start timer from notification", e)
        }
        startActivity(
            Intent(this, MainActivity::class.java).setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP,
            ),
        )
        finish()
    }
}

/**
 * Starts the timer with the stored interval. A leftover Expired/WorkEnded state is dropped first, so
 * the app does not open on the old break alert, even if no interval is set.
 */
internal suspend fun startTimerFromReminder(
    dataStore: DataStore<Preferences>,
    timerStateHolder: TimerStateHolder,
    serviceController: TimerServiceController,
) {
    if (WorkScheduleManager.shouldShowWorkStartReminder(timerStateHolder.state.value)) {
        timerStateHolder.update(TimerState.Idle)
    }

    val prefs = dataStore.data.first()
    val hours = prefs[SettingsRepository.KEY_TIMER_HOURS] ?: SettingsRepository.DEFAULT_HOURS
    val minutes = prefs[SettingsRepository.KEY_TIMER_MINUTES] ?: SettingsRepository.DEFAULT_MINUTES
    val totalSeconds = (hours * 3600L) + (minutes * 60L)
    if (totalSeconds <= 0) return

    val language = prefs[SettingsRepository.KEY_LANGUAGE] ?: SettingsRepository.LANGUAGE_SYSTEM
    serviceController.startTimer(totalSeconds, language, freestyle = false)
}
