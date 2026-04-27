package com.elysium369.payasaarco.core.media

import java.util.regex.Pattern

data class LyricLine(val timestamp: Long, val text: String)

object LrcParser {
    private val TIME_PATTERN = Pattern.compile("\\[(\\d+):(\\d+)\\.(\\d+)\\]")

    fun parse(lrcContent: String): List<LyricLine> {
        val lines = mutableListOf<LyricLine>()
        lrcContent.lines().forEach { line ->
            val matcher = TIME_PATTERN.matcher(line)
            if (matcher.find()) {
                val minutes = matcher.group(1)?.toLong() ?: 0L
                val seconds = matcher.group(2)?.toLong() ?: 0L
                val milliseconds = matcher.group(3)?.toLong() ?: 0L
                
                val timestamp = (minutes * 60 * 1000) + (seconds * 1000) + (milliseconds * 10)
                val text = line.replace(TIME_PATTERN.toRegex(), "").trim()
                
                if (text.isNotEmpty()) {
                    lines.add(LyricLine(timestamp, text))
                }
            }
        }
        return lines.sortedBy { it.timestamp }
    }
}
