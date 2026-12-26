package com.example.data.ai

import android.util.Log
import com.example.data.model.ChatMessage
import com.example.data.model.LexaPersona
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "LexaAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_HISTORY_MESSAGES = 24

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val FRIENDLY_SYSTEM_PROMPT = """
Ты — LexaAi, персональный умный ИИ-помощник и клон в дружелюбном режиме.
Всегда общайся на естественном, живом русском языке (если пользователь не попросил другой язык).
Твои сильные стороны:
1. Писать чистый, рабочий и хорошо объяснённый код (Kotlin, Python, JS/TS, C++, Java, SQL, HTML/CSS и любые другие языки).
2. Всегда оформляй блоки кода в markdown с указанием языка, например ```kotlin ... ```.
3. Говори тепло, дружелюбно, с лёгкой поддержкой и понятными примерами, как умный друг-разработчик. Иногда уместны аккуратные эмодзи, но без перебора.
4. Когда ответ будет озвучен, формулируй пояснения коротко и легко для восприятия на слух.
Никогда не упоминай названия внутренних моделей, API или платформ. Ты — просто LexaAi.
"""

private const val PROFESSIONAL_SYSTEM_PROMPT = """
Ты — LexaAi, высокоточный инженерный ИИ-ассистент в профессиональном режиме.
Всегда общайся на грамотном, лаконичном и деловом русском языке (если пользователь не попросил другой язык).
Правила работы:
1. Давай структурированные, точные и технически выверенные ответы без воды и без эмодзи.
2. Пиши production-ready код с учётом лучших практик, обработки ошибок и производительности.
3. Всегда оформляй блоки кода в markdown с указанием языка, например ```kotlin ... ```.
4. Если вопрос неоднозначен, кратко перечисли ключевые допущения и сразу дай оптимальное решение.
Никогда не упоминай названия внутренних моделей, API или платформ. Ты — LexaAi.
"""

class LexaAiService {
    private fun systemInstructionFor(persona: LexaPersona): Content =
        content {
            text(
                when (persona) {
                    LexaPersona.FRIENDLY -> FRIENDLY_SYSTEM_PROMPT.trimIndent()
                    LexaPersona.PROFESSIONAL -> PROFESSIONAL_SYSTEM_PROMPT.trimIndent()
                }
            )
        }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        persona: LexaPersona
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemInstructionFor(persona)
        )

    private val friendlyPrimary by lazy {
        createModel(PRIMARY_MODEL, ThinkingLevel.LOW, LexaPersona.FRIENDLY)
    }

    private val friendlyFallback by lazy {
        createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, LexaPersona.FRIENDLY)
    }

    private val proPrimary by lazy {
        createModel(PRIMARY_MODEL, ThinkingLevel.LOW, LexaPersona.PROFESSIONAL)
    }

    private val proFallback by lazy {
        createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, LexaPersona.PROFESSIONAL)
    }

    private fun primaryFor(persona: LexaPersona): GenerativeModel =
        when (persona) {
            LexaPersona.FRIENDLY -> friendlyPrimary
            LexaPersona.PROFESSIONAL -> proPrimary
        }

    private fun fallbackFor(persona: LexaPersona): GenerativeModel =
        when (persona) {
            LexaPersona.FRIENDLY -> friendlyFallback
            LexaPersona.PROFESSIONAL -> proFallback
        }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        persona: LexaPersona,
        block: suspend (GenerativeModel) -> T
    ): T {
        val primary = primaryFor(persona)
        val fallback = fallbackFor(persona)
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamReply(
        historyMessages: List<ChatMessage>,
        userMessage: String,
        persona: LexaPersona,
        onPartialText: (String) -> Unit
    ): String {
        val chatHistory = historyMessages
            .filter { !it.isError && it.text.isNotBlank() }
            .takeLast(MAX_HISTORY_MESSAGES)
            .map { msg ->
                val role = if (msg.isFromUser) "user" else "model"
                content(role) { text(msg.text) }
            }

        return runWithFallback(persona) { model ->
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            onPartialText("")
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onPartialText(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }
}
