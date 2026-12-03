package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AssistantLanguage
import com.example.data.ChatMessage
import com.example.ui.StrategyHubUiState
import com.example.ui.StrategyHubViewModel
import com.example.ui.theme.BlackDeep
import com.example.ui.theme.Gray200
import com.example.ui.theme.Gray400
import com.example.ui.theme.Gray600
import com.example.ui.theme.Gray800
import com.example.ui.theme.PureWhite

@Composable
fun CopilotPanel(
    uiState: StrategyHubUiState,
    viewModel: StrategyHubViewModel,
    isListening: Boolean,
    isSpeaking: Boolean,
    partialTranscript: String,
    fallbackNotice: String?,
    onDismissNotice: () -> Unit,
    onStartListening: (AssistantLanguage) -> Unit,
    onStopListening: () -> Unit,
    onToggleVoiceOutput: () -> Unit,
    onStopSpeaking: () -> Unit,
    onSendMessage: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var permissionDeniedNotice by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    BackHandler(enabled = uiState.copilotOpen) {
        onClose()
    }

    LaunchedEffect(partialTranscript) {
        if (partialTranscript.isNotBlank()) {
            inputText = partialTranscript
        }
    }

    LaunchedEffect(uiState.copilotMessages.size) {
        if (uiState.copilotMessages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.copilotMessages.lastIndex)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNotice = null
            onStartListening(uiState.copilotLanguage)
        } else {
            permissionDeniedNotice = context.getString(R.string.mic_permission_denied)
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Dark Executive Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BlackDeep)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        InteractiveText(
                            text = when (uiState.copilotLanguage) {
                                AssistantLanguage.KA -> "სტრატეგიისა და რისკის ასისტენტი"
                                AssistantLanguage.RU -> "Ассистент по рискам и стратегии"
                                AssistantLanguage.EN -> "Strategy & Risk Copilot"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            baseColor = PureWhite
                        )
                        Text(
                            text = "CONTEXT: ${uiState.activeModule.label.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Gray400
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("copilot_close_button")
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close assistant", tint = PureWhite)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .background(Gray800, RoundedCornerShape(6.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        AssistantLanguage.entries.forEach { lang ->
                            val selected = uiState.copilotLanguage == lang
                            Surface(
                                onClick = {
                                    onStopSpeaking()
                                    onDismissNotice()
                                    viewModel.selectCopilotLanguage(lang)
                                },
                                color = if (selected) PureWhite else Gray800,
                                contentColor = if (selected) BlackDeep else Gray400,
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.testTag("copilot_lang_${lang.shortCode.lowercase()}")
                            ) {
                                Text(
                                    text = lang.shortCode,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onToggleVoiceOutput,
                            color = if (uiState.copilotVoiceOutputEnabled) PureWhite else BlackDeep,
                            contentColor = if (uiState.copilotVoiceOutputEnabled) BlackDeep else Gray200,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(
                                1.dp,
                                if (uiState.copilotVoiceOutputEnabled) PureWhite else Gray600
                            ),
                            modifier = Modifier.testTag("copilot_voice_toggle_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.copilotVoiceOutputEnabled) {
                                        Icons.AutoMirrored.Outlined.VolumeUp
                                    } else {
                                        Icons.AutoMirrored.Outlined.VolumeOff
                                    },
                                    contentDescription = if (uiState.copilotVoiceOutputEnabled) "AI Speak ON" else "AI Speak OFF",
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (uiState.copilotVoiceOutputEnabled) "AI Speak: ON" else "AI Speak: OFF",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (isSpeaking) {
                            OutlinedButton(
                                onClick = onStopSpeaking,
                                border = BorderStroke(1.dp, PureWhite),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.testTag("copilot_stop_speech_button")
                            ) {
                                Icon(Icons.Outlined.Stop, contentDescription = "Stop speaking", tint = PureWhite, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Stop", style = MaterialTheme.typography.labelSmall, color = PureWhite)
                            }
                        }
                    }
                }
            }

            // State Indicator Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                if (isListening || uiState.copilotThinking || isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                CircleShape
                            )
                    )
                    Text(
                        text = when {
                            isListening -> when (uiState.copilotLanguage) {
                                AssistantLanguage.KA -> "გისმენთ (KA)..."
                                AssistantLanguage.RU -> "Слушаю (RU)..."
                                AssistantLanguage.EN -> "Listening (EN)..."
                            }
                            uiState.copilotThinking -> when (uiState.copilotLanguage) {
                                AssistantLanguage.KA -> "ანალიზი მიმდინარეობს..."
                                AssistantLanguage.RU -> "Анализирую..."
                                AssistantLanguage.EN -> "Analyzing..."
                            }
                            isSpeaking -> when (uiState.copilotLanguage) {
                                AssistantLanguage.KA -> "ხმოვანი წაკითხვა..."
                                AssistantLanguage.RU -> "Озвучиваю..."
                                AssistantLanguage.EN -> "Speaking..."
                            }
                            else -> when (uiState.copilotLanguage) {
                                AssistantLanguage.KA -> "მზადაა"
                                AssistantLanguage.RU -> "Готов"
                                AssistantLanguage.EN -> "Ready"
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = if (uiState.copilotVoiceOutputEnabled) {
                        when (uiState.copilotLanguage) {
                            AssistantLanguage.KA -> "ხმოვანი რეჟიმი ჩართულია"
                            AssistantLanguage.RU -> "Голосовой режим"
                            AssistantLanguage.EN -> "Voice-Enabled Mode"
                        }
                    } else {
                        when (uiState.copilotLanguage) {
                            AssistantLanguage.KA -> "მხოლოდ ტექსტური რეჟიმი"
                            AssistantLanguage.RU -> "Только текстовый режим"
                            AssistantLanguage.EN -> "Text-Only Mode"
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (uiState.isPlaceholderAiMode) {
                AiSampleNoticeBanner(
                    visible = true,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            val activeNotice = permissionDeniedNotice ?: fallbackNotice
            if (activeNotice != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            permissionDeniedNotice = null
                            onDismissNotice()
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Dismiss notice",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.copilotMessages, key = { it.id }) { msg ->
                    ChatMessageBubble(msg)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                viewModel.localizedQuickPrompts(uiState.copilotLanguage).forEach { prompt ->
                    OutlinedButton(
                        onClick = { onSendMessage(prompt) },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(99.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(prompt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = {
                        if (isListening) {
                            onStopListening()
                        } else {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                onStartListening(uiState.copilotLanguage)
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    color = if (isListening) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isListening) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isListening) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("copilot_mic_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = if (isListening) "Stop listening" else "Speak into microphone"
                        )
                    }
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = when (uiState.copilotLanguage) {
                                AssistantLanguage.KA -> "დასვით კითხვა..."
                                AssistantLanguage.RU -> "Задайте вопрос..."
                                AssistantLanguage.EN -> "Ask about risk, plan, or SWOT..."
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("copilot_text_input")
                )

                Button(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("copilot_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Send message", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(msg: ChatMessage) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
    ) {
        val bg = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
        val fg = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        val metaFg = if (msg.isUser) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant

        Surface(
            color = bg,
            contentColor = fg,
            border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.widthIn(max = 340.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                InteractiveText(
                    text = msg.text,
                    style = MaterialTheme.typography.bodyMedium,
                    baseColor = fg
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${if (msg.isUser) "EXECUTIVE" else "AI COPILOT"} · ${msg.language.shortCode}",
                        style = MaterialTheme.typography.labelSmall,
                        color = metaFg
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = msg.timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = metaFg
                    )
                }
            }
        }
    }
}
