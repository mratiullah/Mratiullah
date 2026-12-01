package com.example.domain

sealed interface MessageSegment {
    data class Text(val content: String) : MessageSegment
    data class CodeBlock(val language: String, val code: String) : MessageSegment
}

object MessageContentParser {

    private val codeFenceRegex = Regex("```([a-zA-Z0-9_+#.-]*)[ \\t]*\\r?\\n([\\s\\S]*?)```")

    fun parse(rawText: String): List<MessageSegment> {
        val segments = mutableListOf<MessageSegment>()
        var lastIndex = 0

        codeFenceRegex.findAll(rawText).forEach { match ->
            if (match.range.first > lastIndex) {
                val textBefore = rawText.substring(lastIndex, match.range.first).trim()
                if (textBefore.isNotEmpty()) {
                    segments.add(MessageSegment.Text(textBefore))
                }
            }
            val lang = match.groupValues[1].trim().ifBlank { "code" }
            val code = match.groupValues[2].trimEnd()
            segments.add(MessageSegment.CodeBlock(language = lang, code = code))
            lastIndex = match.range.last + 1
        }

        if (lastIndex < rawText.length) {
            val remaining = rawText.substring(lastIndex).trim()
            if (remaining.isNotEmpty()) {
                segments.add(MessageSegment.Text(remaining))
            }
        }

        if (segments.isEmpty() && rawText.isNotBlank()) {
            segments.add(MessageSegment.Text(rawText))
        }
        return segments
    }

    fun stripMarkdownForSpeech(rawText: String): String {
        return rawText
            .replace(codeFenceRegex, " I have written a code snippet for you on screen. ")
            .replace(Regex("""`([^`]+)`"""), "$1")
            .replace(Regex("""\*\*([^*]+)\*\*"""), "$1")
            .replace(Regex("""\*([^*]+)\*"""), "$1")
            .replace(Regex("""#{1,6}\s*"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }
}
