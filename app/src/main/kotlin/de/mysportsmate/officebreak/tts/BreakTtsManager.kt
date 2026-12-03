package de.mysportsmate.officebreak.tts

import android.content.Context
import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class BreakTtsManager(context: Context) {

    @Volatile
    private var isReady = false

    private val tts = TextToSpeech(context.applicationContext) { status ->
        isReady = status == TextToSpeech.SUCCESS
        if (!isReady) {
            Log.w(TAG, "TTS initialization failed with status: $status")
        }
    }

    init {
        // Notification usage (not the default media stream) so Do Not Disturb and the
        // notification volume silence the announcement, like the expiry beep.
        tts.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
    }

    /** [volume] is the in-app volume (0f..1f); 0 skips the announcement. */
    fun speak(text: String, locale: Locale, volume: Float) {
        if (!isReady || volume <= 0f) return

        val result = tts.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.w(TAG, "TTS language not supported: $locale")
        }
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0f, 1f))
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, UTTERANCE_ID)
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
        isReady = false
    }

    companion object {
        private const val TAG = "BreakTtsManager"
        private const val UTTERANCE_ID = "break_announcement"
    }
}
