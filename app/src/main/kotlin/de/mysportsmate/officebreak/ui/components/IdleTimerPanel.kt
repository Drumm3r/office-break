package de.mysportsmate.officebreak.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.mysportsmate.officebreak.R
import de.mysportsmate.officebreak.ui.theme.OfficeBreakTheme

/** Same cap as [CountdownDisplay] so the start button turns into the countdown ring in place. */
private val START_CIRCLE_MAX_SIZE = 280.dp

/** Spacer (48dp) plus stop button (56dp) below the ring on the running screen. */
private val RUNNING_CONTROLS_BELOW_RING = 104.dp

private val HEADER_CIRCLE_MIN_GAP = 32.dp

/**
 * Start screen content for the idle timer: a summary card and a large round start button.
 * Tapping the card reveals [TimerSetup]; the expanded state is intentionally not persisted.
 */
@Composable
fun IdleTimerPanel(
    hours: Int,
    minutes: Int,
    repsMin: Int,
    repsMax: Int,
    repsLinked: Boolean,
    onHoursChange: (Int) -> Unit,
    onMinutesChange: (Int) -> Unit,
    onRepsMinChange: (Int) -> Unit,
    onRepsMaxChange: (Int) -> Unit,
    onRepsLinkedChange: (Boolean) -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
) {
    var expandedByUser by rememberSaveable { mutableStateOf(initiallyExpanded) }
    val intervalSet = TimerSummary.isIntervalSet(hours, minutes)
    // Without an interval there is nothing to start, so the settings stay open.
    val expanded = expandedByUser || !intervalSet

    val summary = summaryText(hours, minutes, repsMin, repsMax, repsLinked)
    val startDescription = stringResource(R.string.timer_start_description, spokenInterval(hours, minutes))
    val header: @Composable () -> Unit = {
        IntervalHeader(
            summary = summary,
            expanded = expanded,
            enabled = intervalSet,
            onToggle = { expandedByUser = !expanded },
        )
    }

    AnimatedContent(
        targetState = expanded,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "idle_panel",
        modifier = modifier,
    ) { isExpanded ->
        if (isExpanded) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
            ) {
                header()
                TimerSetup(
                    hours = hours,
                    minutes = minutes,
                    repsMin = repsMin,
                    repsMax = repsMax,
                    repsLinked = repsLinked,
                    onHoursChange = onHoursChange,
                    onMinutesChange = onMinutesChange,
                    onRepsMinChange = onRepsMinChange,
                    onRepsMaxChange = onRepsMaxChange,
                    onRepsLinkedChange = onRepsLinkedChange,
                    showTitle = false,
                    modifier = Modifier.padding(top = 16.dp),
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = onStart,
                    enabled = intervalSet,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 48.dp)
                        .height(56.dp)
                        .semantics { contentDescription = startDescription },
                ) {
                    Text(
                        text = stringResource(R.string.timer_start),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }
        } else {
            CollapsedLayout(header = header) { circleSize ->
                Button(
                    onClick = onStart,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(circleSize)
                        .semantics { contentDescription = startDescription },
                ) {
                    Text(
                        text = stringResource(R.string.timer_start),
                        style = MaterialTheme.typography.displaySmall,
                    )
                }
            }
        }
    }
}

/**
 * Places [circle] exactly where the running screen draws the countdown ring (ring plus the
 * space of the stop button below it, centred), with [header] pinned to the top. Falls back to a
 * stacked, scrollable layout when the header would overlap the circle (small screens, landscape).
 */
@Composable
private fun CollapsedLayout(
    header: @Composable () -> Unit,
    circle: @Composable (Dp) -> Unit,
) {
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val circleSize = minOf(maxWidth, maxHeight, START_CIRCLE_MAX_SIZE)
        val circleTop = (maxHeight - circleSize - RUNNING_CONTROLS_BELOW_RING) / 2
        val headerBottom = with(density) { headerHeightPx.toDp() } + HEADER_CIRCLE_MIN_GAP
        val fitsOverlay = circleTop >= headerBottom

        if (fitsOverlay) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize(),
            ) {
                circle(circleSize)
                Spacer(modifier = Modifier.height(RUNNING_CONTROLS_BELOW_RING))
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .onSizeChanged { headerHeightPx = it.height },
            ) {
                header()
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
            ) {
                Box(modifier = Modifier.onSizeChanged { headerHeightPx = it.height }) {
                    header()
                }
                Spacer(modifier = Modifier.height(HEADER_CIRCLE_MIN_GAP))
                circle(circleSize)
            }
        }
    }
}

