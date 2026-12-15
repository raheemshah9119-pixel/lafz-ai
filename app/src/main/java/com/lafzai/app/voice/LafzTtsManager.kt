package com.lafzai.app.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class LafzTtsManager(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isReady = false

    private val _speechRate = MutableStateFlow(0.95f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _urduVoiceAvailable = MutableStateFlow(false)
    val urduVoiceAvailable: StateFlow<Boolean> = _urduVoiceAvailable.asStateFlow()

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            val urduResult = tts?.isLanguageAvailable(Locale("ur", "PK"))
            _urduVoiceAvailable.value =
                urduResult == TextToSpeech.LANG_AVAILABLE ||
                urduResult == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                urduResult == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
        }
    }

    fun setSpeechRate(rate: Float) {
        _speechRate.value = rate.coerceIn(0.6f, 1.4f)
        tts?.setSpeechRate(_speechRate.value)
    }

    fun speakEnglish(text: String) {
        if (!isReady || text.isBlank()) return
        tts?.language = Locale.US
        tts?.setSpeechRate(_speechRate.value)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "lafz_en")
    }

    fun speakUrdu(text: String) {
        if (!isReady || text.isBlank()) return
        tts?.language = Locale("ur", "PK")
        tts?.setSpeechRate(_speechRate.value)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "lafz_ur")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.shutdown()
        tts = null
    }
}
