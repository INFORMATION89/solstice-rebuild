package io.github.information89.solstice.places

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.zip.CRC32

/** The ids in the saved places file, known to this version or not. */
internal data class StoredPlaces(
    val ids: Set<String>,
    val selected: String,
    /** The short ids in the order the person picked. Null when [ids] are in no order that means anything. */
    val order: List<String>? = null,
) {
    // Tells damage inside an id from a list that was saved that way. It says nothing about the order.
    fun checksum(format: Int? = null) = checksumOf(listOfNotNull(format?.toString()) + ids.sorted() + selected)
}

internal fun checksumOf(lines: List<String>) =
    CRC32().also { it.update(lines.joinToString("\n").toByteArray()) }.value

// Far more than any real list, so a broken file is never read whole.
private const val MAX_BYTES = 64 * 1024

/**
 * The second copy: the checksum, the selected id, then every saved id in order, a line each. A missing or broken
 * one is null. The first saved id comes again at the end, which says that the order is the person's: older versions
 * wrote the ids in no particular order and none twice, and they read a repeated one as the same place.
 */
internal fun File.readPlaces(): StoredPlaces? = try {
    val text = if (isFile && length() <= MAX_BYTES) readText() else ""
    val lines = text.removeSuffix("\n").split("\n")
    if (!text.endsWith("\n") || lines.size < 2 || lines.any { it.isBlank() }) null
    else {
        val ids = lines.drop(2)
        val ordered = ids.size > 1 && ids.first() == ids.last()
        StoredPlaces(ids.toSet(), lines[1], if (ordered) ids.map(::shortId).distinct() else null)
            .takeIf { it.selected in it.ids && lines[0] == it.checksum().toString() }
    }
} catch (_: IOException) {
    null
}

/**
 * Replaces the copy in one step, so it's never half written. A copy that can't be written is left as it was.
 * The ids of [places] have to be in order already.
 */
internal fun File.writePlaces(places: StoredPlaces) {
    if (readPlaces() == places) return
    try {
        val next = File(parentFile, "$name.tmp")
        FileOutputStream(next).use {
            val lines = listOf(places.checksum().toString(), places.selected) + places.ids + places.ids.first()
            it.write(lines.joinToString("") { line -> "$line\n" }.toByteArray())
            it.fd.sync()
        }
        next.renameTo(this)
    } catch (_: IOException) {
        // The main file has already been saved, so there is nothing to tell anyone.
    }
}
