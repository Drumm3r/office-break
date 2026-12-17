package de.mysportsmate.officebreak.service

import androidx.datastore.preferences.core.edit
import de.mysportsmate.officebreak.data.FakeDataStore
import de.mysportsmate.officebreak.data.SettingsRepository
import de.mysportsmate.officebreak.ui.FakeTimerServiceController
import de.mysportsmate.officebreak.ui.FakeTimerServiceController.Call
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class StartTimerFromReminderTest {

    private val dataStore = FakeDataStore()
    private val timerStateHolder = TimerStateHolder()
    private val serviceController = FakeTimerServiceController()

    private suspend fun start() = startTimerFromReminder(dataStore, timerStateHolder, serviceController)

    private suspend fun storeInterval(hours: Int, minutes: Int) {
        dataStore.edit {
            it[SettingsRepository.KEY_TIMER_HOURS] = hours
            it[SettingsRepository.KEY_TIMER_MINUTES] = minutes
        }
    }

    @Test
    fun `starts with the stored interval and language`() = runTest {
        storeInterval(hours = 1, minutes = 15)
        dataStore.edit { it[SettingsRepository.KEY_LANGUAGE] = "de" }

        start()

        assertEquals(listOf<Call>(Call.Start(4500, "de")), serviceController.calls)
    }

    @Test
    fun `starts with the default interval when none is stored`() = runTest {
        start()

        val seconds = SettingsRepository.DEFAULT_HOURS * 3600L + SettingsRepository.DEFAULT_MINUTES * 60L
        assertEquals(listOf<Call>(Call.Start(seconds, SettingsRepository.LANGUAGE_SYSTEM)), serviceController.calls)
    }

    @Test
    fun `drops a leftover break alert or shift end`() = runTest {
        for (leftover in listOf(TimerState.Expired, TimerState.WorkEnded)) {
            timerStateHolder.update(leftover)

            start()

            assertEquals(TimerState.Idle, timerStateHolder.state.value)
        }
        assertEquals(2, serviceController.calls.size)
    }

    @Test
    fun `does not reset a timer that is already running`() = runTest {
        val running = TimerState.Running(remainingSeconds = 60, totalSeconds = 120)
        timerStateHolder.update(running)

        start()

        assertEquals(running, timerStateHolder.state.value)
    }

    @Test
    fun `drops the leftover state but starts nothing when no interval is set`() = runTest {
        storeInterval(hours = 0, minutes = 0)
        timerStateHolder.update(TimerState.Expired)

        start()

        assertEquals(TimerState.Idle, timerStateHolder.state.value)
        assertEquals(emptyList<Call>(), serviceController.calls)
    }
}
