package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user" or "yesmin"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val youtubeQuery: String? = null,
    val youtubeUrl: String? = null,
    val actionSummary: String? = null,
    val isError: Boolean = false
)

@Entity(tableName = "device_actions")
data class DeviceActionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actionType: String, // "APP_LAUNCH", "TOUCH_TAP", "TOUCH_SWIPE", "YOUTUBE_PLAY"
    val commandRaw: String,
    val targetLabel: String,
    val status: String, // "EXECUTED", "SIMULATED", "NOT_INSTALLED"
    val detailNote: String,
    val timestamp: Long = System.currentTimeMillis()
)
