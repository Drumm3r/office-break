package de.mysportsmate.officebreak.ui.screen

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.mysportsmate.officebreak.R
import de.mysportsmate.officebreak.data.AchievementState
import de.mysportsmate.officebreak.data.DEFAULT_WEEK_SCHEDULE
import de.mysportsmate.officebreak.data.ExerciseMode
import de.mysportsmate.officebreak.data.SettingsRepository
import de.mysportsmate.officebreak.data.StatsSnapshot
import de.mysportsmate.officebreak.ui.theme.OfficeBreakTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The phone's back button or gesture must leave a sub screen like its back arrow, not close the app. */
@RunWith(AndroidJUnit4::class)
class SystemBackTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun pressBack() {
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()
    }

    private fun assertBackLeavesScreen(screen: @Composable (onBack: () -> Unit) -> Unit) {
        var backCalls = 0
        composeRule.setContent { OfficeBreakTheme { screen { backCalls++ } } }

        pressBack()

        assertEquals(1, backCalls)
        assertFalse(composeRule.activity.isFinishing)
    }

    @Test
    fun settings() = assertBackLeavesScreen { onBack ->
        SettingsScreen(
            language = SettingsRepository.LANGUAGE_SYSTEM,
            beepVolume = 80,
            vibrationEnabled = true,
            themeMode = SettingsRepository.THEME_SYSTEM,
            keepScreenOn = false,
            autoRestart = true,
            dynamicIncreaseEnabled = false,
            beepCount = 3,
            ttsEnabled = false,
            trackingEnabled = true,
            onLanguageChange = {},
            onBeepVolumeChange = {},
            onBeepVolumePreview = {},
            onVibrationEnabledChange = {},
            onThemeModeChange = {},
            onKeepScreenOnChange = {},
            onAutoRestartChange = {},
            onDynamicIncreaseEnabledChange = {},
            onBeepCountChange = {},
            onTtsEnabledChange = {},
            customSoundUri = null,
            onCustomSoundSelected = {},
            onCustomSoundCleared = {},
            onCustomSoundPreview = {},
            isPreviewPlaying = false,
            onStopPreview = {},
            workScheduleEnabled = true,
            weekSchedule = DEFAULT_WEEK_SCHEDULE,
            autoModeByDayEnabled = false,
            onWorkScheduleEnabledChange = {},
            onAutoModeByDayEnabledChange = {},
            onDayScheduleChange = { _, _ -> },
            onTrackingEnabledChange = {},
            onResetStats = {},
            onExportToUri = {},
            onImportFromUri = {},
            onOpenKofi = {},
            onOpenImprint = {},
            onOpenPrivacy = {},
            cloudBackupEnabled = true,
            onCloudBackupEnabledChange = {},
            devModeEnabled = false,
            settingsDump = null,
            onDevModeEnabledChange = {},
            onResetDonationPrompt = {},
            onResetOnboarding = {},
            onShowDataStoreDump = {},
            onDismissSettingsDump = {},
            onClearAllData = {},
            onBack = onBack,
        )
    }

    @Test
    fun stats() = assertBackLeavesScreen { onBack ->
        StatsScreen(snapshot = StatsSnapshot(), breakRecords = emptyList(), onBack = onBack)
    }

    @Test
    fun achievements() = assertBackLeavesScreen { onBack ->
        AchievementsScreen(snapshot = StatsSnapshot(), achievementState = AchievementState(), onBack = onBack)
    }

    @Test
    fun exerciseSettings() = assertBackLeavesScreen { onBack ->
        ExerciseSettingsScreen(
            exercises = emptyList(),
            exerciseMode = ExerciseMode.HOME_WORKOUT,
            onModeChange = {},
            onToggle = {},
            onAdd = {},
            onRemove = {},
            onBack = onBack,
        )
    }

    @Test
    fun onboarding_goesBackOneStep() {
        composeRule.setContent { OfficeBreakTheme { OnboardingScreen(onComplete = { _, _ -> }) } }
        val activity = composeRule.activity
        fun text(id: Int) = composeRule.onNodeWithText(activity.getString(id))
        text(R.string.onboarding_level_beginner).performClick()
        text(R.string.onboarding_next).performClick()
        text(R.string.onboarding_mode_title).assertIsDisplayed()

        pressBack()

        text(R.string.onboarding_mode_title).assertDoesNotExist()
        text(R.string.onboarding_level_beginner).assertIsDisplayed()
        assertFalse(activity.isFinishing)
    }

    @Test
    fun onboarding_firstStepLeavesBackToTheSystem() {
        composeRule.setContent { OfficeBreakTheme { OnboardingScreen(onComplete = { _, _ -> }) } }
        composeRule.waitForIdle()

        assertFalse(composeRule.activity.onBackPressedDispatcher.hasEnabledCallbacks())

        composeRule.onNodeWithText(composeRule.activity.getString(R.string.onboarding_level_beginner)).performClick()
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.onboarding_next)).performClick()
        composeRule.waitForIdle()

        assertTrue(composeRule.activity.onBackPressedDispatcher.hasEnabledCallbacks())
    }
}
