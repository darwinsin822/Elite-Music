package com.mochyy.mochymusic.songedit

import java.util.Locale

private val initialTimes = Regex("""^(?:\[\d+:\d{2}(?:[.:]\d{1,3})?])+""")

internal fun timeLyricLine(text: String, cursor: Int, positionMs: Long): Pair<String, Int> {
    val offset = cursor.coerceIn(0, text.length)
    val start = text.lastIndexOf('\n', offset - 1) + 1
    val end = text.indexOf('\n', offset).let { if (it < 0) text.length else it }
    val line = text.substring(start, end).replaceFirst(initialTimes, "")
    if (line.isBlank()) return text to (end + 1).coerceAtMost(text.length)
    val ms = positionMs.coerceAtLeast(0)
    val stamp = String.format(Locale.ROOT, "[%02d:%02d.%03d]", ms / 60000, ms / 1000 % 60, ms % 1000)
    val result = text.replaceRange(start, end, stamp + line)
    return result to (start + stamp.length + line.length + 1).coerceAtMost(result.length)
}
