package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.YesminRepository
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DeviceActionEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.YesminDatabase
import com.example.data.local.YesminSettings
import com.example.data.remote.GeminiClient
import com.example.data.remote.GeminiResult
import com.example.domain.ActionExecutionResult
import com.example.domain.CommandRouter
import com.example.domain.DeviceBridgeExecutor
import com.example.domain.ParsedCommand
import com.example.domain.TouchSimulationEvent
import com.example.voice.SpeechInputState
import com.example.voice.VoiceManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ConnectionTestState {
    data object Idle : ConnectionTestState
    data object Testing : ConnectionTestState
    data class Success(val model: String, val latencyMs: Long, val reply: String) : ConnectionTestState
    data class Failure(val error: String) : ConnectionTestState
}

class YesminViewModel(application: Application) : AndroidViewModel(application) {

    private val database = YesminDatabase.getInstance(application)
    private val settingsDataStore = SettingsDataStore(application)
    private val geminiClient = GeminiClient()
    private val repository = YesminRepository(
        chatDao = database.chatDao(),
        deviceActionDao = database.deviceActionDao(),
        settingsDataStore = settingsDataStore,
        geminiClient = geminiClient
    )
    private val deviceBridge = DeviceBridgeExecutor(application)
    val voiceManager = VoiceManager(application)

