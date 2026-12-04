package de.mysportsmate.officebreak.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerSummaryTest {

    @Test
    fun `minutes only`() {
        assertEquals(IntervalSummary.Minutes(45), TimerSummary.interval(hours = 0, minutes = 45))
    }

    @Test
    fun `hours only`() {
        assertEquals(IntervalSummary.Hours(2), TimerSummary.interval(hours = 2, minutes = 0))
    }

    @Test
    fun `hours and minutes`() {
        assertEquals(IntervalSummary.HoursMinutes(1, 30), TimerSummary.interval(hours = 1, minutes = 30))
    }

    @Test
    fun `zero interval falls back to minutes`() {
        assertEquals(IntervalSummary.Minutes(0), TimerSummary.interval(hours = 0, minutes = 0))
    }

    @Test
    fun `interval is set when hours or minutes are positive`() {
        assertTrue(TimerSummary.isIntervalSet(hours = 0, minutes = 1))
        assertTrue(TimerSummary.isIntervalSet(hours = 1, minutes = 0))
        assertFalse(TimerSummary.isIntervalSet(hours = 0, minutes = 0))
    }

    @Test
    fun `linked reps show the single min value`() {
        assertEquals(RepsSummary.Single(10), TimerSummary.reps(repsMin = 10, repsMax = 20, repsLinked = true))
    }

    @Test
    fun `equal min and max show a single value`() {
        assertEquals(RepsSummary.Single(12), TimerSummary.reps(repsMin = 12, repsMax = 12, repsLinked = false))
    }

    @Test
    fun `unlinked reps show a range`() {
        assertEquals(RepsSummary.Range(8, 12), TimerSummary.reps(repsMin = 8, repsMax = 12, repsLinked = false))
    }

    @Test
    fun `range is ordered even if min exceeds max`() {
        assertEquals(RepsSummary.Range(8, 12), TimerSummary.reps(repsMin = 12, repsMax = 8, repsLinked = false))
    }
}
