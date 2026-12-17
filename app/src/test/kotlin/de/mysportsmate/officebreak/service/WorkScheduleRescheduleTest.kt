package de.mysportsmate.officebreak.service

import android.content.Context
import androidx.datastore.preferences.core.edit
import de.mysportsmate.officebreak.data.AppJson
import de.mysportsmate.officebreak.data.DEFAULT_WEEK_SCHEDULE
import de.mysportsmate.officebreak.data.DaySchedule
import de.mysportsmate.officebreak.data.FakeDataStore
import de.mysportsmate.officebreak.data.SettingsRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import org.junit.After
import org.junit.Before
import org.junit.Test

class WorkScheduleRescheduleTest {

    private val context = mockk<Context>()
    private val dataStore = FakeDataStore()

    @Before
    fun setUp() {
        mockkObject(WorkScheduleManager)
        every { WorkScheduleManager.scheduleNextWorkStartReminder(any(), any()) } returns Unit
    }

    @After
    fun tearDown() {
        unmockkObject(WorkScheduleManager)
    }

    private suspend fun store(enabled: Boolean?, scheduleJson: String?) {
        dataStore.edit { prefs ->
            enabled?.let { prefs[SettingsRepository.KEY_WORK_SCHEDULE_ENABLED] = it }
            scheduleJson?.let { prefs[SettingsRepository.KEY_WEEK_SCHEDULE] = it }
        }
    }

    private fun verifyScheduled(schedule: List<DaySchedule>) =
        verify(exactly = 1) { WorkScheduleManager.scheduleNextWorkStartReminder(context, schedule) }

    private fun verifyNothingScheduled() =
        verify(exactly = 0) { WorkScheduleManager.scheduleNextWorkStartReminder(any(), any()) }

    @Test
    fun `schedules nothing when the work schedule was never set`() = runTest {
        WorkScheduleManager.rescheduleFromSettings(context, dataStore)

        verifyNothingScheduled()
    }

    @Test
    fun `schedules nothing when the work schedule is disabled`() = runTest {
        store(enabled = false, scheduleJson = AppJson.encodeToString(DEFAULT_WEEK_SCHEDULE))

        WorkScheduleManager.rescheduleFromSettings(context, dataStore)

        verifyNothingScheduled()
    }

    @Test
    fun `uses the stored schedule`() = runTest {
        val schedule = DEFAULT_WEEK_SCHEDULE.map { it.copy(workStartHour = 6, workStartMinute = 30) }
        store(enabled = true, scheduleJson = AppJson.encodeToString(schedule))

        WorkScheduleManager.rescheduleFromSettings(context, dataStore)

        verifyScheduled(schedule)
    }

    @Test
    fun `uses the default schedule when none is stored`() = runTest {
        store(enabled = true, scheduleJson = null)

        WorkScheduleManager.rescheduleFromSettings(context, dataStore)

        verifyScheduled(DEFAULT_WEEK_SCHEDULE)
    }

    @Test
    fun `uses the default schedule when the stored one is corrupt`() = runTest {
        store(enabled = true, scheduleJson = "{not a schedule")

        WorkScheduleManager.rescheduleFromSettings(context, dataStore)

        verifyScheduled(DEFAULT_WEEK_SCHEDULE)
    }
}
