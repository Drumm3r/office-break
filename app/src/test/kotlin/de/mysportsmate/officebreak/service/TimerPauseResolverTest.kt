package de.mysportsmate.officebreak.service

import de.mysportsmate.officebreak.data.DaySchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class TimerPauseResolverTest {

    private val workDay = DaySchedule(
        enabled = true,
        linked = false,
        workStartHour = 8, workStartMinute = 0,
        workEndHour = 17, workEndMinute = 0,
        lunchStartHour = 12, lunchStartMinute = 0,
        lunchEndHour = 13, lunchEndMinute = 0,
    )

    @Test
    fun `null schedule always continues`() {
        val decision = TimerPauseResolver.decide(LocalTime.of(9, 30), null)
        assertEquals(TimerTickDecision.Continue, decision)
    }

    @Test
    fun `during work hours continues`() {
        val decision = TimerPauseResolver.decide(LocalTime.of(10, 0), workDay)
        assertEquals(TimerTickDecision.Continue, decision)
    }

    @Test
    fun `before work start returns WorkEnded`() {
        val decision = TimerPauseResolver.decide(LocalTime.of(7, 30), workDay)
        assertEquals(TimerTickDecision.WorkEnded, decision)
    }

    @Test
    fun `after work end returns WorkEnded`() {
        val decision = TimerPauseResolver.decide(LocalTime.of(18, 0), workDay)
        assertEquals(TimerTickDecision.WorkEnded, decision)
    }

    @Test
    fun `during lunch returns Pause`() {
        val decision = TimerPauseResolver.decide(LocalTime.of(12, 30), workDay)
        assertTrue(decision is TimerTickDecision.Pause)
        assertEquals(LocalTime.of(13, 0), (decision as TimerTickDecision.Pause).lunchEnd)
    }

    @Test
    fun `at lunch end boundary is continue`() {
        val decision = TimerPauseResolver.decide(LocalTime.of(13, 0), workDay)
        assertEquals(TimerTickDecision.Continue, decision)
    }

    @Test
    fun `at lunch start boundary returns Pause`() {
        val decision = TimerPauseResolver.decide(LocalTime.of(12, 0), workDay)
        assertTrue(decision is TimerTickDecision.Pause)
    }

    @Test
    fun `night-shift wraps across midnight`() {
        val nightShift = workDay.copy(
            workStartHour = 22, workStartMinute = 0,
            workEndHour = 6, workEndMinute = 0,
            lunchStartHour = 1, lunchStartMinute = 0,
            lunchEndHour = 2, lunchEndMinute = 0,
        )
        assertEquals(TimerTickDecision.Continue, TimerPauseResolver.decide(LocalTime.of(23, 30), nightShift))
        assertEquals(TimerTickDecision.Continue, TimerPauseResolver.decide(LocalTime.of(3, 0), nightShift))
        assertTrue(TimerPauseResolver.decide(LocalTime.of(1, 30), nightShift) is TimerTickDecision.Pause)
        assertEquals(TimerTickDecision.WorkEnded, TimerPauseResolver.decide(LocalTime.of(12, 0), nightShift))
    }

    @Test
    fun `isTimeInRange non-wrapping`() {
        assertTrue(TimerPauseResolver.isTimeInRange(LocalTime.of(9, 0), LocalTime.of(8, 0), LocalTime.of(17, 0)))
        assertTrue(!TimerPauseResolver.isTimeInRange(LocalTime.of(7, 30), LocalTime.of(8, 0), LocalTime.of(17, 0)))
        assertTrue(!TimerPauseResolver.isTimeInRange(LocalTime.of(17, 0), LocalTime.of(8, 0), LocalTime.of(17, 0)))
        assertTrue(TimerPauseResolver.isTimeInRange(LocalTime.of(8, 0), LocalTime.of(8, 0), LocalTime.of(17, 0)))
    }

    @Test
    fun `isTimeInRange wrapping across midnight`() {
        assertTrue(TimerPauseResolver.isTimeInRange(LocalTime.of(23, 0), LocalTime.of(22, 0), LocalTime.of(6, 0)))
        assertTrue(TimerPauseResolver.isTimeInRange(LocalTime.of(3, 0), LocalTime.of(22, 0), LocalTime.of(6, 0)))
        assertTrue(!TimerPauseResolver.isTimeInRange(LocalTime.of(12, 0), LocalTime.of(22, 0), LocalTime.of(6, 0)))
    }

    @Test
    fun `secondsUntil returns forward distance on the same day`() {
        assertEquals(3600L, TimerPauseResolver.secondsUntil(LocalTime.of(12, 0), LocalTime.of(13, 0)))
    }

    @Test
    fun `secondsUntil is zero when target equals now`() {
        assertEquals(0L, TimerPauseResolver.secondsUntil(LocalTime.of(13, 0), LocalTime.of(13, 0)))
    }

    @Test
    fun `secondsUntil wraps past midnight`() {
        assertEquals(3600L, TimerPauseResolver.secondsUntil(LocalTime.of(23, 30), LocalTime.of(0, 30)))
    }

    @Test
    fun `pause wake lock covers rest of pause plus remaining time plus grace`() {
        // Issue #53: 45 min timer, 15 min left when a 1 h lunch break starts at 12:00.
        val timeout = TimerPauseResolver.pauseWakeLockTimeoutMillis(
            now = LocalTime.of(12, 0),
            lunchEnd = LocalTime.of(13, 0),
            remainingSeconds = 15 * 60L,
        )
        assertEquals((60 * 60L + 15 * 60L) * 1000L + TimerPauseResolver.WAKE_LOCK_GRACE_MILLIS, timeout)
    }

    @Test
    fun `pause wake lock outlasts the original start-time wake lock`() {
        // Timer of 45 min started at 11:30; the start-time lock would expire at 12:16.
        val startLockEnd = LocalTime.of(11, 30).plusSeconds(45 * 60L + TimerPauseResolver.WAKE_LOCK_GRACE_MILLIS / 1000)
        val timeout = TimerPauseResolver.pauseWakeLockTimeoutMillis(
            now = LocalTime.of(12, 0),
            lunchEnd = LocalTime.of(13, 0),
            remainingSeconds = 15 * 60L,
        )
        val pauseLockEnd = LocalTime.of(12, 0).plusSeconds(timeout / 1000)
        assertTrue(pauseLockEnd.isAfter(LocalTime.of(13, 15)))
        assertTrue(pauseLockEnd.isAfter(startLockEnd))
    }

    @Test
    fun `pause wake lock handles lunch end past midnight`() {
        val timeout = TimerPauseResolver.pauseWakeLockTimeoutMillis(
            now = LocalTime.of(23, 45),
            lunchEnd = LocalTime.of(0, 15),
            remainingSeconds = 60L,
        )
        assertEquals((30 * 60L + 60L) * 1000L + TimerPauseResolver.WAKE_LOCK_GRACE_MILLIS, timeout)
    }
}
