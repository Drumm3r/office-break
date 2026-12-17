package de.mysportsmate.officebreak.ui.screen

import android.content.Context
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.mysportsmate.officebreak.R
import de.mysportsmate.officebreak.data.DEFAULT_WEEK_SCHEDULE
import de.mysportsmate.officebreak.data.DaySchedule
import de.mysportsmate.officebreak.data.ExerciseMode
import de.mysportsmate.officebreak.ui.theme.OfficeBreakTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OnboardingScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun click(textRes: Int) =
        composeRule.onNodeWithText(context.getString(textRes)).performClick()

    private fun toggleSwitch(index: Int) =
        composeRule.onAllNodes(isToggleable())[index].performScrollTo().performClick()

    @Test
    fun workScheduleSurvivesRotation() {
        var configured: Triple<Boolean, Boolean, List<DaySchedule>>? = null
        val restorationTester = StateRestorationTester(composeRule)
        restorationTester.setContent {
            OfficeBreakTheme {
                OnboardingScreen(
                    onComplete = { _, _ -> },
                    onWorkScheduleConfigured = { enabled, autoMode, schedule ->
                        configured = Triple(enabled, autoMode, schedule)
                    },
                )
            }
        }
        click(R.string.onboarding_level_beginner)
        click(R.string.onboarding_next)
        click(R.string.exercise_mode_office)
        click(R.string.onboarding_next)
        toggleSwitch(0) // work schedule
        toggleSwitch(1) // mode per day, writes the chosen mode into every day

        restorationTester.emulateSavedInstanceStateRestore()

        click(R.string.onboarding_next)
        click(R.string.onboarding_start)
        val expectedSchedule = DEFAULT_WEEK_SCHEDULE.map { it.copy(defaultMode = ExerciseMode.OFFICE) }
        assertEquals(Triple(true, true, expectedSchedule), configured)
    }
}