    val messages: StateFlow<List<ChatMessageEntity>> = repository.messagesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deviceActions: StateFlow<List<DeviceActionEntity>> = repository.deviceActionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<YesminSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), YesminSettings())

    val speechState: StateFlow<SpeechInputState> = voiceManager.speechState
    val isSpeaking: StateFlow<Boolean> = voiceManager.isSpeaking

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _connectionTestState = MutableStateFlow<ConnectionTestState>(ConnectionTestState.Idle)
    val connectionTestState: StateFlow<ConnectionTestState> = _connectionTestState.asStateFlow()

    private val _activeTouchEvent = MutableStateFlow<TouchSimulationEvent?>(null)
    val activeTouchEvent: StateFlow<TouchSimulationEvent?> = _activeTouchEvent.asStateFlow()

    fun sendMessage(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty() || _isGenerating.value) return

        viewModelScope.launch {
            val currentSettings = settings.value
            val historyBefore = repository.getRecentConversation(limit = 12)

            repository.addMessage(
                ChatMessageEntity(
                    role = "user",
                    text = trimmed
                )
            )

            val explicitCommand = CommandRouter.parseUserCommand(trimmed)
            if (explicitCommand != null) {
                handleExplicitCommand(
                    command = explicitCommand,
                    rawInput = trimmed,
                    currentSettings = currentSettings,
                    historyBefore = historyBefore
                )
                return@launch
            }

            if (!currentSettings.hasApiKey) {
                val missingKeyText =
                    "Jaan, mera Gemini Brain abhi sleep mode mein hai kyunki API Key set nahi hai. Top-right Settings icon ya 'API Key Required' badge par tap karke apni Google Gemini API Key save kar do—phir main coding, Hinglish chat, aur smart commands sab sambhal lungi! ✨"
                repository.addMessage(
                    ChatMessageEntity(
                        role = "yesmin",
                        text = missingKeyText,
                        isError = false
                    )
                )
                if (currentSettings.ttsEnabled) voiceManager.speak(missingKeyText)
                return@launch
            }

            _isGenerating.value = true
            when (val result = repository.askGemini(currentSettings, historyBefore, trimmed)) {
                is GeminiResult.Success -> {
                    val extracted = CommandRouter.extractDirectives(result.text)
                    var ytQuery: String? = null
                    var ytUrl: String? = null
                    var actionSummary: String? = null

                    if (extracted.commands.isNotEmpty()) {
                        val summaries = mutableListOf<String>()
                        extracted.commands.forEach { cmd ->
                            val execResult = executeAndRecord(cmd, trimmed)
                            if (execResult.youtubeUrl != null) {
                                ytQuery = execResult.youtubeQuery
                                ytUrl = execResult.youtubeUrl
                            }
                            summaries.add("${execResult.logEntry.targetLabel} • ${execResult.logEntry.status}")
                        }
                        actionSummary = summaries.joinToString(" | ")
                    }

                    val finalText = extracted.cleanText.ifBlank {
                        "Ho gaya jaan! Check kar lo."
                    }
                    repository.addMessage(
                        ChatMessageEntity(
                            role = "yesmin",
                            text = finalText,
                            youtubeQuery = ytQuery,
                            youtubeUrl = ytUrl,
                            actionSummary = actionSummary
                        )
                    )
                    if (currentSettings.ttsEnabled) voiceManager.speak(finalText)
                }

                is GeminiResult.Error -> {
                    val errText =
                        "Oops jaan, Gemini Brain se connect karte waqt issue aaya: ${result.message}"
                    repository.addMessage(
                        ChatMessageEntity(
                            role = "yesmin",
                            text = errText,
                            isError = true
                        )
                    )
                }
            }
            _isGenerating.value = false
        }
    }

    private suspend fun handleExplicitCommand(
        command: ParsedCommand,
        rawInput: String,
        currentSettings: YesminSettings,
        historyBefore: List<Pair<String, String>>
    ) {
        val execResult = executeAndRecord(command, rawInput)
        val summaryBadge = "${execResult.logEntry.targetLabel} • ${execResult.logEntry.status}"

        if (currentSettings.hasApiKey) {
            _isGenerating.value = true
            val bridgePrompt =
                "User gave command: \"$rawInput\". Device Bridge result: ${execResult.userFriendlyNote}. Respond naturally as Yesmin in 1-2 warm Hinglish sentences confirming this action without repeating raw system tags."
            val geminiReply = repository.askGemini(currentSettings, historyBefore, bridgePrompt)
            _isGenerating.value = false

            val replyText = when (geminiReply) {
                is GeminiResult.Success -> CommandRouter.extractDirectives(geminiReply.text).cleanText
                is GeminiResult.Error -> buildFallbackActionReply(command, execResult)
            }

            repository.addMessage(
                ChatMessageEntity(
                    role = "yesmin",
                    text = replyText,
                    youtubeQuery = execResult.youtubeQuery,
                    youtubeUrl = execResult.youtubeUrl,
                    actionSummary = summaryBadge
                )
            )
            if (currentSettings.ttsEnabled) voiceManager.speak(replyText)
        } else {
            val replyText = buildFallbackActionReply(command, execResult)
            repository.addMessage(
                ChatMessageEntity(
                    role = "yesmin",
                    text = replyText,
                    youtubeQuery = execResult.youtubeQuery,
                    youtubeUrl = execResult.youtubeUrl,
                    actionSummary = summaryBadge
                )
            )
            if (currentSettings.ttsEnabled) voiceManager.speak(replyText)
        }
    }

    private fun buildFallbackActionReply(
        command: ParsedCommand,
        execResult: ActionExecutionResult
    ): String {
        return when (command) {
            is ParsedCommand.YouTube -> {
                if (command.query.isBlank()) {
                    "YouTube ready hai jaan! Niche card se directly open kar sakte ho."
                } else {
                    "\"${command.query}\" YouTube par ready kar diya hai jaan! Card par tap karke abhi play karo."
                }
            }
            is ParsedCommand.OpenApp -> execResult.userFriendlyNote
            is ParsedCommand.Tap -> execResult.userFriendlyNote
            is ParsedCommand.Swipe -> execResult.userFriendlyNote
        }
    }

    private suspend fun executeAndRecord(
        command: ParsedCommand,
        rawInput: String
    ): ActionExecutionResult {
        val result = deviceBridge.execute(command, rawInput)
        repository.logDeviceAction(result.logEntry)
        result.touchSimulation?.let { event ->
            triggerTouchOverlay(event)
        }
        return result
    }

    private fun triggerTouchOverlay(event: TouchSimulationEvent) {
        viewModelScope.launch {
            _activeTouchEvent.value = event
            delay(1900L)
            if (_activeTouchEvent.value?.id == event.id) {
                _activeTouchEvent.value = null
            }
        }
    }

    fun openYouTubeUrl(url: String) {
        deviceBridge.openExternalYouTube(url)
    }

    fun simulateBridgeAction(rawCommand: String) {
        sendMessage(rawCommand)
    }

    fun saveApiKey(apiKey: String) {
        viewModelScope.launch {
            repository.saveApiKey(apiKey)
            _connectionTestState.value = ConnectionTestState.Idle
        }
    }

    fun saveSelectedModel(model: String) {
        viewModelScope.launch {
            repository.saveSelectedModel(model)
        }
    }

    fun saveWarmthLevel(warmth: Float) {
        viewModelScope.launch {
            repository.saveWarmthLevel(warmth)
        }
    }

    fun toggleTts() {
        val next = !settings.value.ttsEnabled
        viewModelScope.launch {
            repository.setTtsEnabled(next)
            if (!next) voiceManager.stopSpeaking()
        }
    }

    fun setTtsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setTtsEnabled(enabled)
            if (!enabled) voiceManager.stopSpeaking()
        }
    }

    fun testGeminiConnection(apiKey: String, model: String) {
        viewModelScope.launch {
            _connectionTestState.value = ConnectionTestState.Testing
            repository.saveApiKey(apiKey)
            repository.saveSelectedModel(model)
            when (val res = repository.testGeminiConnection(apiKey.trim(), model)) {
                is GeminiResult.Success -> {
                    _connectionTestState.value = ConnectionTestState.Success(
                        model = model,
                        latencyMs = res.latencyMs,
                        reply = res.text
                    )
                }
                is GeminiResult.Error -> {
                    _connectionTestState.value = ConnectionTestState.Failure(res.message)
                }
            }
        }
    }

    fun resetConnectionTestState() {
        _connectionTestState.value = ConnectionTestState.Idle
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    fun clearDeviceActions() {
        viewModelScope.launch {
            repository.clearDeviceActions()
        }
    }

    fun startVoiceInput(onRecognized: (String) -> Unit) {
        voiceManager.startListening(onFinalResult = onRecognized)
    }

    fun stopVoiceInput() {
        voiceManager.stopListening()
    }

    fun speakMessage(text: String) {
        voiceManager.speak(text)
    }

    fun stopSpeaking() {
        voiceManager.stopSpeaking()
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.release()
    }
}
