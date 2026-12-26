package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.ChatMessage
import com.example.data.model.LexaPersona
import com.example.ui.LexaViewModel
import com.example.ui.components.ChatDrawerContent
import com.example.ui.components.ComposerBar
import com.example.ui.components.LexaAvatar
import com.example.ui.components.MessageBubble
import com.example.ui.components.ThemeAndSettingsSheet
import com.example.ui.theme.LexaThemeAccess
import kotlinx.coroutines.launch

@Composable
fun LexaChatScreen(
    viewModel: LexaViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val threads by viewModel.threads.collectAsStateWithLifecycle()
    val activeThreadId by viewModel.activeThreadId.collectAsStateWithLifecycle()
    val persistedMessages by viewModel.persistedMessages.collectAsStateWithLifecycle()
    val streamingText by viewModel.streamingText.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val inputText by viewModel.inputText.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()

    var showSettingsSheet by rememberSaveable { mutableStateOf(false) }

    val copiedCodeText = stringResource(R.string.copied_code)
    val copiedMessageText = stringResource(R.string.copied_message)
    val micPermissionDeniedText = stringResource(R.string.mic_permission_denied)

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startVoiceInput()
        } else {
            viewModel.emitToast(micPermissionDeniedText)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = drawerState.isOpen || showSettingsSheet) {
        if (showSettingsSheet) {
            showSettingsSheet = false
        } else if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        }
    }

    val displayMessages = remember(persistedMessages, streamingText, isGenerating, settings.persona, activeThreadId) {
        if (isGenerating && streamingText != null) {
            persistedMessages + ChatMessage(
                id = -1L,
                threadId = activeThreadId ?: -1L,
                isFromUser = false,
                text = streamingText.orEmpty(),
                timestamp = System.currentTimeMillis(),
                persona = settings.persona,
                isStreaming = true
            )
        } else {
            persistedMessages
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(displayMessages.size, streamingText?.length) {
        if (displayMessages.isNotEmpty()) {
            listState.animateScrollToItem(displayMessages.lastIndex)
        }
    }

    val lexaColors = LexaThemeAccess.colors
    val colorScheme = MaterialTheme.colorScheme

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ChatDrawerContent(
                settings = settings,
                threads = threads,
                activeThreadId = activeThreadId,
                onNewChat = {
                    viewModel.startNewChat()
                    scope.launch { drawerState.close() }
                },
                onSelectThread = { id ->
                    viewModel.selectThread(id)
                    scope.launch { drawerState.close() }
                },
                onDeleteThread = viewModel::deleteThread,
                onOpenSettings = {
                    scope.launch { drawerState.close() }
                    showSettingsSheet = true
                }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(colorScheme.background)
                    // Ambient atmospheric radial glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(lexaColors.glowPrimary, Color.Transparent),
                            center = Offset(size.width * 0.15f, size.height * 0.08f),
                            radius = size.maxDimension * 0.55f
                        ),
                        radius = size.maxDimension * 0.55f,
                        center = Offset(size.width * 0.15f, size.height * 0.08f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(lexaColors.glowSecondary, Color.Transparent),
                            center = Offset(size.width * 0.9f, size.height * 0.25f),
                            radius = size.maxDimension * 0.45f
                        ),
                        radius = size.maxDimension * 0.45f,
                        center = Offset(size.width * 0.9f, size.height * 0.25f)
                    )
                },
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                LexaTopBar(
                    settings = settings,
                    isSpeaking = voiceState.isSpeaking,
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onTogglePersona = {
                        val next = if (settings.persona == LexaPersona.FRIENDLY) {
                            LexaPersona.PROFESSIONAL
                        } else {
                            LexaPersona.FRIENDLY
                        }
                        viewModel.setPersona(next)
                    },
                    onOpenSettings = { showSettingsSheet = true },
                    onStopSpeaking = viewModel::stopSpeaking
                )
            },
            bottomBar = {
                ComposerBar(
                    inputText = inputText,
                    isGenerating = isGenerating,
                    isListening = voiceState.isListening,
                    partialTranscript = voiceState.partialTranscript,
                    rmsLevel = voiceState.rmsLevel,
                    onInputChange = viewModel::updateInputText,
                    onSend = viewModel::sendCurrentMessage,
                    onStopGeneration = viewModel::stopGeneration,
                    onToggleVoiceInput = {
                        if (voiceState.isListening) {
                            viewModel.stopVoiceInput()
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                viewModel.startVoiceInput()
                            } else {
                                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                if (displayMessages.isEmpty()) {
                    WelcomeState(
                        settings = settings,
                        isSpeaking = voiceState.isSpeaking,
                        onQuickPrompt = viewModel::sendQuickPrompt,
                        onOpenSettings = { showSettingsSheet = true },
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                        contentPadding = PaddingValues(
                            horizontal = 14.dp,
                            vertical = 12.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        itemsIndexed(
                            items = displayMessages,
                            key = { _, item -> item.id }
                        ) { index, message ->
                            val isLastError = message.isError && index == displayMessages.lastIndex
                            MessageBubble(
                                message = message,
                                isSpeakingThis = voiceState.isSpeaking &&
                                    voiceState.speakingMessageId == message.id,
                                onCopyMessage = { text ->
                                    copyToClipboard(context, "LexaAi", text)
                                    viewModel.emitToast(copiedMessageText)
                                },
                                onCopyCode = { code ->
                                    copyToClipboard(context, "LexaAi Code", code)
                                    viewModel.emitToast(copiedCodeText)
                                },
                                onToggleSpeak = viewModel::toggleSpeakMessage,
                                onRetry = if (isLastError) {
                                    { viewModel.retryLastFailedMessage() }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        ThemeAndSettingsSheet(
            settings = settings,
            onDismiss = { showSettingsSheet = false },
            onSelectPersona = viewModel::setPersona,
            onSelectTheme = viewModel::setTheme,
            onToggleDarkMode = viewModel::setDarkMode,
            onToggleAutoSpeak = viewModel::setAutoSpeak,
            onChangeSpeechSpeed = viewModel::setSpeechSpeed,
            onTestVoice = viewModel::testVoice
        )
    }
}

@Composable
private fun LexaTopBar(
    settings: AppSettings,
    isSpeaking: Boolean,
    onMenuClick: () -> Unit,
    onTogglePersona: () -> Unit,
    onOpenSettings: () -> Unit,
    onStopSpeaking: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val lexaColors = LexaThemeAccess.colors
    val infinite = rememberInfiniteTransition(label = "rainbow_bar")
    val barShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar_shift"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.background.copy(alpha = 0.85f))
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.testTag("open_drawer_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = stringResource(R.string.cd_open_menu),
                    tint = colorScheme.onSurface
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Quick Persona Toggle Pill
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onTogglePersona)
                    .testTag("top_persona_toggle"),
                shape = RoundedCornerShape(50),
                color = colorScheme.primaryContainer.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (settings.persona == LexaPersona.FRIENDLY) {
                            Icons.Rounded.SentimentVerySatisfied
                        } else {
                            Icons.Rounded.Engineering
                        },
                        contentDescription = null,
                        tint = colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(settings.persona.labelRes),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colorScheme.onPrimaryContainer,
                        maxLines = 1
                    )
                }
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("open_settings_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(lexaColors.gradientColors)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = stringResource(R.string.cd_open_settings),
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Subtle animated theme accent line at the bottom of the top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (lexaColors.isMulticolor) 2.5.dp else 1.dp)
                .background(
                    if (lexaColors.isMulticolor) {
                        Brush.horizontalGradient(
                            colors = lexaColors.gradientColors,
                            startX = -200f + (barShift * 400f),
                            endX = 1100f + (barShift * 400f)
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                colorScheme.primary.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    }
                )
        )

        AnimatedVisibility(visible = isSpeaking) {
            Surface(
                color = colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.speaking_status),
                            style = MaterialTheme.typography.labelLarge,
                            color = colorScheme.onPrimaryContainer
                        )
                    }
                    TextButton(
                        onClick = onStopSpeaking,
                        modifier = Modifier.testTag("top_stop_speaking_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = stringResource(R.string.cd_stop_speaking),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.stop_label))
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeState(
    settings: AppSettings,
    isSpeaking: Boolean,
    onQuickPrompt: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val lexaColors = LexaThemeAccess.colors

    val quickPrompts = listOf(
        QuickPromptItem(
            tag = "kotlin",
            icon = Icons.Rounded.Code,
            title = stringResource(R.string.quick_prompt_kotlin),
            prompt = stringResource(R.string.quick_prompt_kotlin_full)
        ),
        QuickPromptItem(
            tag = "debug",
            icon = Icons.Rounded.BugReport,
            title = stringResource(R.string.quick_prompt_debug),
            prompt = stringResource(R.string.quick_prompt_debug_full)
        ),
        QuickPromptItem(
            tag = "python",
            icon = Icons.Rounded.Terminal,
            title = stringResource(R.string.quick_prompt_python),
            prompt = stringResource(R.string.quick_prompt_python_full)
        ),
        QuickPromptItem(
            tag = "chat",
            icon = Icons.Rounded.Forum,
            title = stringResource(R.string.quick_prompt_chat),
            prompt = stringResource(R.string.quick_prompt_chat_full)
        )
    )

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        LexaAvatar(
            size = 112.dp,
            isAnimated = isSpeaking || lexaColors.isMulticolor,
            ringWidth = 3.dp
        )

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = stringResource(R.string.welcome_title),
            style = MaterialTheme.typography.displaySmall,
            color = colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (settings.persona == LexaPersona.FRIENDLY) {
                stringResource(R.string.welcome_subtitle_friendly)
            } else {
                stringResource(R.string.welcome_subtitle_pro)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            quickPrompts.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { item ->
                        QuickPromptCard(
                            tag = item.tag,
                            icon = item.icon,
                            title = item.title,
                            onClick = { onQuickPrompt(item.prompt) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onOpenSettings)
                .testTag("welcome_themes_pill"),
            shape = RoundedCornerShape(50),
            color = colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(lexaColors.gradientColors))
                )
                Text(
                    text = stringResource(
                        R.string.active_theme_pill,
                        stringResource(settings.theme.labelRes)
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.onSurface
                )
            }
        }
    }
}

private data class QuickPromptItem(
    val tag: String,
    val icon: ImageVector,
    val title: String,
    val prompt: String
)

@Composable
private fun QuickPromptCard(
    tag: String,
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("quick_prompt_$tag"),
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surfaceContainer.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
