package de.mysportsmate.officebreak.service

import de.mysportsmate.officebreak.data.DaySchedule
import java.time.LocalTime

sealed interface TimerTickDecision {
    data object Continue : TimerTickDecision
    data object WorkEnded : TimerTickDecision
    data class Pause(val lunchEnd: LocalTime) : TimerTickDecision
}

object TimerPauseResolver {

    fun isTimeInRange(time: LocalTime, start: LocalTime, end: LocalTime): Boolean {
        return if (!start.isAfter(end)) {
            !time.isBefore(start) && time.isBefore(end)
        } else {
            !time.isBefore(start) || time.isBefore(end)
        }
    }

    /** Seconds from [now] until the next occurrence of [target], wrapping past midnight. */
    fun secondsUntil(now: LocalTime, target: LocalTime): Long {
        val diff = target.toSecondOfDay() - now.toSecondOfDay()
        return (if (diff < 0) diff + SECONDS_PER_DAY else diff).toLong()
    }

    /**
     * Wake-lock timeout when the lunch pause starts. The pause does not count down, so the
     * timer now ends after the rest of the pause plus the remaining seconds, plus a grace margin.
     */
    fun pauseWakeLockTimeoutMillis(now: LocalTime, lunchEnd: LocalTime, remainingSeconds: Long): Long =
        (secondsUntil(now, lunchEnd) + remainingSeconds) * 1000L + WAKE_LOCK_GRACE_MILLIS

    const val WAKE_LOCK_GRACE_MILLIS = 60_000L
    private const val SECONDS_PER_DAY = 24 * 60 * 60

    /**
     * Pure: decide what the tick loop should do given the current time and today's schedule.
     * Null schedule means no work-schedule gating.
     */
    fun decide(now: LocalTime, today: DaySchedule?): TimerTickDecision {
        if (today == null) return TimerTickDecision.Continue

        val workStart = LocalTime.of(today.workStartHour, today.workStartMinute)
        val workEnd = LocalTime.of(today.workEndHour, today.workEndMinute)
        val lunchStart = LocalTime.of(today.lunchStartHour, today.lunchStartMinute)
        val lunchEnd = LocalTime.of(today.lunchEndHour, today.lunchEndMinute)

        if (isTimeInRange(now, workEnd, workStart)) return TimerTickDecision.WorkEnded
        if (isTimeInRange(now, lunchStart, lunchEnd)) return TimerTickDecision.Pause(lunchEnd)
        return TimerTickDecision.Continue
    }
}
