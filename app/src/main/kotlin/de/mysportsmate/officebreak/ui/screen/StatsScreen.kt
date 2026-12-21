package de.mysportsmate.officebreak.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.mysportsmate.officebreak.R
import de.mysportsmate.officebreak.data.BreakRecord
import de.mysportsmate.officebreak.data.ExerciseConfig
import de.mysportsmate.officebreak.data.StatsSnapshot
import de.mysportsmate.officebreak.ui.theme.OfficeBreakTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    snapshot: StatsSnapshot,
    breakRecords: List<BreakRecord>,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.stats_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (snapshot.totalBreaksAllTime == 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.stats_no_data),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            val today = LocalDate.now()
            val activeStreak = snapshot.activeStreakDays(today)

            // Overview section
            Text(
                text = stringResource(R.string.stats_overview),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .semantics { heading() },
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    StatRow(
                        label = stringResource(R.string.stats_total_breaks),
                        value = snapshot.totalBreaksAllTime.toString(),
                    )
                    StatRow(
                        label = stringResource(R.string.stats_total_reps),
                        value = snapshot.totalRepsAllTime.toString(),
                    )
                    StatRow(
                        label = stringResource(R.string.stats_current_streak),
                        value = pluralStringResource(R.plurals.stats_days, activeStreak, activeStreak),
                    )
                    StatRow(
                        label = stringResource(R.string.stats_longest_streak),
                        value = pluralStringResource(R.plurals.stats_days, snapshot.longestStreakDays, snapshot.longestStreakDays),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // This week section
            val weekAggregates = remember(breakRecords, today) {
                computeWeeklyAggregates(breakRecords, today)
            }
            val breaksThisWeek = weekAggregates.thisWeekBreaks
            val repsThisWeek = weekAggregates.thisWeekReps
            val breaksAvgPerDay = weekAggregates.thisWeekBreaksAvg
            val repsAvgPerDay = weekAggregates.thisWeekRepsAvg
            val breaksLastWeek = weekAggregates.lastWeekBreaks
            val repsLastWeek = weekAggregates.lastWeekReps
            val breaksAvgPerDayLastWeek = weekAggregates.lastWeekBreaksAvg
            val repsAvgPerDayLastWeek = weekAggregates.lastWeekRepsAvg

            Text(
                text = stringResource(R.string.stats_this_week),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .semantics { heading() },
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    StatRow(
                        label = stringResource(R.string.stats_breaks_this_week),
                        value = stringResource(
                            R.string.stats_last_week_format,
                            breaksThisWeek.toString(),
                            breaksLastWeek.toString(),
                        ),
                    )
                    StatRow(
                        label = stringResource(R.string.stats_average_per_day),
                        value = stringResource(
                            R.string.stats_last_week_format,
                            breaksAvgPerDay,
                            breaksAvgPerDayLastWeek,
                        ),
                    )
                    StatRow(
                        label = stringResource(R.string.stats_reps_this_week),
                        value = stringResource(
                            R.string.stats_last_week_format,
                            repsThisWeek.toString(),
                            repsLastWeek.toString(),
                        ),
                    )
                    StatRow(
                        label = stringResource(R.string.stats_reps_average_per_day),
                        value = stringResource(
                            R.string.stats_last_week_format,
                            repsAvgPerDay,
                            repsAvgPerDayLastWeek,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // Favorite exercise
            val context = LocalContext.current
            if (snapshot.perExerciseCounts.isNotEmpty()) {
                val favorite = snapshot.perExerciseCounts.maxByOrNull { it.value }

                Text(
                    text = stringResource(R.string.stats_favorite_exercise),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .semantics { heading() },
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (favorite != null) {
                            StatRow(
                                label = ExerciseConfig.resolveDisplayName(context, favorite.key),
                                value = pluralStringResource(R.plurals.stats_times_format, favorite.value, favorite.value),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                // Exercise distribution
                Text(
                    text = stringResource(R.string.stats_exercise_distribution),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .semantics { heading() },
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        snapshot.perExerciseCounts
                            .entries
                            .sortedByDescending { it.value }
                            .forEach { (name, count) ->
                                val reps = snapshot.perExerciseReps[name] ?: 0
                                StatRow(
                                    label = ExerciseConfig.resolveDisplayName(context, name),
                                    value = stringResource(
                                        R.string.stats_exercise_detail,
                                        pluralStringResource(R.plurals.stats_times_format, count, count),
                                        pluralStringResource(R.plurals.stats_reps_count, reps, reps),
                                    ),
                                )
                            }
                    }
                }
            }

            // Recent activity (last 7 days, only days with activity)
            val recordsByDay = breakRecords.groupBy { it.dateString }
            val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
            val recentDays = (0..6)
                .map { today.minusDays(it.toLong()) }
                .filter { recordsByDay.containsKey(it.toString()) }

            if (recentDays.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.stats_recent_activity),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .semantics { heading() },
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        for (date in recentDays) {
                            val count = recordsByDay[date.toString()]?.size ?: 0
                            StatRow(
                                label = date.format(dateFormatter),
                                value = pluralStringResource(R.plurals.stats_breaks_count, count, count),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

internal data class WeeklyAggregates(
    val thisWeekBreaks: Int,
    val thisWeekReps: Int,
    val thisWeekBreaksAvg: String,
    val thisWeekRepsAvg: String,
    val lastWeekBreaks: Int,
    val lastWeekReps: Int,
    val lastWeekBreaksAvg: String,
    val lastWeekRepsAvg: String,
)

internal fun computeWeeklyAggregates(
    breakRecords: List<BreakRecord>,
    today: LocalDate,
): WeeklyAggregates {
    val weekStart = today.minusDays(6)
    val lastWeekStart = today.minusDays(13)
    val lastWeekEnd = today.minusDays(7)
    val datedRecords = breakRecords.mapNotNull { record ->
        try {
            LocalDate.parse(record.dateString) to record
        } catch (_: Exception) {
            null
        }
    }
    val firstRecordDate = datedRecords.minOfOrNull { it.first }
    val thisWeekRecords = datedRecords
        .filter { (date, _) -> !date.isBefore(weekStart) && !date.isAfter(today) }
        .map { it.second }
    val lastWeekRecords = datedRecords
        .filter { (date, _) -> !date.isBefore(lastWeekStart) && !date.isAfter(lastWeekEnd) }
        .map { it.second }
    val breaksThisWeek = thisWeekRecords.size
    val repsThisWeek = thisWeekRecords.sumOf { it.reps }
    val breaksLastWeek = lastWeekRecords.size
    val repsLastWeek = lastWeekRecords.sumOf { it.reps }
    val thisWeekDays = trackedDaysInWindow(firstRecordDate, weekStart, today)
    val lastWeekDays = trackedDaysInWindow(firstRecordDate, lastWeekStart, lastWeekEnd)

    return WeeklyAggregates(
        thisWeekBreaks = breaksThisWeek,
        thisWeekReps = repsThisWeek,
        thisWeekBreaksAvg = formatAverage(breaksThisWeek, thisWeekDays),
        thisWeekRepsAvg = formatAverage(repsThisWeek, thisWeekDays),
        lastWeekBreaks = breaksLastWeek,
        lastWeekReps = repsLastWeek,
        lastWeekBreaksAvg = formatAverage(breaksLastWeek, lastWeekDays),
        lastWeekRepsAvg = formatAverage(repsLastWeek, lastWeekDays),
    )
}

/**
 * Days of the window [windowStart, windowEnd] that lie on or after the first recorded break.
 * Days before the first break would otherwise dilute the average during the first week of use.
 */
internal fun trackedDaysInWindow(
    firstRecordDate: LocalDate?,
    windowStart: LocalDate,
    windowEnd: LocalDate,
): Long {
    if (firstRecordDate == null || firstRecordDate.isAfter(windowEnd)) {
        return 0L
    }
    val effectiveStart = if (firstRecordDate.isAfter(windowStart)) firstRecordDate else windowStart

    return ChronoUnit.DAYS.between(effectiveStart, windowEnd) + 1
}

internal fun formatAverage(total: Int, days: Long): String {
    if (total <= 0 || days <= 0L) {
        return "0"
    }

    return "%.1f".format(total.toFloat() / days)
}

@Composable
private fun StatRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StatsScreenPreview() {
    OfficeBreakTheme {
        val today = LocalDate.now()
        val sampleRecords = listOf(
            BreakRecord("Push Ups", 10, System.currentTimeMillis(), today.toString()),
            BreakRecord("Squats", 15, System.currentTimeMillis(), today.minusDays(1).toString()),
            BreakRecord("Push Ups", 12, System.currentTimeMillis(), today.minusDays(2).toString()),
            BreakRecord("Lunges", 8, System.currentTimeMillis(), today.minusDays(8).toString()),
            BreakRecord("Push Ups", 10, System.currentTimeMillis(), today.minusDays(9).toString()),
        )
        StatsScreen(
            snapshot = StatsSnapshot(
                totalBreaksAllTime = 42,
                totalRepsAllTime = 520,
                currentStreakDays = 5,
                lastBreakDateString = today.toString(),
                longestStreakDays = 12,
                perExerciseCounts = mapOf("Push Ups" to 15, "Squats" to 12, "Lunges" to 10),
                perExerciseReps = mapOf("Push Ups" to 180, "Squats" to 150, "Lunges" to 120),
            ),
            breakRecords = sampleRecords,
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StatsScreenEmptyPreview() {
    OfficeBreakTheme {
        StatsScreen(
            snapshot = StatsSnapshot(),
            breakRecords = emptyList(),
            onBack = {},
        )
    }
}
