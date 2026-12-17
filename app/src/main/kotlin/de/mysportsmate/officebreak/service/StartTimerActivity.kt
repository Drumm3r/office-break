package de.mysportsmate.officebreak.service

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import de.mysportsmate.officebreak.MainActivity

/**
 * Invisible target of the work-start reminder's "Start" action: starts the timer and opens the app.
 * Android 12+ blocks activity starts from a notification's broadcast receiver. A separate activity
 * (instead of an extra on [MainActivity]) keeps the action non-exported and prevents the timer from
 * being restarted when [MainActivity] is recreated with its original intent.
 */
class StartTimerActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Drop a leftover Expired/WorkEnded state first: the timer starts asynchronously, and the app
        // would otherwise open on the old break alert.
        val timerStateHolder = TimerStateHolder.instance
        if (WorkScheduleManager.shouldShowWorkStartReminder(timerStateHolder.state.value)) {
            timerStateHolder.update(TimerState.Idle)
        }
        sendBroadcast(
            Intent(this, WorkScheduleReceiver::class.java).setAction(WorkScheduleReceiver.ACTION_START_TIMER),
        )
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
