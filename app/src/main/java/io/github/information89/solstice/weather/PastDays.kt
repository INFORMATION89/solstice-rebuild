package io.github.information89.solstice.weather

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeParseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

val Context.pastData by preferencesDataStore(
    name = "past_days",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

private const val DAYS_KEPT = 30L

/** A line per day: date, high, low, feels-like high, feels-like low. Unknown values are empty. */
internal fun encodeDays(days: List<Day>) = days.joinToString("\n") {
    listOf(it.date, it.highC, it.lowC, it.apparentHighC, it.apparentLowC).joinToString(",") { value -> value?.toString().orEmpty() }
}

/** Damaged lines are left out. */
internal fun decodeDays(text: String): List<Day> = text.lineSequence().mapNotNull { line ->
    val parts = line.split(",")
    if (parts.size != 5) return@mapNotNull null
    val date = try { LocalDate.parse(parts[0]) } catch (_: DateTimeParseException) { return@mapNotNull null }
    val values = parts.drop(1).map { part ->
        if (part.isEmpty()) null else part.toDoubleOrNull()?.takeIf { it.isFinite() } ?: return@mapNotNull null
    }
    Day(date, values[0], values[1], condition = null, apparentHighC = values[2], apparentLowC = values[3])
}.toList()

/** The last month and today, with [record] in place of what was kept for its date. */
internal fun keepDays(kept: List<Day>, record: Day?, today: LocalDate): List<Day> =
    (kept.filter { it.date != record?.date } + listOfNotNull(record))
        .filter { it.date >= today.minusDays(DAYS_KEPT) && it.date <= today }
        .associateBy { it.date }.values.sortedBy { it.date }

// Place ids have no colon, so no day list is under a key that starts like this.
private const val FETCHED = "fetched_at:"

private fun successKey(placeId: String) = longPreferencesKey("$FETCHED$placeId")

/** Drops what is older than the days kept, for every place, and whatever can't be read. */
private fun prune(prefs: MutablePreferences, today: LocalDate) {
    val oldest = today.minusDays(DAYS_KEPT)
    // Each place has its own time zone, so another one can be up to two dates ahead.
    val newest = today.plusDays(2)
    fun kept(date: LocalDate) = date >= oldest && date <= newest
    prefs.asMap().toMap().forEach { (key, value) ->
        if (key.name.startsWith(FETCHED)) {
            val date = (value as? Long)?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
            if (date == null || !kept(date)) prefs.remove(key)
        } else {
            val days = decodeDays(value as? String ?: "").filter { kept(it.date) }
            if (days.isEmpty()) prefs.remove(key) else prefs[stringPreferencesKey(key.name)] = encodeDays(days)
        }
    }
}

/** What each place's days were like, to compare today with, and when it was last fetched. */
class PastDays(private val data: DataStore<Preferences>) {
    /** When the place's forecast last came through. Null when unknown. */
    suspend fun lastSuccess(placeId: String): Instant? = try {
        (data.data.first().asMap()[successKey(placeId)] as? Long)?.let(Instant::ofEpochMilli)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }

    /** The kept days, after saving [record] and [fetched] when given. A failure never holds back the forecast. */
    suspend fun days(placeId: String, today: LocalDate, record: Day?, fetched: Instant? = null): List<Day> {
        val key = stringPreferencesKey(placeId)
        // Even valid protobuf can contain a value of another type.
        fun read(prefs: Preferences) = decodeDays(prefs.asMap()[key] as? String ?: "")
        var kept = emptyList<Day>()
        try {
            kept = keepDays(read(data.data.first()), record = null, today)
            if (record != null || fetched != null) {
                data.edit { prefs ->
                    if (record != null) prefs[key] = encodeDays(keepDays(read(prefs), record, today))
                    if (fetched != null) prefs[successKey(placeId)] = fetched.toEpochMilli()
                    prune(prefs, today)
                }
                if (record != null) kept = keepDays(kept, record, today)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
        }
        return kept
    }
}
