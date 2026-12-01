package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.ChatBubble
import com.example.ui.components.ChatComposer
import com.example.ui.components.DeviceBridgeSheet
import com.example.ui.components.SettingsSheet
import com.example.ui.components.TouchSimulationOverlay
import com.example.ui.components.YesminHeader
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseWarm
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YouTubeRed

@Composable
fun YesminScreen(
    viewModel: YesminViewModel = viewModel()
) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val deviceActions by viewModel.deviceActions.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val speechState by viewModel.speechState.collectAsStateWithLifecycle()
    val connectionTestState by viewModel.connectionTestState.collectAsStateWithLifecycle()
    val activeTouchEvent by viewModel.activeTouchEvent.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showDeviceBridgeSheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, isGenerating) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CyanGlow.copy(alpha = 0.11f), ObsidianBg.copy(alpha = 0f)),
                        center = Offset(size.width * 0.18f, size.height * 0.14f),
                        radius = size.maxDimension * 0.45f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(RoseWarm.copy(alpha = 0.09f), ObsidianBg.copy(alpha = 0f)),
                        center = Offset(size.width * 0.85f, size.height * 0.72f),
                        radius = size.maxDimension * 0.45f
                    )
                )
            }
    ) {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                YesminHeader(
                    hasApiKey = settings.hasApiKey,
                    ttsEnabled = settings.ttsEnabled,
                    actionCount = deviceActions.size,
                    onStatusClick = { showSettingsSheet = true },
                    onToggleTts = { viewModel.toggleTts() },
                    onOpenDeviceBridge = { showDeviceBridgeSheet = true },
                    onOpenSettings = { showSettingsSheet = true }
                )
            },
            bottomBar = {
                ChatComposer(
                    inputText = inputText,
                    onInputChange = { inputText = it },
                    isGenerating = isGenerating,
                    speechState = speechState,
                    onSend = { textToSend ->
                        inputText = ""
                        viewModel.sendMessage(textToSend)
                    },
                    onStartVoice = {
                        viewModel.startVoiceInput { recognized ->
                            inputText = ""
                            viewModel.sendMessage(recognized)
                        }
                    },
                    onStopVoice = { viewModel.stopVoiceInput() }
                )
            }
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    if (messages.isEmpty()) {
                        YesminHeroEmptyState(
                            hasApiKey = settings.hasApiKey,
                            onOpenSettings = { showSettingsSheet = true },
                            onPromptSelected = { prompt -> viewModel.sendMessage(prompt) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("chat_message_list")
                        ) {
                            items(messages, key = { it.id }) { msg ->
                                ChatBubble(
                                    message = msg,
                                    onOpenYouTube = { url -> viewModel.openYouTubeUrl(url) },
                                    onSpeakMessage = { text -> viewModel.speakMessage(text) },
                                    onOpenDeviceBridge = { showDeviceBridgeSheet = true }
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = isGenerating) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                color = RoseWarm,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Yesmin soch rahi hai, ek second jaan…",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyanGlow
                            )
                        }
                    }
                }
            }
        }

        // Non-blocking HUD Touch & Swipe Simulator Overlay
        TouchSimulationOverlay(event = activeTouchEvent)
    }

    if (showSettingsSheet) {
        SettingsSheet(
            settings = settings,
            connectionTestState = connectionTestState,
            onDismiss = {
                showSettingsSheet = false
                viewModel.resetConnectionTestState()
            },
            onSaveApiKey = { key -> viewModel.saveApiKey(key) },
            onSelectModel = { model -> viewModel.saveSelectedModel(model) },
            onChangeWarmth = { warmth -> viewModel.saveWarmthLevel(warmth) },
            onToggleTts = { enabled -> viewModel.setTtsEnabled(enabled) },
            onTestConnection = { key, model -> viewModel.testGeminiConnection(key, model) },
            onClearChatHistory = { viewModel.clearChatHistory() }
        )
    }

    if (showDeviceBridgeSheet) {
        DeviceBridgeSheet(
            actions = deviceActions,
            onDismiss = { showDeviceBridgeSheet = false },
            onRunQuickAction = { cmd -> viewModel.simulateBridgeAction(cmd) },
            onClearActions = { viewModel.clearDeviceActions() }
        )
    }
}

@Composable
private fun YesminHeroEmptyState(
    hasApiKey: Boolean,
    onOpenSettings: () -> Unit,
    onPromptSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 22.dp)
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .border(
                            width = 2.5.dp,
                            brush = Brush.linearGradient(listOf(CyanGlow, RoseWarm)),
                            shape = CircleShape
                        )
                        .padding(4.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_yesmin_avatar),
                        contentDescription = "Yesmin AI Hero Portrait",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(CircleShape)
                    )
                }

                Text(
                    text = "Hey jaan, main Yesmin hoon ✨",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Tumhari J.A.R.V.I.S.-inspired AI companion — Hinglish chat, coding help, YouTube music launcher aur Device Bridge sab ek saath.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (!hasApiKey) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AmberGold.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = AmberGold
                            )
                            Text(
                                text = "Gemini Brain Connect Karo",
                                style = MaterialTheme.typography.titleMedium,
                                color = AmberGold
                            )
                        }
                        Text(
                            text = "Settings mein apni Google Gemini API key save karo taaki main smart Hinglish baatein aur coding kar sakoon.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                        Button(
                            onClick = onOpenSettings,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberGold,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("hero_open_settings_button")
                        ) {
                            Text("Open Gemini Settings", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroCapabilityTile(
                    icon = Icons.Rounded.PlayCircle,
                    accent = YouTubeRed,
                    title = "YouTube Song Launcher",
                    subtitle = "\"YouTube par Kesariya chalao\"",
                    onClick = { onPromptSelected("YouTube par Kesariya chalao") }
                )
                HeroCapabilityTile(
                    icon = Icons.Rounded.Code,
                    accent = CyanGlow,
                    title = "Coding Assistant Mode",
                    subtitle = "\"Termux ke liye Python backup script likho\"",
                    onClick = { onPromptSelected("Termux ke liye Python backup script likho") }
                )
                HeroCapabilityTile(
                    icon = Icons.Rounded.DeveloperBoard,
                    accent = AmberGold,
                    title = "App Launcher & Touch Bridge",
                    subtitle = "\"Open WhatsApp\" • \"tap 540, 1200\" • \"swipe up\"",
                    onClick = { onPromptSelected("tap 540, 1200") }
                )
                HeroCapabilityTile(
                    icon = Icons.Rounded.Favorite,
                    accent = RoseWarm,
                    title = "Warm Hinglish Companion",
                    subtitle = "\"Aaj thoda thak gaya hoon Yesmin, kuch sweet bolo\"",
                    onClick = { onPromptSelected("Aaj thoda thak gaya hoon Yesmin, kuch sweet bolo") }
                )
            }
        }
    }
}

@Composable
private fun HeroCapabilityTile(
    icon: ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ElevatedCardSurface,
        border = BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}
