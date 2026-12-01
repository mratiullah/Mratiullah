package com.example

import com.example.domain.CommandRouter
import com.example.domain.MessageContentParser
import com.example.domain.MessageSegment
import com.example.domain.ParsedCommand
import com.example.domain.SwipeDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandRouterTest {

    @Test
    fun parses_hinglish_youtube_command() {
        val cmd = CommandRouter.parseUserCommand("YouTube par Kesariya chalao")
        assertTrue(cmd is ParsedCommand.YouTube)
        assertEquals("Kesariya", (cmd as ParsedCommand.YouTube).query)
    }

    @Test
    fun parses_english_youtube_command_and_open_youtube() {
        val play = CommandRouter.parseUserCommand("play Tum Hi Ho on YouTube")
        assertEquals(ParsedCommand.YouTube("Tum Hi Ho", false), play)

        val open = CommandRouter.parseUserCommand("open YouTube")
        assertEquals(ParsedCommand.YouTube("", true), open)
    }

    @Test
    fun parses_app_launch_and_touch_commands() {
        assertEquals(
            ParsedCommand.OpenApp("WhatsApp"),
            CommandRouter.parseUserCommand("open WhatsApp")
        )
        assertEquals(
            ParsedCommand.OpenApp("Free Fire"),
            CommandRouter.parseUserCommand("Free Fire kholo")
        )
        assertEquals(
            ParsedCommand.Tap(540f, 1200f),
            CommandRouter.parseUserCommand("tap 540, 1200")
        )
        assertEquals(
            ParsedCommand.Swipe(SwipeDirection.UP),
            CommandRouter.parseUserCommand("swipe up")
        )
    }

    @Test
    fun extracts_gemini_directives_and_code_blocks() {
        val raw = """
            Ye lo jaan, tumhara Python script:
            ```python
            print("Hello Yesmin")
            ```
            [[YOUTUBE:Arijit Singh]]
        """.trimIndent()

        val extracted = CommandRouter.extractDirectives(raw)
        assertEquals(1, extracted.commands.size)
        assertEquals(ParsedCommand.YouTube("Arijit Singh", false), extracted.commands.first())

        val segments = MessageContentParser.parse(extracted.cleanText)
        assertEquals(2, segments.size)
        assertTrue(segments[1] is MessageSegment.CodeBlock)
        assertEquals("python", (segments[1] as MessageSegment.CodeBlock).language)
    }
}
