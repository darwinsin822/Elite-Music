package com.mochyy.mochymusic.viewmodels

import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest

private inline fun <T> readable(block: () -> T?): T? = try {
    block()
} catch (_: IOException) {
    null
} catch (_: SecurityException) {
    null
} catch (_: IllegalArgumentException) {
    null
}

internal fun <T> identicalFiles(
    files: Set<T>,
    length: (T) -> Long?,
    open: (T) -> InputStream?,
    checkActive: () -> Unit,
): Pair<List<T>, Int> {
    val sizes = files.groupBy { file ->
        checkActive()
        readable { length(file) }
    }
    val groups = linkedMapOf<List<Byte>, MutableList<T>>()
    val buffer = ByteArray(64 * 1024)
    val digest = MessageDigest.getInstance("SHA-256")
    var skipped = 0
    for ((size, bucket) in sizes) {
        if (size == null || size == 0L) {
            skipped += bucket.size
            continue
        }
        // Providers can report UNKNOWN_LENGTH (-1) even for a copy of a known-size file.
        if (size > 0 && bucket.size == 1 && -1L !in sizes) continue
        for (file in bucket) {
            checkActive()
            digest.reset()
            val hash = readable {
                open(file)?.use { input ->
                    var total = 0L
                    while (true) {
                        checkActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        digest.update(buffer, 0, count)
                        total += count
                    }
                    if (total > 0 && (size < 0 || total == size)) digest.digest().toList() else null
                }
            }
            if (hash == null) skipped++ else groups.getOrPut(hash) { mutableListOf() }.add(file)
        }
    }
    return groups.values.filter { it.size > 1 }.flatten() to skipped
}
