package de.mysportsmate.officebreak.tts

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import de.mysportsmate.officebreak.alert.AlertAudio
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
        tts.setAudioAttributes(AlertAudio.speech())
    }

    /** [volumePercent] is the in-app volume (0..100); 0 skips the announcement. */
    fun speak(text: String, locale: Locale, volumePercent: Int) {
        if (!isReady) return
        val volume = AlertAudio.playerVolume(volumePercent) ?: return

        val result = tts.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.w(TAG, "TTS language not supported: $locale")
        }
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume)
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
