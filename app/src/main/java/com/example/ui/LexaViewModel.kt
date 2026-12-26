package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ai.LexaAiService
import com.example.data.local.ChatRepository
import com.example.data.local.LexaDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.model.AppSettings
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.LexaPersona
import com.example.data.model.LexaTheme
import com.example.voice.VoiceAssistant
import com.example.voice.VoiceState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "LexaViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class LexaViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val settingsDataStore = SettingsDataStore(appContext)
    private val chatRepository = ChatRepository(LexaDatabase.getInstance(appContext).chatDao())
    private val aiService = LexaAiService()
    private val voiceAssistant = VoiceAssistant(appContext)

    val settings: StateFlow<AppSettings> = settingsDataStore.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = AppSettings()
        )

    val voiceState: StateFlow<VoiceState> = voiceAssistant.state

    val threads: StateFlow<List<ChatThread>> = chatRepository.observeThreads()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _activeThreadId = MutableStateFlow<Long?>(null)
    val activeThreadId: StateFlow<Long?> = _activeThreadId.asStateFlow()

    val persistedMessages: StateFlow<List<ChatMessage>> = _activeThreadId
        .flatMapLatest { threadId ->
            if (threadId == null) flowOf(emptyList()) else chatRepository.observeMessages(threadId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _streamingText = MutableStateFlow<String?>(null)
    val streamingText: StateFlow<String?> = _streamingText.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private var generationJob: Job? = null
    private var lastFailedPrompt: String? = null
    private var lastErrorMessageId: Long? = null

    init {
        viewModelScope.launch {
            settings.collect { current ->
                voiceAssistant.setSpeechSpeed(current.speechSpeed)
            }
        }
    }

    fun updateInputText(text: String) {
        _inputText.value = text
    }

    fun startNewChat() {
        stopGeneration()
        voiceAssistant.stopSpeaking()
        _activeThreadId.value = null
        _inputText.value = ""
        lastFailedPrompt = null
        lastErrorMessageId = null
    }

    fun selectThread(threadId: Long) {
        stopGeneration()
        voiceAssistant.stopSpeaking()
        _activeThreadId.value = threadId
        lastFailedPrompt = null
        lastErrorMessageId = null
    }

    fun deleteThread(threadId: Long) {
        viewModelScope.launch {
            if (_activeThreadId.value == threadId) {
                stopGeneration()
                voiceAssistant.stopSpeaking()
                _activeThreadId.value = null
            }
            chatRepository.deleteThread(threadId)
        }
    }

    fun setTheme(theme: LexaTheme) {
        viewModelScope.launch {
            settingsDataStore.setTheme(theme)
        }
    }

    fun setDarkMode(isDark: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setDarkMode(isDark)
        }
    }

    fun setPersona(persona: LexaPersona) {
        viewModelScope.launch {
            settingsDataStore.setPersona(persona)
            val threadId = _activeThreadId.value
            if (threadId != null) {
                chatRepository.updateThreadPersona(threadId, persona)
            }
        }
    }

    fun setAutoSpeak(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setAutoSpeak(enabled)
            if (!enabled) {
                voiceAssistant.stopSpeaking()
            }
        }
    }

    fun setSpeechSpeed(speed: Float) {
        viewModelScope.launch {
            voiceAssistant.setSpeechSpeed(speed)
            settingsDataStore.setSpeechSpeed(speed)
        }
    }

    fun testVoice() {
        val sample = appContext.getString(R.string.test_voice_sample)
        val ok = voiceAssistant.speak(sample)
        if (!ok) {
            emitToast(appContext.getString(R.string.tts_unavailable))
        }
    }

    fun toggleSpeakMessage(message: ChatMessage) {
        if (voiceAssistant.state.value.isSpeaking &&
            voiceAssistant.state.value.speakingMessageId == message.id
        ) {
            voiceAssistant.stopSpeaking()
        } else {
            val ok = voiceAssistant.speak(message.text, message.id)
            if (!ok) {
                emitToast(appContext.getString(R.string.tts_unavailable))
            }
        }
    }

    fun stopSpeaking() {
        voiceAssistant.stopSpeaking()
    }

    fun startVoiceInput() {
        voiceAssistant.startListening(
            onFinalResult = { recognized ->
                val current = _inputText.value.trim()
                val combined = if (current.isEmpty()) recognized else "$current $recognized"
                _inputText.value = combined
            },
            onError = { message ->
                emitToast(message)
            }
        )
    }

    fun stopVoiceInput() {
        voiceAssistant.stopListening()
    }

    fun sendQuickPrompt(prompt: String) {
        _inputText.value = prompt
        sendCurrentMessage()
    }

    fun sendCurrentMessage() {
        val text = _inputText.value.trim()
        if (text.isEmpty() || _isGenerating.value) return
        _inputText.value = ""
        voiceAssistant.stopListening()
        sendPrompt(promptText = text, appendUserMessage = true)
    }

    fun retryLastFailedMessage() {
        val prompt = lastFailedPrompt ?: return
        if (_isGenerating.value) return
        val errorId = lastErrorMessageId
        viewModelScope.launch {
            if (errorId != null) {
                chatRepository.deleteMessage(errorId)
                lastErrorMessageId = null
            }
            sendPrompt(promptText = prompt, appendUserMessage = false)
        }
    }

    fun stopGeneration() {
        generationJob?.cancel()
        generationJob = null
        val partial = _streamingText.value
        val threadId = _activeThreadId.value
        val persona = settings.value.persona
        _streamingText.value = null
        _isGenerating.value = false
        if (!partial.isNullOrBlank() && threadId != null) {
            viewModelScope.launch {
                chatRepository.addMessage(
                    threadId = threadId,
                    isFromUser = false,
                    text = partial,
                    persona = persona
                )
            }
        }
    }

    private fun sendPrompt(promptText: String, appendUserMessage: Boolean) {
        val persona = settings.value.persona
        voiceAssistant.stopSpeaking()

        generationJob = viewModelScope.launch {
            _isGenerating.value = true
            _streamingText.value = ""
            var threadId = _activeThreadId.value

            try {
                if (threadId == null) {
                    val title = buildThreadTitle(promptText)
                    threadId = chatRepository.createThread(title, persona)
                    _activeThreadId.value = threadId
                }

                val historySnapshot = chatRepository.getMessagesSnapshot(threadId)

                if (appendUserMessage) {
                    chatRepository.addMessage(
                        threadId = threadId,
                        isFromUser = true,
                        text = promptText,
                        persona = persona
                    )
                }

                val reply = aiService.streamReply(
                    historyMessages = if (appendUserMessage) {
                        historySnapshot
                    } else {
                        historySnapshot.dropLastWhile { it.isFromUser || it.isError }
                    },
                    userMessage = promptText,
                    persona = persona,
                    onPartialText = { partial ->
                        _streamingText.value = partial
                    }
                )

                _streamingText.value = null
                _isGenerating.value = false

                if (reply.isNotBlank()) {
                    val savedId = chatRepository.addMessage(
                        threadId = threadId,
                        isFromUser = false,
                        text = reply,
                        persona = persona
                    )
                    lastFailedPrompt = null
                    lastErrorMessageId = null

                    if (settings.value.autoSpeak) {
                        voiceAssistant.speak(reply, savedId)
                    }
                } else {
                    saveError(
                        threadId = threadId,
                        persona = persona,
                        promptText = promptText,
                        errorMessage = appContext.getString(R.string.error_empty_response)
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _streamingText.value = null
                _isGenerating.value = false
                if (threadId != null) {
                    saveError(
                        threadId = threadId,
                        persona = persona,
                        promptText = promptText,
                        errorMessage = appContext.getString(R.string.error_timeout)
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                _streamingText.value = null
                _isGenerating.value = false
                if (threadId != null) {
                    val errorMsg = e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: appContext.getString(R.string.error_generic)
                    saveError(
                        threadId = threadId,
                        persona = persona,
                        promptText = promptText,
                        errorMessage = errorMsg
                    )
                }
            }
        }
    }

    private suspend fun saveError(
        threadId: Long,
        persona: LexaPersona,
        promptText: String,
        errorMessage: String
    ) {
        lastFailedPrompt = promptText
        val id = chatRepository.addMessage(
            threadId = threadId,
            isFromUser = false,
            text = errorMessage,
            persona = persona,
            isError = true
        )
        lastErrorMessageId = id
    }

    private fun buildThreadTitle(prompt: String): String {
        val clean = prompt.replace('\n', ' ').trim()
        return if (clean.length <= 36) clean else clean.take(35).trimEnd() + "…"
    }

    fun emitToast(message: String) {
        _events.tryEmit(message)
    }

    override fun onCleared() {
        super.onCleared()
        generationJob?.cancel()
        voiceAssistant.release()
    }
}
