package de.mysportsmate.officebreak.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import de.mysportsmate.officebreak.MainActivity
import de.mysportsmate.officebreak.OfficeBreakApp
import de.mysportsmate.officebreak.R
import de.mysportsmate.officebreak.data.SettingsRepository
import de.mysportsmate.officebreak.data.dataStore
import de.mysportsmate.officebreak.locale.LocaleHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WorkScheduleReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        Log.d(TAG, "onReceive action=${intent?.action}")

        if (intent?.action == ACTION_START_TIMER) {
            handleStartTimerAction(context)
            return
        }

        if (intent?.action == AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED) {
            rescheduleAsync(context)
            return
        }

        val state = TimerStateHolder.instance.state.value
        Log.d(TAG, "Timer state: $state, notifications enabled: ${NotificationManagerCompat.from(context).areNotificationsEnabled()}")

        if (WorkScheduleManager.shouldShowWorkStartReminder(state)) {
            showWorkStartNotification(context)
        } else {
            Log.d(TAG, "Timer counting down, skipping notification")
        }

        rescheduleAsync(context)
    }

    private fun rescheduleAsync(context: Context) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                rescheduleReminder(context)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showWorkStartNotification(context: Context) {
        val localizedContext = LocaleHelper.applyLocaleToContext(context)

        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            Intent()
                .setComponent(ComponentName(context, MainActivity::class.java))
                .setPackage(context.packageName)
                .setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT),
            PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        // Must be an activity: Android 12+ blocks activity starts from a notification's receiver.
        val startTimerIntent = PendingIntent.getActivity(
            context,
            START_ACTION_REQUEST_CODE,
            Intent()
                .setComponent(ComponentName(context, StartTimerActivity::class.java))
                .setPackage(context.packageName)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, OfficeBreakApp.ALERT_CHANNEL_ID)
            .setContentTitle(localizedContext.getString(R.string.notification_work_start_title))
            .setContentText(localizedContext.getString(R.string.notification_work_start_text))
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .addAction(
                R.drawable.ic_notification,
                localizedContext.getString(R.string.notification_work_start_action),
                startTimerIntent,
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun handleStartTimerAction(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.cancel(NOTIFICATION_ID)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = context.dataStore.data.first()
                val hours = prefs[SettingsRepository.KEY_TIMER_HOURS] ?: SettingsRepository.DEFAULT_HOURS
                val minutes = prefs[SettingsRepository.KEY_TIMER_MINUTES] ?: SettingsRepository.DEFAULT_MINUTES
                val totalSeconds = (hours * 3600L) + (minutes * 60L)

                if (totalSeconds > 0) {
                    val language = prefs[SettingsRepository.KEY_LANGUAGE] ?: SettingsRepository.LANGUAGE_SYSTEM
                    DefaultTimerServiceController(context).startTimer(totalSeconds, language, freestyle = false)
                }
            } catch (e: Exception) {
                android.util.Log.e("WorkScheduleReceiver", "Failed to start timer from notification", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun rescheduleReminder(context: Context) {
        try {
            WorkScheduleManager.rescheduleFromSettings(context)
        } catch (e: Exception) {
            android.util.Log.e("WorkScheduleReceiver", "Failed to reschedule alarm", e)
        }
    }

    companion object {
        private const val TAG = "WorkScheduleReceiver"
        private const val NOTIFICATION_ID = 3
        const val ACTION_START_TIMER = "de.mysportsmate.officebreak.ACTION_START_TIMER_FROM_NOTIFICATION"
        private const val START_ACTION_REQUEST_CODE = 1002
    }
}
