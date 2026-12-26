package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

private const val TAG = "VoiceAssistant"

data class VoiceState(
    val isTtsReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val speakingMessageId: Long? = null,
    val isListening: Boolean = false,
    val partialTranscript: String = "",
    val rmsLevel: Float = 0f
)

class VoiceAssistant(private val context: Context) {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(VoiceState())
    val state: StateFlow<VoiceState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var speechSpeed: Float = 1.0f

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val ruLocale = Locale.forLanguageTag("ru-RU")
                    val result = tts?.setLanguage(ruLocale)
                    if (result == TextToSpeech.LANG_MISSING_DATA ||
                        result == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        Log.w(TAG, "Russian TTS voice unavailable, using device default locale")
                        tts?.setLanguage(Locale.getDefault())
                    }
                    tts?.setSpeechRate(speechSpeed)
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _state.value = _state.value.copy(isSpeaking = true)
                        }

                        override fun onDone(utteranceId: String?) {
                            _state.value = _state.value.copy(
                                isSpeaking = false,
                                speakingMessageId = null
                            )
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _state.value = _state.value.copy(
                                isSpeaking = false,
                                speakingMessageId = null
                            )
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            Log.e(TAG, "TTS error code: $errorCode")
                            _state.value = _state.value.copy(
                                isSpeaking = false,
                                speakingMessageId = null
                            )
                        }
                    })
                    _state.value = _state.value.copy(isTtsReady = true)
                } else {
                    Log.e(TAG, "TTS initialization failed with status $status")
                    _state.value = _state.value.copy(isTtsReady = false)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to construct TextToSpeech", e)
        }
    }

    fun setSpeechSpeed(speed: Float) {
        speechSpeed = speed.coerceIn(0.75f, 1.5f)
        tts?.setSpeechRate(speechSpeed)
    }

    fun speak(rawText: String, messageId: Long? = null): Boolean {
        val engine = tts
        if (engine == null || !_state.value.isTtsReady) {
            return false
        }
        val cleanText = formatForSpeech(rawText)
        if (cleanText.isBlank()) return false

        engine.setSpeechRate(speechSpeed)
        _state.value = _state.value.copy(
            isSpeaking = true,
            speakingMessageId = messageId
        )
        val utteranceId = UUID.randomUUID().toString()
        val result = engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result == TextToSpeech.ERROR) {
            _state.value = _state.value.copy(isSpeaking = false, speakingMessageId = null)
            return false
        }
        return true
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping TTS", e)
        }
        _state.value = _state.value.copy(isSpeaking = false, speakingMessageId = null)
    }

    fun isSpeechRecognitionAvailable(): Boolean =
        SpeechRecognizer.isRecognitionAvailable(appContext)

    fun startListening(
        onFinalResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isSpeechRecognitionAvailable()) {
            onError(appContext.getString(R.string.speech_unavailable))
            return
        }

        stopSpeaking()
        stopListening()

        try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            speechRecognizer = recognizer

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.value = _state.value.copy(
                        isListening = true,
                        partialTranscript = "",
                        rmsLevel = 0f
                    )
                }

                override fun onBeginningOfSpeech() = Unit

                override fun onRmsChanged(rmsdB: Float) {
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    _state.value = _state.value.copy(rmsLevel = normalized)
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    _state.value = _state.value.copy(isListening = false, rmsLevel = 0f)
                }

                override fun onError(error: Int) {
                    _state.value = _state.value.copy(
                        isListening = false,
                        partialTranscript = "",
                        rmsLevel = 0f
                    )
                    if (error == SpeechRecognizer.ERROR_CLIENT) return
                    val message = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH,
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                            appContext.getString(R.string.error_speech_no_match)
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            appContext.getString(R.string.error_speech_network)
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                            appContext.getString(R.string.mic_permission_denied)
                        else -> appContext.getString(R.string.error_speech_generic)
                    }
                    onError(message)
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull().orEmpty().trim()
                    _state.value = _state.value.copy(
                        isListening = false,
                        partialTranscript = "",
                        rmsLevel = 0f
                    )
                    if (text.isNotEmpty()) {
                        onFinalResult(text)
                    } else {
                        onError(appContext.getString(R.string.error_speech_no_match))
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (partial.isNotBlank()) {
                        _state.value = _state.value.copy(partialTranscript = partial)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ru-RU")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }

            _state.value = _state.value.copy(isListening = true, partialTranscript = "")
            recognizer.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start SpeechRecognizer", e)
            _state.value = _state.value.copy(isListening = false, partialTranscript = "", rmsLevel = 0f)
            onError(appContext.getString(R.string.speech_unavailable))
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping SpeechRecognizer", e)
        } finally {
            speechRecognizer = null
            _state.value = _state.value.copy(isListening = false, rmsLevel = 0f)
        }
    }

    fun release() {
        stopListening()
        stopSpeaking()
        try {
            tts?.shutdown()
        } catch (e: Exception) {
            Log.w(TAG, "Error shutting down TTS", e)
        }
        tts = null
    }

    private fun formatForSpeech(markdown: String): String {
        val codeReplacement = appContext.getString(R.string.code_spoken_placeholder)
        val withoutFences = FENCED_CODE_REGEX.replace(markdown, " $codeReplacement ")
        val withoutInlineCode = INLINE_CODE_REGEX.replace(withoutFences, "$1")
        val withoutFormatting = MARKDOWN_DECORATION_REGEX.replace(withoutInlineCode, "")
        return WHITESPACE_REGEX.replace(withoutFormatting, " ").trim().take(3800)
    }

    companion object {
        private val FENCED_CODE_REGEX = Regex("```[\\s\\S]*?```")
        private val INLINE_CODE_REGEX = Regex("`([^`]+)`")
        private val MARKDOWN_DECORATION_REGEX = Regex("[*_#>`~]|\\[([^\\]]+)]\\([^)]+\\)")
        private val WHITESPACE_REGEX = Regex("\\s+")
    }
}
