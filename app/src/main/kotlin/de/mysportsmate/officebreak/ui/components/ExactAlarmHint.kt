package de.mysportsmate.officebreak.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import de.mysportsmate.officebreak.R
import de.mysportsmate.officebreak.service.WorkScheduleManager
import de.mysportsmate.officebreak.ui.theme.OfficeBreakTheme

/**
 * Asks for the "Alarms & reminders" access while it is missing; shows nothing once it is granted.
 * The state is re-read on resume because the user grants it in the system settings.
 */
@Composable
fun ExactAlarmHint(
    modifier: Modifier = Modifier,
    canScheduleExactAlarms: (Context) -> Boolean = WorkScheduleManager::canScheduleExactAlarms,
) {
    val context = LocalContext.current
    var exactAlarmsAllowed by remember { mutableStateOf(canScheduleExactAlarms(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        exactAlarmsAllowed = canScheduleExactAlarms(context)
    }

    if (!exactAlarmsAllowed) {
        ExactAlarmHintCard(onAllow = { openExactAlarmSettings(context) }, modifier = modifier)
    }
}

@Composable
private fun ExactAlarmHintCard(onAllow: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 4.dp),
        ) {
            Text(
                text = stringResource(R.string.exact_alarm_hint),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            TextButton(onClick = onAllow) {
                Text(
                    text = stringResource(R.string.exact_alarm_allow),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

private fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    try {
        context.startActivity(
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:${context.packageName}".toUri()),
        )
    } catch (e: ActivityNotFoundException) {
        Log.w("ExactAlarmHint", "No settings screen for exact alarms", e)
    }
}

@Preview(showBackground = true)
@Composable
private fun ExactAlarmHintCardPreview() {
    OfficeBreakTheme {
        ExactAlarmHintCard(onAllow = {})
    }
}
