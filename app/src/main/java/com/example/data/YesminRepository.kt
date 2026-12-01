package com.example.data

import com.example.data.local.ChatDao
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DeviceActionDao
import com.example.data.local.DeviceActionEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.YesminSettings
import com.example.data.remote.GeminiClient
import com.example.data.remote.GeminiResult
import kotlinx.coroutines.flow.Flow

class YesminRepository(
    private val chatDao: ChatDao,
    private val deviceActionDao: DeviceActionDao,
    private val settingsDataStore: SettingsDataStore,
    private val geminiClient: GeminiClient
) {
    val messagesFlow: Flow<List<ChatMessageEntity>> = chatDao.observeAllMessages()
    val deviceActionsFlow: Flow<List<DeviceActionEntity>> = deviceActionDao.observeAllActions()
    val settingsFlow: Flow<YesminSettings> = settingsDataStore.settingsFlow

    suspend fun addMessage(message: ChatMessageEntity): Long = chatDao.insertMessage(message)

    suspend fun getRecentConversation(limit: Int = 14): List<Pair<String, String>> {
        return chatDao.getRecentMessages(limit)
            .reversed()
            .filter { !it.isError }
            .map { it.role to it.text }
    }

    suspend fun clearChatHistory() = chatDao.clearAllMessages()

    suspend fun logDeviceAction(action: DeviceActionEntity): Long =
        deviceActionDao.insertAction(action)

    suspend fun clearDeviceActions() = deviceActionDao.clearAllActions()

    suspend fun saveApiKey(apiKey: String) = settingsDataStore.saveApiKey(apiKey)

    suspend fun saveSelectedModel(model: String) = settingsDataStore.saveSelectedModel(model)

    suspend fun saveWarmthLevel(warmth: Float) = settingsDataStore.saveWarmthLevel(warmth)

    suspend fun setTtsEnabled(enabled: Boolean) = settingsDataStore.setTtsEnabled(enabled)

    suspend fun askGemini(
        settings: YesminSettings,
        history: List<Pair<String, String>>,
        prompt: String
    ): GeminiResult {
        val result = geminiClient.generateReply(
            apiKey = settings.apiKey,
            model = settings.selectedModel,
            warmthLevel = settings.warmthLevel,
            history = history,
            userMessage = prompt
        )
        if (result is GeminiResult.Success) {
            settingsDataStore.setConnectionVerified(true)
        }
        return result
    }

    suspend fun testGeminiConnection(apiKey: String, model: String): GeminiResult {
        val result = geminiClient.testConnection(apiKey, model)
        settingsDataStore.setConnectionVerified(result is GeminiResult.Success)
        return result
    }
}
