package de.mysportsmate.officebreak.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.mysportsmate.officebreak.R
import de.mysportsmate.officebreak.ui.theme.OfficeBreakTheme
import kotlin.math.roundToInt

@Composable
fun TimerSetup(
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
    modifier: Modifier = Modifier,
    showTitle: Boolean = true,
) {
    var showTimeInputDialog by rememberSaveable { mutableStateOf(false) }

    if (showTimeInputDialog) {
        TimeInputDialog(
            initialHours = hours,
            initialMinutes = minutes,
            onConfirm = { h, m ->
                onHoursChange(h)
                onMinutesChange(m)
                showTimeInputDialog = false
            },
            onDismiss = { showTimeInputDialog = false },
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showTitle) {
            Text(
                text = stringResource(R.string.timer_interval_label),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        Text(
            text = stringResource(R.string.timer_interval_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "%02d:%02d".format(hours, minutes),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button) { showTimeInputDialog = true }
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )

        Text(
            text = stringResource(R.string.tap_to_enter),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(32.dp))

        SliderRow(
            label = stringResource(R.string.hours_label),
            value = hours,
            range = 0f..4f,
            onValueChange = onHoursChange,
        )

        Spacer(modifier = Modifier.height(16.dp))

        SliderRow(
            label = stringResource(R.string.minutes_label),
            value = minutes,
            range = 0f..59f,
            onValueChange = onMinutesChange,
        )

        Spacer(modifier = Modifier.height(24.dp))

        SliderRow(
            label = stringResource(R.string.reps_min_label),
            value = repsMin,
            range = 1f..50f,
            onValueChange = onRepsMinChange,
        )

        Spacer(modifier = Modifier.height(16.dp))

        SliderRow(
            label = stringResource(R.string.reps_max_label),
            value = if (repsLinked) repsMin else repsMax,
            range = 1f..50f,
            onValueChange = onRepsMaxChange,
            enabled = !repsLinked,
            trailingLabelContent = {
                IconButton(
                    onClick = { onRepsLinkedChange(!repsLinked) },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = if (repsLinked) Icons.Outlined.Link else Icons.Outlined.LinkOff,
                        contentDescription = stringResource(R.string.reps_link_description),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            },
        )
    }
}

@Composable
private fun TimeInputDialog(
    initialHours: Int,
    initialMinutes: Int,
    onConfirm: (hours: Int, minutes: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var hoursText by rememberSaveable { mutableStateOf(initialHours.toString()) }
    var minutesText by rememberSaveable { mutableStateOf(initialMinutes.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.enter_time)) },
        text = {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = hoursText,
                    onValueChange = { input ->
                        if (input.length <= 2 && input.all { it.isDigit() }) {
                            hoursText = input
                        }
                    },
                    label = { Text(stringResource(R.string.hours_label)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                    ),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.headlineLarge.copy(
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier.weight(1f),
                )

                Text(
                    text = ":",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )

                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { input ->
                        if (input.length <= 2 && input.all { it.isDigit() }) {
                            minutesText = input
                        }
                    },
                    label = { Text(stringResource(R.string.minutes_label)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.headlineLarge.copy(
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier.weight(1f),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val h = (hoursText.toIntOrNull() ?: 0).coerceIn(0, 4)
                    val m = (minutesText.toIntOrNull() ?: 0).coerceIn(0, 59)
                    onConfirm(h, m)
                },
            ) {
                Text(stringResource(R.string.dialog_confirm_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.reset_confirm_no))
            }
        },
    )
}

@Composable
private fun SliderRow(
    label: String,
    value: Int,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Int) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    trailingLabelContent: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.38f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
            )
            if (trailingLabelContent != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingLabelContent()
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = range,
            steps = (range.endInclusive - range.start).toInt() - 1,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = label },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TimerSetupPreview() {
    OfficeBreakTheme {
        TimerSetup(
            hours = 0,
            minutes = 30,
            repsMin = 10,
            repsMax = 10,
            repsLinked = true,
            onHoursChange = {},
            onMinutesChange = {},
            onRepsMinChange = {},
            onRepsMaxChange = {},
            onRepsLinkedChange = {},
        )
    }
}