@Composable
private fun IntervalHeader(
    summary: String,
    expanded: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
    ) {
        Text(
            text = stringResource(R.string.timer_interval_label),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(12.dp))
        TimerSummaryCard(
            summary = summary,
            expanded = expanded,
            enabled = enabled,
            onToggle = onToggle,
        )
    }
}

@Composable
private fun TimerSummaryCard(
    summary: String,
    expanded: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    val state = stringResource(if (expanded) R.string.timer_config_expanded else R.string.timer_config_collapsed)
    val editLabel = stringResource(R.string.timer_summary_edit_description)

    Surface(
        onClick = onToggle,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = "$editLabel: $summary"
                stateDescription = state
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Text(
                text = summary,
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Outlined.Edit,
                contentDescription = null,
            )
        }
    }
}

@Composable
private fun summaryText(hours: Int, minutes: Int, repsMin: Int, repsMax: Int, repsLinked: Boolean): String {
    val interval = when (val i = TimerSummary.interval(hours, minutes)) {
        is IntervalSummary.HoursMinutes -> stringResource(R.string.timer_summary_hours_minutes, i.hours, i.minutes)
        is IntervalSummary.Hours -> stringResource(R.string.timer_summary_hours, i.hours)
        is IntervalSummary.Minutes -> stringResource(R.string.timer_summary_minutes, i.minutes)
    }
    val reps = when (val r = TimerSummary.reps(repsMin, repsMax, repsLinked)) {
        is RepsSummary.Single -> stringResource(R.string.timer_summary_reps_single, r.reps)
        is RepsSummary.Range -> stringResource(R.string.timer_summary_reps_range, r.min, r.max)
    }
    return stringResource(R.string.timer_summary_format, interval, reps)
}

@Composable
private fun spokenInterval(hours: Int, minutes: Int): String =
    when (val i = TimerSummary.interval(hours, minutes)) {
        is IntervalSummary.HoursMinutes ->
            pluralStringResource(R.plurals.interval_hours_spoken, i.hours, i.hours) + " " +
                pluralStringResource(R.plurals.interval_minutes_spoken, i.minutes, i.minutes)
        is IntervalSummary.Hours -> pluralStringResource(R.plurals.interval_hours_spoken, i.hours, i.hours)
        is IntervalSummary.Minutes -> pluralStringResource(R.plurals.interval_minutes_spoken, i.minutes, i.minutes)
    }

@Composable
private fun IdleTimerPanelPreviewContent(hours: Int, minutes: Int, expanded: Boolean) {
    OfficeBreakTheme {
        Surface {
            IdleTimerPanel(
                hours = hours,
                minutes = minutes,
                repsMin = 8,
                repsMax = 12,
                repsLinked = false,
                onHoursChange = {},
                onMinutesChange = {},
                onRepsMinChange = {},
                onRepsMaxChange = {},
                onRepsLinkedChange = {},
                onStart = {},
                initiallyExpanded = expanded,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Preview(showBackground = true, name = "Collapsed", heightDp = 800)
@Composable
private fun IdleTimerPanelCollapsedPreview() {
    IdleTimerPanelPreviewContent(hours = 0, minutes = 45, expanded = false)
}

@Preview(showBackground = true, name = "Expanded", heightDp = 900)
@Composable
private fun IdleTimerPanelExpandedPreview() {
    IdleTimerPanelPreviewContent(hours = 1, minutes = 30, expanded = true)
}

@Preview(showBackground = true, name = "No interval set", heightDp = 900)
@Composable
private fun IdleTimerPanelZeroPreview() {
    IdleTimerPanelPreviewContent(hours = 0, minutes = 0, expanded = false)
}
