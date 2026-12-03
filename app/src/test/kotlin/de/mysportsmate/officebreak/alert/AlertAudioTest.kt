package de.mysportsmate.officebreak.alert

import android.media.AudioAttributes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlertAudioTest {

    @Test
    fun `volume 0 is silent`() {
        assertNull(AlertAudio.playerVolume(0))
    }

    @Test
    fun `negative volume is silent`() {
        assertNull(AlertAudio.playerVolume(-5))
    }

    @Test
    fun `volume percent maps to player volume`() {
        assertEquals(0.01f, AlertAudio.playerVolume(1)!!, 0.0001f)
        assertEquals(0.5f, AlertAudio.playerVolume(50)!!, 0.0001f)
        assertEquals(1f, AlertAudio.playerVolume(100)!!, 0.0001f)
    }

    @Test
    fun `volume above 100 is clamped to 1`() {
        assertEquals(1f, AlertAudio.playerVolume(150)!!, 0.0001f)
    }

    @Test
    fun `alert audio uses notification usage so Do Not Disturb applies`() {
        assertEquals(AudioAttributes.USAGE_NOTIFICATION_EVENT, AlertAudio.USAGE)
    }

    @Test
    fun `alert audio does not use alarm or media usage which bypass Do Not Disturb`() {
        assertNotEquals(AudioAttributes.USAGE_ALARM, AlertAudio.USAGE)
        assertNotEquals(AudioAttributes.USAGE_MEDIA, AlertAudio.USAGE)
    }
}
