package de.mysportsmate.officebreak.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import de.mysportsmate.officebreak.R
import de.mysportsmate.officebreak.ui.theme.OfficeBreakTheme

/** Space the running screen reserves below the countdown ring (spacer plus stop button). */
private val RUNNING_CONTROLS_BELOW_RING = RUNNING_CONTROLS_SPACING + RUNNING_STOP_BUTTON_HEIGHT

private val HEADER_CIRCLE_MIN_GAP = 32.dp

private val COLLAPSED_BOTTOM_PADDING = 24.dp

/** Keeps the start label readable when the circle has to shrink in landscape. */
private val SIDE_BY_SIDE_CIRCLE_MIN_SIZE = 160.dp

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
            CollapsedLayout(header = header) {
                Button(
                    onClick = onStart,
                    shape = CircleShape,
                    modifier = Modifier.semantics { contentDescription = startDescription },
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
 * space of the stop button below it, centred in the viewport), with [header] pinned to the top.
 * When the header would come closer than [HEADER_CIRCLE_MIN_GAP] (small screens) the circle moves
 * down below it and the content scrolls. In landscape, where that would cut the circle off, header
 * and circle sit side by side instead and the circle shrinks to the available height. Header and
 * circle are measured in the same layout pass, so there is no intermediate frame with a wrong position.
 */
@Composable
private fun CollapsedLayout(
    header: @Composable () -> Unit,
    circle: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val viewportHeight = maxHeight
        val isLandscape = maxWidth > maxHeight
        val circleSize = minOf(maxWidth, maxHeight, COUNTDOWN_RING_MAX_SIZE)

        Layout(
            content = {
                header()
                circle()
            },
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) { measurables, constraints ->
            val (headerMeasurable, circleMeasurable) = measurables
            val width = constraints.maxWidth
            val viewportPx = viewportHeight.roundToPx()
            val bottomPadding = COLLAPSED_BOTTOM_PADDING.roundToPx()
            val stackedCirclePx = circleSize.roundToPx()
            val stackedHeight = headerMeasurable.maxIntrinsicHeight(width) +
                HEADER_CIRCLE_MIN_GAP.roundToPx() + stackedCirclePx + bottomPadding

            if (isLandscape && stackedHeight > viewportPx) {
                val half = width / 2
                val headerPlaceable = headerMeasurable.measure(Constraints(maxWidth = half))
                val circlePx = minOf(viewportPx - bottomPadding, half - bottomPadding, stackedCirclePx)
                    .coerceAtLeast(SIDE_BY_SIDE_CIRCLE_MIN_SIZE.roundToPx())
                val circlePlaceable = circleMeasurable.measure(Constraints.fixed(circlePx, circlePx))
                val height = maxOf(viewportPx, headerPlaceable.height + bottomPadding, circlePx + bottomPadding)
                val contentHeight = height - bottomPadding

                return@Layout layout(width, height) {
                    headerPlaceable.placeRelative(
                        (half - headerPlaceable.width) / 2,
                        (contentHeight - headerPlaceable.height) / 2,
                    )
                    circlePlaceable.placeRelative(
                        half + (half - circlePlaceable.width) / 2,
                        (contentHeight - circlePlaceable.height) / 2,
                    )
                }
            }

            val headerPlaceable = headerMeasurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
            val circlePlaceable = circleMeasurable.measure(Constraints.fixed(stackedCirclePx, stackedCirclePx))

            val centredTop = (viewportPx - circlePlaceable.height - RUNNING_CONTROLS_BELOW_RING.roundToPx()) / 2
            val minTop = headerPlaceable.height + HEADER_CIRCLE_MIN_GAP.roundToPx()
            val circleTop = maxOf(centredTop, minTop)
            val height = maxOf(
                viewportPx,
                circleTop + circlePlaceable.height + bottomPadding,
            )

            layout(width, height) {
                headerPlaceable.placeRelative((width - headerPlaceable.width) / 2, 0)
                circlePlaceable.placeRelative((width - circlePlaceable.width) / 2, circleTop)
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
    val description = stringResource(R.string.timer_summary_edit_description, summary)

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
                contentDescription = description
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
                modifier = Modifier.weight(1f, fill = false),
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

@Preview(showBackground = true, name = "Collapsed landscape", widthDp = 640, heightDp = 250)
@Composable
private fun IdleTimerPanelLandscapePreview() {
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
