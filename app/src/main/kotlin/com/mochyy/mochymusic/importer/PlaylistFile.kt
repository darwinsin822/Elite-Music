package com.mochyy.mochymusic.importer

import com.mochyy.mochymusic.utils.youtubeIdOrNull
import java.net.URI

internal fun playlistVideoId(url: String?): String? {
    if (url.isNullOrBlank()) return null
    val uri = runCatching { URI(url) }.getOrNull() ?: return null
    if (uri.scheme != "https" && uri.scheme != "http") return null
    val path = uri.path.orEmpty().trim('/')
    val id = when (uri.host?.lowercase()) {
        "youtu.be" -> path
        "youtube.com", "www.youtube.com", "music.youtube.com", "m.youtube.com" -> when {
            path == "watch" -> uri.rawQuery?.split('&')?.firstOrNull { it.startsWith("v=") }?.drop(2)
            path.startsWith("shorts/") -> path.removePrefix("shorts/")
            else -> null
        }
        else -> null
    }
    return youtubeIdOrNull(id)
}

/** Parse display metadata only. Never open paths or stream URLs embedded in a playlist. */
internal fun parseM3u(lines: Sequence<String>, fallbackName: String): ParsedImport {
    val songs = mutableListOf<ImportedTrack>()
    var name = fallbackName
    var info: String? = null
    for (raw in lines) {
        val line = raw.removePrefix("\uFEFF").trim()
        when {
            line.isEmpty() -> continue
            line.startsWith("#EXT-X-") -> return ParsedImport(emptyList(), emptyMap()) // HLS, not a song list
            line.startsWith("#PLAYLIST:") -> name = line.substringAfter(':').trim().ifBlank { fallbackName }
            line.startsWith("#EXTINF:") -> info = line.substringAfter(':')
            line.startsWith('#') -> continue
            else -> {
                val description = info?.substringAfter(',', "")?.trim().orEmpty()
                val duration = info?.substringBefore(',')?.trim()?.toLongOrNull()?.takeIf { it in 1..604800 }
                info = null
                val id = playlistVideoId(line)
                val label = description.ifBlank {
                    if (line.contains("://")) "" else line.substringAfterLast('/').substringAfterLast('\\').substringBeforeLast('.')
                }
                val artist = label.substringBefore(" - ", "").trim()
                val title = label.substringAfter(" - ").trim().ifBlank { id.orEmpty() }
                if (title.isEmpty() || (artist.isEmpty() && id == null)) continue
                songs.add(ImportedTrack(title, artist, album = null, durationMs = duration?.times(1000), videoId = id))
            }
        }
    }
    return ParsedImport(emptyList(), if (songs.isEmpty()) emptyMap() else mapOf(name to songs))
}
