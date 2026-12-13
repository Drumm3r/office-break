package de.mysportsmate.officebreak.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import de.mysportsmate.officebreak.R
import de.mysportsmate.officebreak.ui.theme.OfficeBreakTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Largest size of the countdown ring; the idle start button reuses it to sit exactly on the ring. */
val COUNTDOWN_RING_MAX_SIZE = 280.dp

/** Gap between the countdown ring and the stop button on the running screen. */
val RUNNING_CONTROLS_SPACING = 48.dp

/** Height of the stop button below the countdown ring on the running screen. */
val RUNNING_STOP_BUTTON_HEIGHT = 56.dp
@Composable
fun CountdownDisplay(
    remainingSeconds: Long,
    totalSeconds: Long,
    modifier: Modifier = Modifier,
) {
    val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds else 0f
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val timeText = formatTime(remainingSeconds)
    val remainingMinutes = (remainingSeconds / 60).toInt()
    val remainingSecs = (remainingSeconds % 60).toInt()
    val description = stringResource(
        R.string.countdown_remaining_description,
        remainingMinutes,
        remainingSecs,
    )

    BoxWithConstraints(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = description
            progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f)
        },
        contentAlignment = Alignment.Center,
    ) {
        val sizeDp = minOf(maxWidth, maxHeight, COUNTDOWN_RING_MAX_SIZE)

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(sizeDp),
        ) {
            Canvas(modifier = Modifier.size(sizeDp)) {
                val strokeWidth = 12.dp.toPx()
                val arcSize = size.minDimension - strokeWidth
                val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

                // Track
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(arcSize, arcSize),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )

                // Progress
                drawArc(
                    color = primaryColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(arcSize, arcSize),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }

            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CountdownDisplayPreview() {
    OfficeBreakTheme {
        CountdownDisplay(
            remainingSeconds = 754,
            totalSeconds = 1800,
        )
    }
}

private fun formatTime(totalSeconds: Long): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60

    return "%02d:%02d".format(minutes, seconds)
}
