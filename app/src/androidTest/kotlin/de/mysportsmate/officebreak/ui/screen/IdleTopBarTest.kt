package de.mysportsmate.officebreak.ui.screen

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.mysportsmate.officebreak.R
import de.mysportsmate.officebreak.ui.theme.OfficeBreakTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IdleTopBarTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private var settingsClicks = 0

    private fun setTopBar(workScheduleEnabled: Boolean, accessGranted: Boolean) {
        composeRule.setContent {
            OfficeBreakTheme {
                IdleTopBar(
                    workScheduleEnabled = workScheduleEnabled,
                    onOpenStats = {},
                    onOpenAchievements = {},
                    onOpenExercises = {},
                    onOpenSettings = { settingsClicks++ },
                    canScheduleExactAlarms = { accessGranted },
                )
            }
        }
    }

    private fun hint() = composeRule.onNodeWithText(context.getString(R.string.exact_alarm_hint))

    @Test
    fun showsTheHintWhenTheScheduleIsOnAndTheAccessIsMissing() {
        setTopBar(workScheduleEnabled = true, accessGranted = false)

        hint().assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.exact_alarm_allow)).assertIsDisplayed()
    }

    @Test
    fun hidesTheHintWhenTheAccessIsGranted() {
        setTopBar(workScheduleEnabled = true, accessGranted = true)

        hint().assertDoesNotExist()
    }

    @Test
    fun hidesTheHintWhenTheScheduleIsOff() {
        setTopBar(workScheduleEnabled = false, accessGranted = false)

        hint().assertDoesNotExist()
    }

    @Test
    fun iconsStayUsableWithTheHint() {
        setTopBar(workScheduleEnabled = true, accessGranted = false)

        composeRule.onNodeWithContentDescription(context.getString(R.string.settings_title)).performClick()

        assertEquals(1, settingsClicks)
    }
}
