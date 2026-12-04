package de.mysportsmate.officebreak.alert

import android.media.AudioAttributes

/**
 * Single source for how alert audio is played. Notification usage (not alarm or media)
 * makes beep, custom sound and TTS follow the notification volume and lets Do Not Disturb
 * silence them (#52).
 */
object AlertAudio {

    const val USAGE = AudioAttributes.USAGE_NOTIFICATION_EVENT

    fun sonification(): AudioAttributes = build(AudioAttributes.CONTENT_TYPE_SONIFICATION)

    fun speech(): AudioAttributes = build(AudioAttributes.CONTENT_TYPE_SPEECH)

    /** Maps the in-app volume (0..100) to a player volume (0..1); null means stay silent. */
    fun playerVolume(volumePercent: Int): Float? =
        if (volumePercent <= 0) null else (volumePercent / 100f).coerceAtMost(1f)

    private fun build(contentType: Int): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(USAGE)
            .setContentType(contentType)
            .build()
}
