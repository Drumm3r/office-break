package de.mysportsmate.officebreak.data

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Immutable
@Serializable
data class StatsSnapshot(
    val totalBreaksAllTime: Int = 0,
    val totalRepsAllTime: Int = 0,
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val lastBreakDateString: String? = null,
    val firstBreakDateString: String? = null,
    val perExerciseCounts: Map<String, Int> = emptyMap(),
    val perExerciseReps: Map<String, Int> = emptyMap(),
    val uniqueExercisesUsed: Set<String> = emptySet(),
    val hasCreatedCustomExercise: Boolean = false,
) {
    /**
     * The stored streak is only recalculated when a break is recorded. Without a break
     * today or yesterday it is broken, so it must not be shown as still running.
     */
    fun activeStreakDays(today: LocalDate): Int {
        val lastBreak = try {
            lastBreakDateString?.let(LocalDate::parse)
        } catch (_: Exception) {
            null
        } ?: return 0

        return if (lastBreak.isBefore(today.minusDays(1))) 0 else currentStreakDays
    }
}
