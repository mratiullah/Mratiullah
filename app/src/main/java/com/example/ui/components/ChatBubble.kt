package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.ChatMessageEntity
import com.example.domain.MessageContentParser
import com.example.domain.MessageSegment
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CodeBorder
import com.example.ui.theme.CodeSurface
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.HighCardSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseDeep
import com.example.ui.theme.RoseWarm
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YouTubeRed
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatBubble(
    message: ChatMessageEntity,
    onOpenYouTube: (String) -> Unit,
    onSpeakMessage: (String) -> Unit,
    onOpenDeviceBridge: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUser = message.role == "user"
    val timeLabel = remember(message.timestamp) {
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(message.timestamp))
    }
    val segments = remember(message.text) { MessageContentParser.parse(message.text) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 5.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 560.dp)
        ) {
            if (!isUser) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (message.isError) RoseDeep else RoseWarm)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Yesmin",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (message.isError) RoseWarm else CyanGlow
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(
                    topStart = if (isUser) 20.dp else 6.dp,
                    topEnd = if (isUser) 6.dp else 20.dp,
                    bottomStart = 20.dp,
                    bottomEnd = 20.dp
                ),
                color = Color.Transparent,
                border = BorderStroke(
                    width = 1.dp,
                    brush = if (isUser) {
                        Brush.linearGradient(
                            listOf(CyanGlow.copy(alpha = 0.6f), CyanGlow.copy(alpha = 0.25f))
                        )
                    } else if (message.isError) {
                        Brush.linearGradient(
                            listOf(RoseDeep.copy(alpha = 0.7f), RoseWarm.copy(alpha = 0.4f))
                        )
                    } else {
                        Brush.linearGradient(
                            listOf(RoseWarm.copy(alpha = 0.45f), GlassBorder)
                        )
                    }
                ),
                modifier = Modifier
                    .background(
                        brush = if (isUser) {
                            Brush.linearGradient(
                                listOf(Color(0xFF102A45), Color(0xFF0E1D36))
                            )
                        } else {
                            Brush.linearGradient(
                                listOf(ElevatedCardSurface, Color(0xFF101729))
                            )
                        },
                        shape = RoundedCornerShape(
                            topStart = if (isUser) 20.dp else 6.dp,
                            topEnd = if (isUser) 6.dp else 20.dp,
                            bottomStart = 20.dp,
                            bottomEnd = 20.dp
                        )
                    )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    segments.forEach { segment ->
                        when (segment) {
                            is MessageSegment.Text -> {
                                FormattedMessageText(
                                    text = segment.content,
                                    color = if (message.isError) RoseWarm else TextPrimary
                                )
                            }
                            is MessageSegment.CodeBlock -> {
                                CodeBlockCard(
                                    language = segment.language,
                                    code = segment.code
                                )
                            }
                        }
                    }

                    // Embedded YouTube Song / Video Card
                    if (!message.youtubeUrl.isNullOrBlank()) {
                        YouTubeResultCard(
                            query = message.youtubeQuery ?: "YouTube",
                            url = message.youtubeUrl,
                            onOpenExternal = { onOpenYouTube(message.youtubeUrl) }
                        )
                    }

                    // Device Bridge Summary Pill
                    if (!message.actionSummary.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyanGlow.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenDeviceBridge)
                                .testTag("bubble_device_bridge_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeveloperBoard,
                                    contentDescription = "Device Bridge action",
                                    tint = CyanGlow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Device Bridge: ${message.actionSummary}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyanGlow,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (!isUser) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onSpeakMessage(message.text) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("speak_message_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Read Yesmin reply aloud",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (isUser) {
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 3.dp, end = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun FormattedMessageText(text: String, color: Color) {
    val annotated = remember(text, color) {
        buildAnnotatedString {
            var i = 0
            while (i < text.length) {
                when {
                    text.startsWith("**", i) -> {
                        val end = text.indexOf("**", i + 2)
                        if (end != -1) {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = CyanGlow)) {
                                append(text.substring(i + 2, end))
                            }
                            i = end + 2
                        } else {
                            append(text[i])
                            i++
                        }
                    }
                    text[i] == '`' -> {
                        val end = text.indexOf('`', i + 1)
                        if (end != -1) {
                            withStyle(
                                SpanStyle(
                                    fontFamily = JetBrainsMonoFamily,
                                    background = CodeSurface,
                                    color = AmberGold
                                )
                            ) {
                                append(" ${text.substring(i + 1, end)} ")
                            }
                            i = end + 1
                        } else {
                            append(text[i])
                            i++
                        }
                    }
                    else -> {
                        append(text[i])
                        i++
                    }
                }
            }
        }
    }
    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyLarge,
        color = color
    )
}

@Composable
private fun CodeBlockCard(
    language: String,
    code: String
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CodeSurface,
        border = BorderStroke(1.dp, CodeBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("code_block_card")
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HighCardSurface.copy(alpha = 0.65f))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = "Code language",
                        tint = CyanGlow,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = language.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanGlow
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (copied) EmeraldActive.copy(alpha = 0.16f) else ElevatedCardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (copied) EmeraldActive.copy(alpha = 0.5f) else GlassBorder
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(code))
                            copied = true
                        }
                        .testTag("copy_code_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = "Copy code",
                            tint = if (copied) EmeraldActive else TextPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (copied) "Copied!" else "Copy Code",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (copied) EmeraldActive else TextPrimary
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = JetBrainsMonoFamily
                    ),
                    color = Color(0xFFE2E8F0)
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeResultCard(
    query: String,
    url: String,
    onOpenExternal: () -> Unit
) {
    var showInlinePlayer by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF141020),
        border = BorderStroke(1.dp, YouTubeRed.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("youtube_result_card")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(YouTubeRed.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircle,
                        contentDescription = "YouTube Launcher",
                        tint = YouTubeRed,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "YOUTUBE LAUNCHER",
                        style = MaterialTheme.typography.labelSmall,
                        color = YouTubeRed
                    )
                    Text(
                        text = query,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onOpenExternal,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = YouTubeRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("youtube_play_external_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open YouTube", maxLines = 1)
                }

                OutlinedButton(
                    onClick = { showInlinePlayer = !showInlinePlayer },
                    border = BorderStroke(1.dp, GlassBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("youtube_inline_toggle_button")
                ) {
                    Icon(
                        imageVector = if (showInlinePlayer) Icons.Rounded.ExpandLess else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (showInlinePlayer) "Hide Player" else "Play Inline", maxLines = 1)
                }
            }

            AnimatedVisibility(visible = showInlinePlayer) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianBg)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    webViewClient = WebViewClient()
                                    loadUrl(url)
                                }
                            },
                            modifier = Modifier.matchParentSize()
                        )
                    }
                }
            }
        }
    }
}
