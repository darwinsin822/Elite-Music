package com.mochyy.mochymusic.viewmodels

import android.content.ContentResolver
import android.net.Uri
import com.mochyy.mochymusic.db.entities.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal data class LocalCopies(val songs: List<Song>, val skipped: Int)

// Only inspect local media on request. Files with a unique known size need no full read.
internal suspend fun findLocalCopies(resolver: ContentResolver, songs: List<Song>) = withContext(Dispatchers.IO) {
    val byUri = songs.mapNotNull { song -> song.song.localUri?.let { Uri.parse(it) to song } }.toMap()
    val (copies, skipped) = identicalFiles(
        files = byUri.keys,
        length = { uri -> resolver.openAssetFileDescriptor(uri, "r")?.use { it.length } },
        open = { uri -> resolver.openInputStream(uri) },
        checkActive = { ensureActive() },
    )
    LocalCopies(copies.map(byUri::getValue), skipped + songs.count { it.song.localUri == null })
}
