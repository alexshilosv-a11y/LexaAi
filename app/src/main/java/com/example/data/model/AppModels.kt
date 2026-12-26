package com.example.data.model

import androidx.annotation.StringRes
import com.example.R

enum class LexaTheme(
    val key: String,
    @StringRes val labelRes: Int
) {
    RED("red", R.string.theme_red),
    PURPLE("purple", R.string.theme_purple),
    ORANGE("orange", R.string.theme_orange),
    YELLOW("yellow", R.string.theme_yellow),
    GREEN("green", R.string.theme_green),
    CYAN("cyan", R.string.theme_cyan),
    BLUE("blue", R.string.theme_blue),
    BLACK("black", R.string.theme_black),
    MULTICOLOR("multicolor", R.string.theme_multicolor);

    companion object {
        fun fromKey(key: String?): LexaTheme =
            entries.firstOrNull { it.key == key } ?: MULTICOLOR
    }
}

enum class LexaPersona(
    val key: String,
    @StringRes val labelRes: Int,
    @StringRes val descRes: Int
) {
    FRIENDLY("friendly", R.string.persona_friendly, R.string.persona_friendly_desc),
    PROFESSIONAL("professional", R.string.persona_professional, R.string.persona_professional_desc);

    companion object {
        fun fromKey(key: String?): LexaPersona =
            entries.firstOrNull { it.key == key } ?: FRIENDLY
    }
}

data class AppSettings(
    val theme: LexaTheme = LexaTheme.MULTICOLOR,
    val isDarkMode: Boolean = true,
    val persona: LexaPersona = LexaPersona.FRIENDLY,
    val autoSpeak: Boolean = false,
    val speechSpeed: Float = 1.0f
)

data class ChatThread(
    val id: Long,
    val title: String,
    val persona: LexaPersona,
    val updatedAt: Long
)

data class ChatMessage(
    val id: Long,
    val threadId: Long,
    val isFromUser: Boolean,
    val text: String,
    val timestamp: Long,
    val persona: LexaPersona,
    val isError: Boolean = false,
    val isStreaming: Boolean = false
)
