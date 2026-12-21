package de.mysportsmate.officebreak.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StatsSnapshotTest {

    private val today = LocalDate.parse("2026-12-21")

    @Test
    fun `streak is active with a break today`() {
        val snapshot = StatsSnapshot(currentStreakDays = 4, lastBreakDateString = "2026-12-21")

        assertEquals(4, snapshot.activeStreakDays(today))
    }

    @Test
    fun `streak is still active with the last break yesterday`() {
        val snapshot = StatsSnapshot(currentStreakDays = 4, lastBreakDateString = "2026-12-20")

        assertEquals(4, snapshot.activeStreakDays(today))
    }

    @Test
    fun `streak is broken after a day without a break`() {
        val snapshot = StatsSnapshot(currentStreakDays = 4, lastBreakDateString = "2026-12-19")

        assertEquals(0, snapshot.activeStreakDays(today))
    }

    @Test
    fun `streak is zero without any break`() {
        assertEquals(0, StatsSnapshot(currentStreakDays = 4).activeStreakDays(today))
    }

    @Test
    fun `streak is zero with an unreadable last break date`() {
        val snapshot = StatsSnapshot(currentStreakDays = 4, lastBreakDateString = "not-a-date")

        assertEquals(0, snapshot.activeStreakDays(today))
    }
}
