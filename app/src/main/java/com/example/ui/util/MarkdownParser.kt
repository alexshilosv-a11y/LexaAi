package com.example.ui.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

sealed interface MarkdownBlock {
    data class TextBlock(val text: String) : MarkdownBlock
    data class Heading(val text: String, val level: Int) : MarkdownBlock
    data class CodeBlock(val language: String, val code: String) : MarkdownBlock
    data class BulletItem(val bullet: String, val text: String) : MarkdownBlock
}

fun parseMarkdownBlocks(raw: String): List<MarkdownBlock> {
    if (raw.isEmpty()) return emptyList()

    val blocks = mutableListOf<MarkdownBlock>()
    val lines = raw.split('\n')
    val paragraphBuffer = mutableListOf<String>()
    val codeBuffer = mutableListOf<String>()
    var inCodeBlock = false
    var currentLanguage = ""

    fun flushParagraph() {
        if (paragraphBuffer.isNotEmpty()) {
            val content = paragraphBuffer.joinToString("\n").trimEnd()
            if (content.isNotBlank()) {
                blocks.add(MarkdownBlock.TextBlock(content))
            }
            paragraphBuffer.clear()
        }
    }

    for (line in lines) {
        val trimmed = line.trimStart()
        if (trimmed.startsWith("```")) {
            if (!inCodeBlock) {
                flushParagraph()
                inCodeBlock = true
                currentLanguage = trimmed.removePrefix("```").trim()
                codeBuffer.clear()
            } else {
                blocks.add(
                    MarkdownBlock.CodeBlock(
                        language = currentLanguage.ifBlank { "code" },
                        code = codeBuffer.joinToString("\n")
                    )
                )
                inCodeBlock = false
                currentLanguage = ""
                codeBuffer.clear()
            }
            continue
        }

        if (inCodeBlock) {
            codeBuffer.add(line)
            continue
        }

        when {
            trimmed.startsWith("### ") -> {
                flushParagraph()
                blocks.add(MarkdownBlock.Heading(trimmed.removePrefix("### ").trim(), 3))
            }
            trimmed.startsWith("## ") -> {
                flushParagraph()
                blocks.add(MarkdownBlock.Heading(trimmed.removePrefix("## ").trim(), 2))
            }
            trimmed.startsWith("# ") -> {
                flushParagraph()
                blocks.add(MarkdownBlock.Heading(trimmed.removePrefix("# ").trim(), 1))
            }
            trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                flushParagraph()
                blocks.add(MarkdownBlock.BulletItem("•", trimmed.substring(2).trim()))
            }
            NUMBERED_LIST_REGEX.matches(trimmed) -> {
                flushParagraph()
                val match = NUMBERED_LIST_REGEX.find(trimmed)
                val num = match?.groupValues?.getOrNull(1) ?: "1."
                val body = match?.groupValues?.getOrNull(2) ?: trimmed
                blocks.add(MarkdownBlock.BulletItem(num, body.trim()))
            }
            trimmed.isBlank() -> {
                flushParagraph()
            }
            else -> {
                paragraphBuffer.add(line)
            }
        }
    }

    if (inCodeBlock) {
        blocks.add(
            MarkdownBlock.CodeBlock(
                language = currentLanguage.ifBlank { "code" },
                code = codeBuffer.joinToString("\n")
            )
        )
    } else {
        flushParagraph()
    }

    return blocks
}

private val NUMBERED_LIST_REGEX = Regex("^(\\d+\\.)\\s+(.*)$")
private val INLINE_TOKEN_REGEX = Regex("(`[^`]+`|\\*\\*[^*]+\\*\\*|\\*[^*]+\\*)")

fun formatInlineMarkdown(
    text: String,
    inlineCodeBg: Color,
    inlineCodeText: Color,
    codeFontFamily: FontFamily
): AnnotatedString = buildAnnotatedString {
    var cursor = 0
    for (match in INLINE_TOKEN_REGEX.findAll(text)) {
        if (match.range.first > cursor) {
            append(text.substring(cursor, match.range.first))
        }
        val token = match.value
        when {
            token.startsWith("`") && token.endsWith("`") && token.length >= 2 -> {
                withStyle(
                    SpanStyle(
                        fontFamily = codeFontFamily,
                        background = inlineCodeBg,
                        color = inlineCodeText,
                        fontWeight = FontWeight.Medium
                    )
                ) {
                    append(" ${token.substring(1, token.length - 1)} ")
                }
            }
            token.startsWith("**") && token.endsWith("**") && token.length >= 4 -> {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(token.substring(2, token.length - 2))
                }
            }
            token.startsWith("*") && token.endsWith("*") && token.length >= 2 -> {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    append(token.substring(1, token.length - 1))
                }
            }
            else -> append(token)
        }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) {
        append(text.substring(cursor))
    }
}
