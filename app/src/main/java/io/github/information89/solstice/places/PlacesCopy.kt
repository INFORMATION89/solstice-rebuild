package io.github.information89.solstice.places

import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/** The ids in the saved places file, known to this version or not. */
internal data class StoredPlaces(val ids: Set<String>, val selected: String)

// Far more than any real list, so a broken file is never read whole.
private const val MAX_BYTES = 64 * 1024

/** The second copy: the selected id, then every saved id, a line each. A missing or broken one is null. */
internal fun File.readPlaces(): StoredPlaces? = try {
    val text = if (isFile && length() <= MAX_BYTES) readText() else ""
    val lines = text.removeSuffix("\n").split("\n")
    if (!text.endsWith("\n") || lines.any { it.isBlank() }) null
    else StoredPlaces(lines.drop(1).toSet(), lines.first()).takeIf { it.selected in it.ids }
} catch (_: IOException) {
    null
}

/** Replaces the copy in one step, so it's never half written. A copy that can't be written is left as it was. */
internal fun File.writePlaces(places: StoredPlaces) {
    if (readPlaces() == places) return
    try {
        val next = File(parentFile, "$name.tmp")
        FileOutputStream(next).use {
            it.write((listOf(places.selected) + places.ids).joinToString("") { id -> "$id\n" }.toByteArray())
            it.fd.sync()
        }
        next.renameTo(this)
    } catch (_: IOException) {
        // The main file has already been saved, so there is nothing to tell anyone.
    }
}
