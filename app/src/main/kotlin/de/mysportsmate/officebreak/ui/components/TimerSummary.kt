package de.mysportsmate.officebreak.ui.components

/** Which parts of the break interval the summary shows. */
sealed interface IntervalSummary {
    data class Hours(val hours: Int) : IntervalSummary
    data class Minutes(val minutes: Int) : IntervalSummary
    data class HoursMinutes(val hours: Int, val minutes: Int) : IntervalSummary
}

/** Repetitions shown in the summary: one value or a range. */
sealed interface RepsSummary {
    data class Single(val reps: Int) : RepsSummary
    data class Range(val min: Int, val max: Int) : RepsSummary
}

/** Pure mapping from timer settings to the collapsed start-screen summary. */
object TimerSummary {

    fun isIntervalSet(hours: Int, minutes: Int): Boolean = hours > 0 || minutes > 0

    fun interval(hours: Int, minutes: Int): IntervalSummary = when {
        hours > 0 && minutes > 0 -> IntervalSummary.HoursMinutes(hours, minutes)
        hours > 0 -> IntervalSummary.Hours(hours)
        else -> IntervalSummary.Minutes(minutes)
    }

    fun reps(repsMin: Int, repsMax: Int, repsLinked: Boolean): RepsSummary {
        if (repsLinked || repsMin == repsMax) return RepsSummary.Single(repsMin)
        return RepsSummary.Range(minOf(repsMin, repsMax), maxOf(repsMin, repsMax))
    }
}
