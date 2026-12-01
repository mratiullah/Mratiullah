package com.example.domain

import java.net.URLEncoder

sealed interface ParsedCommand {
    data class YouTube(val query: String, val isDirectOpenOnly: Boolean = false) : ParsedCommand
    data class OpenApp(val appName: String) : ParsedCommand
    data class Tap(val x: Float, val y: Float) : ParsedCommand
    data class Swipe(val direction: SwipeDirection) : ParsedCommand
}

enum class SwipeDirection(val label: String) {
    UP("up"),
    DOWN("down"),
    LEFT("left"),
    RIGHT("right")
}

data class ExtractedDirectives(
    val cleanText: String,
    val commands: List<ParsedCommand>
)

object CommandRouter {

    private val ytParRegex = Regex(
        """(?i)(?:youtube\s+(?:par|pe|mein|me)\s+)(.+?)(?:\s+(?:chalao|chala\s*do|play\s*karo|lagao|sunao|bajao|search\s*karo|dikhao))?$"""
    )
    private val ytPostRegex = Regex(
        """(?i)^(.+?)\s+youtube\s+(?:par|pe|mein|me)\s+(?:chalao|chala\s*do|play\s*karo|lagao|sunao|bajao|search\s*karo|dikhao)$"""
    )
    private val playOnYtRegex = Regex(
        """(?i)^(?:play|search|find|watch)\s+(.+?)\s+(?:on\s+)?youtube$"""
    )
    private val openYtRegex = Regex(
        """(?i)^(?:open\s+youtube|youtube\s+(?:kholo|open\s*karo|launch\s*karo))$"""
    )

    private val openAppPrefixRegex = Regex(
        """(?i)^(?:open|launch|start|kholo)\s+([a-zA-Z0-9\s.+_-]{2,32})$"""
    )
    private val openAppSuffixRegex = Regex(
        """(?i)^([a-zA-Z0-9\s.+_-]{2,32})\s+(?:kholo|khol\s*do|open\s*karo|launch\s*karo|chalu\s*karo)$"""
    )

    private val tapRegex = Regex(
        """(?i)^(?:tap|touch|click)\s*\(?\s*(\d{1,4}(?:\.\d+)?)\s*[,;\s]\s*(\d{1,4}(?:\.\d+)?)\s*\)?$"""
    )
    private val swipeRegex = Regex(
        """(?i)^(?:swipe\s+(up|down|left|right)|(up|down|left|right|upar|neeche|niche|baaye|daaye|left|right)\s+swipe(?:\s+karo)?)$"""
    )

    private val directiveTagRegex = Regex(
        """\[\[(YOUTUBE|OPEN_APP|TAP|SWIPE):([^\]]+)]]"""
    )

    fun parseUserCommand(input: String): ParsedCommand? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null

        if (openYtRegex.matches(trimmed)) {
            return ParsedCommand.YouTube(query = "", isDirectOpenOnly = true)
        }

        ytParRegex.find(trimmed)?.let { match ->
            val song = match.groupValues[1].trim()
            if (song.isNotBlank()) return ParsedCommand.YouTube(query = song)
        }

        ytPostRegex.find(trimmed)?.let { match ->
            val song = match.groupValues[1].trim()
            if (song.isNotBlank()) return ParsedCommand.YouTube(query = song)
        }

        playOnYtRegex.find(trimmed)?.let { match ->
            val song = match.groupValues[1].trim()
            if (song.isNotBlank()) return ParsedCommand.YouTube(query = song)
        }

        tapRegex.find(trimmed)?.let { match ->
            val x = match.groupValues[1].toFloatOrNull()
            val y = match.groupValues[2].toFloatOrNull()
            if (x != null && y != null) return ParsedCommand.Tap(x, y)
        }

        swipeRegex.find(trimmed)?.let { match ->
            val rawDir = (match.groupValues[1].ifBlank { match.groupValues[2] }).lowercase()
            val dir = when (rawDir) {
                "up", "upar" -> SwipeDirection.UP
                "down", "neeche", "niche" -> SwipeDirection.DOWN
                "left", "baaye" -> SwipeDirection.LEFT
                "right", "daaye" -> SwipeDirection.RIGHT
                else -> null
            }
            if (dir != null) return ParsedCommand.Swipe(dir)
        }

        openAppPrefixRegex.find(trimmed)?.let { match ->
            val app = match.groupValues[1].trim()
            if (app.equals("youtube", ignoreCase = true)) {
                return ParsedCommand.YouTube(query = "", isDirectOpenOnly = true)
            }
            if (app.isNotBlank()) return ParsedCommand.OpenApp(app)
        }

        openAppSuffixRegex.find(trimmed)?.let { match ->
            val app = match.groupValues[1].trim()
            if (app.equals("youtube", ignoreCase = true)) {
                return ParsedCommand.YouTube(query = "", isDirectOpenOnly = true)
            }
            if (app.isNotBlank()) return ParsedCommand.OpenApp(app)
        }

        return null
    }

    fun extractDirectives(rawResponse: String): ExtractedDirectives {
        val found = mutableListOf<ParsedCommand>()
        directiveTagRegex.findAll(rawResponse).forEach { match ->
            val type = match.groupValues[1].uppercase()
            val payload = match.groupValues[2].trim()
            when (type) {
                "YOUTUBE" -> found.add(ParsedCommand.YouTube(query = payload, isDirectOpenOnly = payload.isBlank()))
                "OPEN_APP" -> found.add(ParsedCommand.OpenApp(appName = payload))
                "TAP" -> {
                    val coords = payload.split(",", " ").mapNotNull { it.trim().toFloatOrNull() }
                    if (coords.size >= 2) {
                        found.add(ParsedCommand.Tap(coords[0], coords[1]))
                    }
                }
                "SWIPE" -> {
                    val dir = SwipeDirection.entries.find { it.label.equals(payload, ignoreCase = true) }
                    if (dir != null) found.add(ParsedCommand.Swipe(dir))
                }
            }
        }
        val clean = rawResponse.replace(directiveTagRegex, "").trim()
        return ExtractedDirectives(cleanText = clean, commands = found)
    }

    fun buildYouTubeUrl(query: String): String {
        if (query.isBlank()) return "https://www.youtube.com"
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        return "https://www.youtube.com/results?search_query=$encoded"
    }
}
