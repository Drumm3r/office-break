package de.mysportsmate.officebreak.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.mysportsmate.officebreak.R
import de.mysportsmate.officebreak.ui.theme.OfficeBreakTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExactAlarmHintTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private var accessGranted = false

    private fun setHint() {
        composeRule.setContent {
            OfficeBreakTheme {
                ExactAlarmHint(canScheduleExactAlarms = { accessGranted })
            }
        }
    }

    private fun hint() = composeRule.onNodeWithText(composeRule.activity.getString(R.string.exact_alarm_hint))

    private fun allowButton() = composeRule.onNodeWithText(composeRule.activity.getString(R.string.exact_alarm_allow))

    private fun leaveAndReturn() {
        composeRule.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        composeRule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
    }

    @Test
    fun hiddenWhenAccessIsGranted() {
        accessGranted = true
        setHint()

        hint().assertDoesNotExist()
        allowButton().assertDoesNotExist()
    }

    @Test
    fun disappearsAfterAccessWasGrantedInTheSettings() {
        setHint()
        hint().assertIsDisplayed()
        allowButton().assertIsDisplayed()

        accessGranted = true
        leaveAndReturn()

        hint().assertDoesNotExist()
    }

    @Test
    fun staysWhenReturningWithoutGrantingAccess() {
        setHint()

        leaveAndReturn()

        hint().assertIsDisplayed()
    }
}
