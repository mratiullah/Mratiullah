package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.GeminiModels
import com.example.data.local.YesminSettings
import com.example.ui.ConnectionTestState
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseDeep
import com.example.ui.theme.RoseWarm
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    settings: YesminSettings,
    connectionTestState: ConnectionTestState,
    onDismiss: () -> Unit,
    onSaveApiKey: (String) -> Unit,
    onSelectModel: (String) -> Unit,
    onChangeWarmth: (Float) -> Unit,
    onToggleTts: (Boolean) -> Unit,
    onTestConnection: (apiKey: String, model: String) -> Unit,
    onClearChatHistory: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var apiKeyDraft by remember(settings.apiKey) { mutableStateOf(settings.apiKey) }
    var showApiKey by remember { mutableStateOf(false) }
    var savedBanner by remember { mutableStateOf(false) }
    var clearedBanner by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepSlateSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = CyanGlow
                    )
                    Column {
                        Text(
                            text = "Gemini Brain Settings",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Saved locally on device • Private to you",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Settings",
                        tint = TextSecondary
                    )
                }
            }

            HorizontalDivider(color = GlassBorder)

            // Gemini API Key Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedCardSurface,
                border = BorderStroke(1.dp, GlassBorder),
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
                            tint = CyanGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Google Gemini API Key",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = {
                            apiKeyDraft = it
                            savedBanner = false
                        },
                        placeholder = {
                            Text("AIza...", color = TextMuted)
                        },
                        singleLine = true,
                        visualTransformation = if (showApiKey) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { showApiKey = !showApiKey },
                                modifier = Modifier.testTag("toggle_api_key_visibility")
                            ) {
                                Icon(
                                    imageVector = if (showApiKey) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = if (showApiKey) "Hide API Key" else "Show API Key",
                                    tint = TextSecondary
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = ObsidianBg,
                            unfocusedContainerColor = ObsidianBg,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("api_key_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onSaveApiKey(apiKeyDraft)
                                savedBanner = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanGlow,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_api_key_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Key", fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = {
                                savedBanner = false
                                onTestConnection(apiKeyDraft, settings.selectedModel)
                            },
                            enabled = connectionTestState !is ConnectionTestState.Testing,
                            border = BorderStroke(1.dp, RoseWarm.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseWarm),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("test_connection_button")
                        ) {
                            if (connectionTestState is ConnectionTestState.Testing) {
                                CircularProgressIndicator(
                                    color = RoseWarm,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.NetworkCheck,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Test Gemini", maxLines = 1)
                        }
                    }

                    AnimatedVisibility(visible = savedBanner) {
                        Text(
                            text = "API Key saved locally! Yesmin is ready.",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldActive
                        )
                    }

                    // Connection Test Result
                    when (connectionTestState) {
                        is ConnectionTestState.Success -> {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldActive.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, EmeraldActive.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("connection_test_success")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldActive,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Connected to ${connectionTestState.model} in ${connectionTestState.latencyMs}ms • \"${connectionTestState.reply}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldActive
                                    )
                                }
                            }
                        }

                        is ConnectionTestState.Failure -> {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = RoseDeep.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, RoseDeep.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("connection_test_error")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = RoseWarm,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = connectionTestState.error,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RoseWarm
                                    )
                                }
                            }
                        }

                        else -> Unit
                    }
                }
            }

            // Gemini Model Selector
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedCardSurface,
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Gemini Model",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GeminiModels.AVAILABLE_MODELS.forEach { model ->
                            val selected = settings.selectedModel == model
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) CyanGlow.copy(alpha = 0.18f) else ObsidianBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) CyanGlow else GlassBorder
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectModel(model) }
                                    .testTag("model_chip_$model")
                            ) {
                                Text(
                                    text = if (model == GeminiModels.DEFAULT_MODEL) "$model (Default)" else model,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) CyanGlow else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Personality Warmth & Playfulness
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedCardSurface,
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val percent = (settings.warmthLevel * 100).roundToInt()
                    val moodLabel = when {
                        percent >= 75 -> "Extra Caring & Playful Jaan ($percent%)"
                        percent >= 40 -> "Warm & Supportive Companion ($percent%)"
                        else -> "Focused J.A.R.V.I.S. Tech Mode ($percent%)"
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = RoseWarm,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Personality Warmth & Playfulness",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = moodLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = RoseWarm
                    )
                    Slider(
                        value = settings.warmthLevel,
                        onValueChange = onChangeWarmth,
                        colors = SliderDefaults.colors(
                            thumbColor = RoseWarm,
                            activeTrackColor = RoseWarm,
                            inactiveTrackColor = GlassBorder
                        ),
                        modifier = Modifier.testTag("warmth_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto Voice Reply (TTS)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Yesmin speaks replies aloud automatically",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = settings.ttsEnabled,
                            onCheckedChange = onToggleTts,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBg,
                                checkedTrackColor = RoseWarm,
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = ObsidianBg
                            ),
                            modifier = Modifier.testTag("settings_tts_switch")
                        )
                    }
                }
            }

            // Danger / Maintenance Zone
            OutlinedButton(
                onClick = {
                    onClearChatHistory()
                    clearedBanner = true
                },
                border = BorderStroke(1.dp, RoseDeep.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseWarm),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("clear_chat_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (clearedBanner) "Chat History Cleared" else "Clear Chat History")
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
