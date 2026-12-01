package com.example.domain

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import com.example.data.local.DeviceActionEntity

data class ActionExecutionResult(
    val logEntry: DeviceActionEntity,
    val youtubeQuery: String? = null,
    val youtubeUrl: String? = null,
    val touchSimulation: TouchSimulationEvent? = null,
    val userFriendlyNote: String
)

sealed interface TouchSimulationEvent {
    val id: Long
    data class Tap(override val id: Long, val x: Float, val y: Float) : TouchSimulationEvent
    data class Swipe(override val id: Long, val direction: SwipeDirection) : TouchSimulationEvent
}

class DeviceBridgeExecutor(private val context: Context) {

    private val knownAppPackages = mapOf(
        "youtube" to listOf("com.google.android.youtube"),
        "whatsapp" to listOf("com.whatsapp", "com.whatsapp.w4b"),
        "instagram" to listOf("com.instagram.android"),
        "free fire" to listOf("com.dts.freefireth", "com.dts.freefiremax"),
        "free fire max" to listOf("com.dts.freefiremax"),
        "chrome" to listOf("com.android.chrome"),
        "spotify" to listOf("com.spotify.music"),
        "telegram" to listOf("org.telegram.messenger"),
        "maps" to listOf("com.google.android.apps.maps"),
        "google maps" to listOf("com.google.android.apps.maps"),
        "play store" to listOf("com.android.vending"),
        "gmail" to listOf("com.google.android.gm"),
        "calculator" to listOf("com.google.android.calculator", "com.android.calculator2"),
        "clock" to listOf("com.google.android.deskclock", "com.android.deskclock")
    )

    fun execute(command: ParsedCommand, rawCommand: String): ActionExecutionResult {
        return when (command) {
            is ParsedCommand.YouTube -> executeYouTube(command, rawCommand)
            is ParsedCommand.OpenApp -> executeOpenApp(command.appName, rawCommand)
            is ParsedCommand.Tap -> executeTapSimulation(command.x, command.y, rawCommand)
            is ParsedCommand.Swipe -> executeSwipeSimulation(command.direction, rawCommand)
        }
    }

