package io.github.information89.solstice.places

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.zip.CRC32

/** The ids in the saved places file, known to this version or not. */
internal data class StoredPlaces(val ids: Set<String>, val selected: String) {
    // Tells damage inside an id from a list that was saved that way.
    fun checksum(format: Int? = null) = CRC32()
        .also { it.update((listOfNotNull(format?.toString()) + ids.sorted() + selected).joinToString("\n").toByteArray()) }
        .value
}

// Far more than any real list, so a broken file is never read whole.
private const val MAX_BYTES = 64 * 1024

/** The second copy: the checksum, the selected id, then every saved id, a line each. A missing or broken one is null. */
internal fun File.readPlaces(): StoredPlaces? = try {
    val text = if (isFile && length() <= MAX_BYTES) readText() else ""
    val lines = text.removeSuffix("\n").split("\n")
    if (!text.endsWith("\n") || lines.size < 2 || lines.any { it.isBlank() }) null
    else StoredPlaces(lines.drop(2).toSet(), lines[1])
        .takeIf { it.selected in it.ids && lines[0] == it.checksum().toString() }
} catch (_: IOException) {
    null
}

/** Replaces the copy in one step, so it's never half written. A copy that can't be written is left as it was. */
internal fun File.writePlaces(places: StoredPlaces) {
    if (readPlaces() == places) return
    try {
        val next = File(parentFile, "$name.tmp")
        FileOutputStream(next).use {
            val lines = listOf(places.checksum().toString(), places.selected) + places.ids
            it.write(lines.joinToString("") { line -> "$line\n" }.toByteArray())
            it.fd.sync()
        }
        next.renameTo(this)
    } catch (_: IOException) {
        // The main file has already been saved, so there is nothing to tell anyone.
    }
}
