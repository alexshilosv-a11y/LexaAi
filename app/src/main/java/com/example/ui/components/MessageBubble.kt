package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ChatMessage
import com.example.ui.theme.CodeFontFamily
import com.example.ui.theme.LexaThemeAccess
import com.example.ui.util.MarkdownBlock
import com.example.ui.util.formatInlineMarkdown
import com.example.ui.util.parseMarkdownBlocks
import kotlinx.coroutines.delay

@Composable
fun MessageBubble(
    message: ChatMessage,
    isSpeakingThis: Boolean,
    onCopyMessage: (String) -> Unit,
    onCopyCode: (String) -> Unit,
    onToggleSpeak: (ChatMessage) -> Unit,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    if (message.isFromUser) {
        UserMessageBubble(message = message, modifier = modifier)
    } else if (message.isError) {
        ErrorMessageBubble(
            message = message,
            onRetry = onRetry,
            modifier = modifier
        )
    } else {
        AssistantMessageBubble(
            message = message,
            isSpeakingThis = isSpeakingThis,
            onCopyMessage = onCopyMessage,
            onCopyCode = onCopyCode,
            onToggleSpeak = onToggleSpeak,
            modifier = modifier
        )
    }
}

@Composable
private fun UserMessageBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    val lexaColors = LexaThemeAccess.colors
    val bubbleBrush = remember(lexaColors.userBubbleStart, lexaColors.userBubbleEnd) {
        Brush.linearGradient(listOf(lexaColors.userBubbleStart, lexaColors.userBubbleEnd))
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 22.dp,
                        topEnd = 22.dp,
                        bottomStart = 22.dp,
                        bottomEnd = 6.dp
                    )
                )
                .background(bubbleBrush)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("user_message_bubble")
        ) {
            SelectionContainer {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = lexaColors.onUserBubble
                )
            }
        }
    }
}

