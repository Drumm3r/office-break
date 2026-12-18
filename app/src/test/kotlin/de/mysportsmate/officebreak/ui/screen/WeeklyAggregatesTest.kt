package de.mysportsmate.officebreak.ui.screen

import de.mysportsmate.officebreak.data.BreakRecord
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class WeeklyAggregatesTest {

    private val today = LocalDate.of(2026, 12, 18)

    private fun record(date: LocalDate, reps: Int = 10) = BreakRecord(
        exerciseName = "Squats",
        reps = reps,
        timestampMillis = 0L,
        dateString = date.toString(),
    )

    private fun avg(value: Double) = "%.1f".format(value)

    @Test
    fun `average uses only days since the first break during the first week`() {
        val records = listOf(record(today), record(today))

        val result = computeWeeklyAggregates(records, today)

        assertEquals(avg(2.0), result.thisWeekBreaksAvg)
        assertEquals(avg(20.0), result.thisWeekRepsAvg)
        assertEquals("0", result.lastWeekBreaksAvg)
    }

    @Test
    fun `average counts from the first break day inclusive`() {
        val records = listOf(record(today.minusDays(2)), record(today))

        val result = computeWeeklyAggregates(records, today)

        assertEquals(avg(2.0 / 3.0), result.thisWeekBreaksAvg)
    }

    @Test
    fun `average divides by seven once history is older than the window`() {
        val records = listOf(record(today.minusDays(20)), record(today), record(today.minusDays(3)))

        val result = computeWeeklyAggregates(records, today)

        assertEquals(avg(2.0 / 7.0), result.thisWeekBreaksAvg)
    }

    @Test
    fun `last week average only covers tracked days of last week`() {
        val records = listOf(record(today.minusDays(8)), record(today.minusDays(7)))

        val result = computeWeeklyAggregates(records, today)

        assertEquals(avg(1.0), result.lastWeekBreaksAvg)
        assertEquals("0", result.thisWeekBreaksAvg)
    }

    @Test
    fun `tracked days are zero when the first break is after the window`() {
        assertEquals(0L, trackedDaysInWindow(today, today.minusDays(13), today.minusDays(7)))
        assertEquals(0L, trackedDaysInWindow(null, today.minusDays(6), today))
    }
}
