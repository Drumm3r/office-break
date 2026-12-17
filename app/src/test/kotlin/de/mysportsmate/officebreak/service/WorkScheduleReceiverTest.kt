package de.mysportsmate.officebreak.service

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.spyk
import io.mockk.unmockkObject
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Test

class WorkScheduleReceiverTest {

    private val context = mockk<Context>(relaxed = true)
    private val pendingResult = mockk<BroadcastReceiver.PendingResult>(relaxed = true)
    private val receiver = spyk(WorkScheduleReceiver())

    @Before
    fun setUp() {
        mockkObject(WorkScheduleManager)
        every { receiver.goAsync() } returns pendingResult
    }

    @After
    fun tearDown() {
        unmockkObject(WorkScheduleManager)
    }

    private fun receivePermissionChange() {
        val intent = mockk<Intent> {
            every { action } returns AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        }
        receiver.onReceive(context, intent)
    }

    @Test
    fun `exact alarm access change reschedules the reminder without showing it`() {
        coEvery { WorkScheduleManager.rescheduleFromSettings(any(), any()) } returns Unit

        receivePermissionChange()

        verify(timeout = TIMEOUT_MILLIS, exactly = 1) { pendingResult.finish() }
        coVerify(exactly = 1) { WorkScheduleManager.rescheduleFromSettings(context, any()) }
        verify(exactly = 0) { context.getSystemService(Context.NOTIFICATION_SERVICE) }
    }

    @Test
    fun `broadcast is finished when rescheduling fails`() {
        coEvery { WorkScheduleManager.rescheduleFromSettings(any(), any()) } throws IllegalStateException("broken")

        receivePermissionChange()

        verify(timeout = TIMEOUT_MILLIS, exactly = 1) { pendingResult.finish() }
    }

    private companion object {
        const val TIMEOUT_MILLIS = 5_000L
    }
}