    fun openExternalYouTube(url: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun executeYouTube(command: ParsedCommand.YouTube, rawCommand: String): ActionExecutionResult {
        val url = CommandRouter.buildYouTubeUrl(command.query)
        val label = if (command.query.isBlank()) "YouTube Home" else "YouTube: ${command.query}"
        val launched = openExternalYouTube(url)
        val status = if (launched) "EXECUTED" else "SIMULATED"
        val note = if (launched) {
            "Opened YouTube search/player intent and embedded playable card in chat."
        } else {
            "Prepared playable YouTube card in chat (no external browser/YouTube handler found)."
        }

        return ActionExecutionResult(
            logEntry = DeviceActionEntity(
                actionType = "YOUTUBE_PLAY",
                commandRaw = rawCommand,
                targetLabel = label,
                status = status,
                detailNote = note
            ),
            youtubeQuery = command.query.ifBlank { "YouTube" },
            youtubeUrl = url,
            userFriendlyNote = note
        )
    }

    private fun executeOpenApp(appName: String, rawCommand: String): ActionExecutionResult {
        val normalized = appName.trim().lowercase()
        val pm = context.packageManager

        // Special system intents
        if (normalized == "camera") {
            val camIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val started = tryStartIntent(camIntent)
            val status = if (started) "EXECUTED" else "NOT_INSTALLED"
            val note = if (started) {
                "Launched native Android Camera intent."
            } else {
                "No Camera handler available on this device/emulator. Real OS app launching requires an installed target app."
            }
            return ActionExecutionResult(
                logEntry = DeviceActionEntity(
                    actionType = "APP_LAUNCH",
                    commandRaw = rawCommand,
                    targetLabel = "Camera",
                    status = status,
                    detailNote = note
                ),
                userFriendlyNote = note
            )
        }

        if (normalized == "settings" || normalized == "android settings") {
            val settingsIntent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val started = tryStartIntent(settingsIntent)
            val note = if (started) "Opened Android System Settings." else "Unable to launch System Settings."
            return ActionExecutionResult(
                logEntry = DeviceActionEntity(
                    actionType = "APP_LAUNCH",
                    commandRaw = rawCommand,
                    targetLabel = "Settings",
                    status = if (started) "EXECUTED" else "SIMULATED",
                    detailNote = note
                ),
                userFriendlyNote = note
            )
        }

        if (normalized == "phone" || normalized == "dialer") {
            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val started = tryStartIntent(dialIntent)
            val note = if (started) "Opened Phone Dialer." else "Dialer unavailable on this device."
            return ActionExecutionResult(
                logEntry = DeviceActionEntity(
                    actionType = "APP_LAUNCH",
                    commandRaw = rawCommand,
                    targetLabel = "Phone Dialer",
                    status = if (started) "EXECUTED" else "NOT_INSTALLED",
                    detailNote = note
                ),
                userFriendlyNote = note
            )
        }

        // Known package list lookup
        val candidatePackages = knownAppPackages[normalized].orEmpty()
        for (pkg in candidatePackages) {
            val launchIntent = pm.getLaunchIntentForPackage(pkg)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (launchIntent != null && tryStartIntent(launchIntent)) {
                val note = "Launched $appName ($pkg) natively via Android PackageManager."
                return ActionExecutionResult(
                    logEntry = DeviceActionEntity(
                        actionType = "APP_LAUNCH",
                        commandRaw = rawCommand,
                        targetLabel = appName,
                        status = "EXECUTED",
                        detailNote = note
                    ),
                    userFriendlyNote = note
                )
            }
        }

        // Fallback: check installed launcher activities by label
        val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_DEFAULT_ONLY)
        val matched = resolved.firstOrNull { info ->
            info.loadLabel(pm).toString().contains(normalized, ignoreCase = true)
        }
        if (matched != null) {
            val pkg = matched.activityInfo.packageName
            val launchIntent = pm.getLaunchIntentForPackage(pkg)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (launchIntent != null && tryStartIntent(launchIntent)) {
                val label = matched.loadLabel(pm).toString()
                val note = "Launched $label ($pkg) natively via Android PackageManager."
                return ActionExecutionResult(
                    logEntry = DeviceActionEntity(
                        actionType = "APP_LAUNCH",
                        commandRaw = rawCommand,
                        targetLabel = label,
                        status = "EXECUTED",
                        detailNote = note
                    ),
                    userFriendlyNote = note
                )
            }
        }

        val fallbackNote =
            "Simulated launch for \"$appName\" — package is not installed on this device. Cross-app automation also requires Android AccessibilityService."
        return ActionExecutionResult(
            logEntry = DeviceActionEntity(
                actionType = "APP_LAUNCH",
                commandRaw = rawCommand,
                targetLabel = appName,
                status = "NOT_INSTALLED",
                detailNote = fallbackNote
            ),
            userFriendlyNote = fallbackNote
        )
    }

    private fun executeTapSimulation(x: Float, y: Float, rawCommand: String): ActionExecutionResult {
        val note =
            "Simulated tap at (${x.toInt()}, ${y.toInt()}) on HUD overlay. Real cross-app OS touch injection requires an Android AccessibilityService (dispatchGesture)."
        return ActionExecutionResult(
            logEntry = DeviceActionEntity(
                actionType = "TOUCH_TAP",
                commandRaw = rawCommand,
                targetLabel = "Tap (${x.toInt()}, ${y.toInt()})",
                status = "SIMULATED",
                detailNote = note
            ),
            touchSimulation = TouchSimulationEvent.Tap(
                id = System.currentTimeMillis(),
                x = x,
                y = y
            ),
            userFriendlyNote = note
        )
    }

    private fun executeSwipeSimulation(
        direction: SwipeDirection,
        rawCommand: String
    ): ActionExecutionResult {
        val note =
            "Simulated swipe ${direction.label.uppercase()} gesture on HUD overlay. Real system-wide touch gestures require an Android AccessibilityService (dispatchGesture)."
        return ActionExecutionResult(
            logEntry = DeviceActionEntity(
                actionType = "TOUCH_SWIPE",
                commandRaw = rawCommand,
                targetLabel = "Swipe ${direction.label.uppercase()}",
                status = "SIMULATED",
                detailNote = note
            ),
            touchSimulation = TouchSimulationEvent.Swipe(
                id = System.currentTimeMillis(),
                direction = direction
            ),
            userFriendlyNote = note
        )
    }

    private fun tryStartIntent(intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