@Composable
private fun ErrorMessageBubble(
    message: ChatMessage,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        LexaAvatar(size = 32.dp, isAnimated = false, ringWidth = 1.5.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Surface(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = 340.dp)
                .testTag("error_message_card"),
            shape = RoundedCornerShape(18.dp),
            color = colorScheme.errorContainer.copy(alpha = 0.9f),
            border = BorderStroke(1.dp, colorScheme.error.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onErrorContainer
                    )
                }
                if (onRetry != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = onRetry,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = colorScheme.error
                        ),
                        modifier = Modifier.testTag("retry_message_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.cd_retry),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.retry_label),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistantMessageBubble(
    message: ChatMessage,
    isSpeakingThis: Boolean,
    onCopyMessage: (String) -> Unit,
    onCopyCode: (String) -> Unit,
    onToggleSpeak: (ChatMessage) -> Unit,
    modifier: Modifier = Modifier
) {
    val lexaColors = LexaThemeAccess.colors
    val colorScheme = MaterialTheme.colorScheme
    val blocks = remember(message.text) { parseMarkdownBlocks(message.text) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        LexaAvatar(
            size = 32.dp,
            isAnimated = message.isStreaming || isSpeakingThis,
            ringWidth = 1.5.dp
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("assistant_message_bubble"),
                shape = RoundedCornerShape(
                    topStart = 6.dp,
                    topEnd = 22.dp,
                    bottomStart = 22.dp,
                    bottomEnd = 22.dp
                ),
                color = lexaColors.assistantBubble,
                border = BorderStroke(1.dp, lexaColors.assistantBubbleBorder)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 13.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (blocks.isEmpty() && message.isStreaming) {
                        ThinkingDots()
                    } else {
                        SelectionContainer {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                blocks.forEach { block ->
                                    when (block) {
                                        is MarkdownBlock.Heading -> {
                                            val style = when (block.level) {
                                                1 -> MaterialTheme.typography.titleLarge
                                                2 -> MaterialTheme.typography.titleMedium
                                                else -> MaterialTheme.typography.titleSmall
                                            }
                                            Text(
                                                text = formatInlineMarkdown(
                                                    text = block.text,
                                                    inlineCodeBg = lexaColors.inlineCodeBg,
                                                    inlineCodeText = lexaColors.inlineCodeText,
                                                    codeFontFamily = CodeFontFamily
                                                ),
                                                style = style,
                                                color = colorScheme.onSurface
                                            )
                                        }

                                        is MarkdownBlock.TextBlock -> {
                                            Text(
                                                text = formatInlineMarkdown(
                                                    text = block.text,
                                                    inlineCodeBg = lexaColors.inlineCodeBg,
                                                    inlineCodeText = lexaColors.inlineCodeText,
                                                    codeFontFamily = CodeFontFamily
                                                ),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = colorScheme.onSurface
                                            )
                                        }

                                        is MarkdownBlock.BulletItem -> {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Text(
                                                    text = block.bullet,
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = colorScheme.primary,
                                                    modifier = Modifier.padding(end = 8.dp)
                                                )
                                                Text(
                                                    text = formatInlineMarkdown(
                                                        text = block.text,
                                                        inlineCodeBg = lexaColors.inlineCodeBg,
                                                        inlineCodeText = lexaColors.inlineCodeText,
                                                        codeFontFamily = CodeFontFamily
                                                    ),
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }

                                        is MarkdownBlock.CodeBlock -> {
                                            CodeBlockCard(
                                                language = block.language,
                                                code = block.code,
                                                onCopyCode = onCopyCode
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (message.isStreaming) {
                            StreamingCursor()
                        }
                    }
                }
            }

            if (!message.isStreaming && message.text.isNotBlank()) {
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onToggleSpeak(message) },
                        modifier = Modifier.testTag("speak_message_button")
                    ) {
                        Icon(
                            imageVector = if (isSpeakingThis) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                            contentDescription = if (isSpeakingThis) {
                                stringResource(R.string.cd_stop_speaking)
                            } else {
                                stringResource(R.string.cd_speak_message)
                            },
                            tint = if (isSpeakingThis) colorScheme.primary else colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { onCopyMessage(message.text) },
                        modifier = Modifier.testTag("copy_message_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_message),
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (isSpeakingThis) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeBlockCard(
    language: String,
    code: String,
    onCopyCode: (String) -> Unit
) {
    val lexaColors = LexaThemeAccess.colors
    var justCopied by remember { mutableStateOf(false) }

    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1800)
            justCopied = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(lexaColors.codeBackground)
            .border(1.dp, lexaColors.codeBorder, RoundedCornerShape(14.dp))
            .testTag("code_block_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(lexaColors.codeHeaderBackground)
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = null,
                    tint = Color(0xFF7DD3FC),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = language.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCBD5E1)
                )
            }
            TextButton(
                onClick = {
                    justCopied = true
                    onCopyCode(code)
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (justCopied) Color(0xFF4ADE80) else Color(0xFFE2E8F0)
                ),
                modifier = Modifier.testTag("copy_code_button")
            ) {
                Icon(
                    imageVector = if (justCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                    contentDescription = stringResource(R.string.cd_copy_code),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (justCopied) {
                        stringResource(R.string.copied_label)
                    } else {
                        stringResource(R.string.copy_label)
                    },
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = code,
                fontFamily = CodeFontFamily,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = lexaColors.codeText
            )
        }
    }
}

@Composable
private fun ThinkingDots() {
    val colorScheme = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "thinking_dots")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Restart
        ),
        label = "dot_phase"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        for (i in 0..2) {
            val active = phase >= i && phase < i + 1f
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .alpha(if (active) 1f else 0.3f)
                    .clip(CircleShape)
                    .background(colorScheme.primary)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = stringResource(R.string.thinking_status),
            style = MaterialTheme.typography.bodySmall,
            color = colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StreamingCursor() {
    val transition = rememberInfiniteTransition(label = "cursor_blink")
    val alpha by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_alpha"
    )
    Box(
        modifier = Modifier
            .size(width = 8.dp, height = 14.dp)
            .alpha(alpha)
            .clip(RoundedCornerShape(2.dp))
            .background(MaterialTheme.colorScheme.primary)
    )
}
