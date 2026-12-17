package de.mysportsmate.officebreak

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.core.content.getSystemService
import de.mysportsmate.officebreak.alert.AlertChannels
import de.mysportsmate.officebreak.service.WorkScheduleManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OfficeBreakApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        rescheduleWorkStartAlarm()
    }

    private fun createNotificationChannel() {
        val channels = AlertChannels.all.map { spec ->
            NotificationChannel(spec.id, getString(spec.nameRes), spec.importance).apply {
                description = getString(spec.descriptionRes)
                setShowBadge(spec.showBadge)
                if (spec.silent) {
                    setSound(null, null)
                    enableVibration(false)
                }
            }
        }
        getSystemService<NotificationManager>()?.createNotificationChannels(channels)
    }

    private fun rescheduleWorkStartAlarm() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                WorkScheduleManager.rescheduleFromSettings(this@OfficeBreakApp)
            } catch (e: Exception) {
                android.util.Log.e("OfficeBreakApp", "Failed to reschedule work start alarm", e)
            }
        }
    }

    companion object {
        const val CHANNEL_ID = AlertChannels.TIMER_ID
        const val ALERT_CHANNEL_ID = AlertChannels.WORK_START_ID
        const val TIMER_EXPIRED_CHANNEL_ID = AlertChannels.TIMER_EXPIRED_ID
    }
}
