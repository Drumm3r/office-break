package de.mysportsmate.officebreak.alert

import android.app.NotificationManager
import de.mysportsmate.officebreak.OfficeBreakApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertChannelsTest {

    @Test
    fun `timer expired channel uses a new ID instead of the old sounding alert channel`() {
        // Android keeps a channel's sound once created; reusing the old ID would keep ringing.
        assertNotEquals(AlertChannels.WORK_START_ID, AlertChannels.timerExpired.id)
        assertEquals("timer_expired_channel", AlertChannels.timerExpired.id)
    }

    @Test
    fun `timer expired channel is silent`() {
        assertTrue(AlertChannels.timerExpired.silent)
    }

    @Test
    fun `timer expired channel keeps high importance for heads-up and full-screen alert`() {
        assertEquals(NotificationManager.IMPORTANCE_HIGH, AlertChannels.timerExpired.importance)
    }

    @Test
    fun `existing channel IDs are unchanged so users keep their channel settings`() {
        assertEquals("timer_channel", AlertChannels.timer.id)
        assertEquals("timer_alert_channel", AlertChannels.workStart.id)
    }

    @Test
    fun `work start reminder channel keeps its system sound`() {
        assertFalse(AlertChannels.workStart.silent)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, AlertChannels.workStart.importance)
    }

    @Test
    fun `all channels are created with unique IDs`() {
        val ids = AlertChannels.all.map { it.id }
        assertEquals(3, ids.size)
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.containsAll(listOf(AlertChannels.TIMER_ID, AlertChannels.WORK_START_ID, AlertChannels.TIMER_EXPIRED_ID)))
    }

    @Test
    fun `app channel constants point to the channel specs`() {
        assertEquals(AlertChannels.TIMER_ID, OfficeBreakApp.CHANNEL_ID)
        assertEquals(AlertChannels.WORK_START_ID, OfficeBreakApp.ALERT_CHANNEL_ID)
        assertEquals(AlertChannels.TIMER_EXPIRED_ID, OfficeBreakApp.TIMER_EXPIRED_CHANNEL_ID)
    }
}
