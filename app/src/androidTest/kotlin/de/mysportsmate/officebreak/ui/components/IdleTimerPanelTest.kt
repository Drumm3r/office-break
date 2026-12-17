package de.mysportsmate.officebreak.ui.components

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.mysportsmate.officebreak.R
import de.mysportsmate.officebreak.ui.theme.OfficeBreakTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs

@RunWith(AndroidJUnit4::class)
class IdleTimerPanelTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private var startClicks = 0

    private fun setPanel(
        hours: Int = 0,
        minutes: Int = 45,
        width: Dp = 400.dp,
        height: Dp = 900.dp,
    ) {
        composeRule.setContent {
            var currentHours by remember { mutableStateOf(hours) }
            var currentMinutes by remember { mutableStateOf(minutes) }
            OfficeBreakTheme {
                Box(modifier = Modifier.size(width, height)) {
                    IdleTimerPanel(
                        hours = currentHours,
                        minutes = currentMinutes,
                        repsMin = 8,
                        repsMax = 12,
                        repsLinked = false,
                        onHoursChange = { currentHours = it },
                        onMinutesChange = { currentMinutes = it },
                        onRepsMinChange = {},
                        onRepsMaxChange = {},
                        onRepsLinkedChange = {},
                        onStart = { startClicks++ },
                    )
                }
            }
        }
    }

    private fun cardDescription(summary: String) =
        context.getString(R.string.timer_summary_edit_description, summary)

    private fun summary45Min() = context.getString(
        R.string.timer_summary_format,
        context.getString(R.string.timer_summary_minutes, 45),
        context.getString(R.string.timer_summary_reps_range, 8, 12),
    )

    private fun startDescription(minutes: Int) = context.getString(
        R.string.timer_start_description,
        context.resources.getQuantityString(R.plurals.interval_minutes_spoken, minutes, minutes),
    )

    private fun hasStateDescription(resId: Int) =
        SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, context.getString(resId))

    private fun settingsMarker() = composeRule.onNodeWithText(context.getString(R.string.tap_to_enter))

    @Test
    fun collapsedByDefault_showsSummaryAndRoundStartButton() {
        setPanel()

        composeRule.onNodeWithContentDescription(cardDescription(summary45Min()))
            .assertIsDisplayed()
            .assert(hasStateDescription(R.string.timer_config_collapsed))
        composeRule.onNodeWithContentDescription(startDescription(45)).assertIsDisplayed()
        settingsMarker().assertDoesNotExist()
    }

    @Test
    fun tappingCard_togglesSettings() {
        setPanel()
        val card = composeRule.onNodeWithContentDescription(cardDescription(summary45Min()))

        card.performClick()
        settingsMarker().assertIsDisplayed()
        card.assert(hasStateDescription(R.string.timer_config_expanded))

        card.performClick()
        settingsMarker().assertDoesNotExist()
        card.assert(hasStateDescription(R.string.timer_config_collapsed))
    }

    @Test
    fun noIntervalSet_showsSettingsAndDisablesStart() {
        setPanel(hours = 0, minutes = 0)

        settingsMarker().assertIsDisplayed()
        composeRule.onNodeWithContentDescription(startDescription(0)).assertIsNotEnabled()
    }

    @Test
    fun startFromCollapsedState_invokesOnStart() {
        setPanel()

        composeRule.onNodeWithContentDescription(startDescription(45)).performClick()

        assertEquals(1, startClicks)
    }

    @Test
    fun startFromExpandedState_invokesOnStart() {
        setPanel()

        composeRule.onNodeWithContentDescription(cardDescription(summary45Min())).performClick()
        composeRule.onNodeWithContentDescription(startDescription(45)).performClick()

        assertEquals(1, startClicks)
    }

    @Test
    fun tallScreen_startButtonSitsWhereTheCountdownRingIs() {
        val height = 900.dp
        setPanel(height = height)

        val bounds = composeRule.onNodeWithContentDescription(startDescription(45)).getUnclippedBoundsInRoot()
        val ringSize = COUNTDOWN_RING_MAX_SIZE
        val expectedTop = (height - ringSize - RUNNING_CONTROLS_SPACING - RUNNING_STOP_BUTTON_HEIGHT) / 2

        assertEquals(ringSize.value, (bounds.right - bounds.left).value, 1f)
        assertEquals(expectedTop.value, bounds.top.value, 1f)
    }

    @Test
    fun shortScreen_startButtonMovesBelowTheCard() {
        setPanel(height = 400.dp)

        val card = composeRule.onNodeWithContentDescription(cardDescription(summary45Min())).getUnclippedBoundsInRoot()
        val start = composeRule.onNodeWithContentDescription(startDescription(45)).getUnclippedBoundsInRoot()

        assertTrue(
            "start button (top ${start.top}) overlaps the summary card (bottom ${card.bottom})",
            start.top >= card.bottom,
        )
        assertTrue(abs(((start.left + start.right) / 2 - 200.dp).value) <= 1f)
    }

    @Test
    fun landscape_startButtonIsFullyVisibleNextToTheCard() {
        val height = 250.dp
        setPanel(width = 640.dp, height = height)

        val card = composeRule.onNodeWithContentDescription(cardDescription(summary45Min())).getUnclippedBoundsInRoot()
        val start = composeRule.onNodeWithContentDescription(startDescription(45)).getUnclippedBoundsInRoot()

        assertTrue("start button (left ${start.left}) overlaps the card (right ${card.right})", start.left >= card.right)
        assertTrue("start button is cut off: ${start.top}..${start.bottom}", start.top >= 0.dp && start.bottom <= height)
        assertEquals((start.right - start.left).value, (start.bottom - start.top).value, 1f)
    }
}
