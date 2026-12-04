package de.mysportsmate.officebreak.alert

import android.app.NotificationManager
import androidx.annotation.StringRes
import de.mysportsmate.officebreak.R

data class AlertChannelSpec(
    val id: String,
    @StringRes val nameRes: Int,
    @StringRes val descriptionRes: Int,
    val importance: Int,
    val silent: Boolean,
    val showBadge: Boolean = true,
)

/**
 * Notification channels. Android keeps a channel's sound/vibration once created, so a
 * channel ID must never be reused with different settings: the silent expiry alert needed
 * a new ID (#52), while the existing IDs stay as they are to keep users' settings.
 */
object AlertChannels {

    const val TIMER_ID = "timer_channel"
    const val WORK_START_ID = "timer_alert_channel"
    const val TIMER_EXPIRED_ID = "timer_expired_channel"

    val timer = AlertChannelSpec(
        id = TIMER_ID,
        nameRes = R.string.notification_channel_name,
        descriptionRes = R.string.notification_channel_description,
        importance = NotificationManager.IMPORTANCE_LOW,
        silent = false,
        showBadge = false,
    )

    val workStart = AlertChannelSpec(
        id = WORK_START_ID,
        nameRes = R.string.notification_channel_alert_name,
        descriptionRes = R.string.notification_channel_alert_description,
        importance = NotificationManager.IMPORTANCE_HIGH,
        silent = false,
    )

    // Silent on purpose: TimerService plays its own beep/vibration per the in-app settings.
    val timerExpired = AlertChannelSpec(
        id = TIMER_EXPIRED_ID,
        nameRes = R.string.notification_channel_expired_name,
        descriptionRes = R.string.notification_channel_expired_description,
        importance = NotificationManager.IMPORTANCE_HIGH,
        silent = true,
    )

    val all = listOf(timer, workStart, timerExpired)
}
