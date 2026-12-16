package com.skywatch.app.data

import com.skywatch.app.domain.AstronomyEvent
import com.skywatch.app.domain.EventCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.LocalDate
import java.time.Month
import java.time.ZoneOffset

interface AstronomyEventRepository {
    fun observeEvents(): Flow<List<AstronomyEvent>>
    suspend fun findEvent(id: String): AstronomyEvent?
    suspend fun refresh(): Result<Int>
}

/** NASA's published eclipse catalogs and the IMO's current HTML meteor calendar. */
class OfficialAstronomyEventRepository(
    private val dao: AstronomyEventDao,
    private val now: () -> Instant = Instant::now,
    private val fetch: suspend (String) -> String = ::downloadText,
) : AstronomyEventRepository {
    override fun observeEvents(): Flow<List<AstronomyEvent>> = dao.observeAll().map { rows -> rows.map(AstronomyEventEntity::toDomain) }
    override suspend fun findEvent(id: String): AstronomyEvent? = dao.find(id)?.toDomain()

    override suspend fun refresh(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val updatedAt = now()
            val events = mutableListOf<AstronomyEvent>()
            val year = LocalDate.ofInstant(updatedAt, ZoneOffset.UTC).year
            for (catalogYear in year..year + 2) {
                val url = "https://eclipse.gsfc.nasa.gov/OH/OH$catalogYear.html"
                try { events += parseNasaEclipses(fetch(url), url, updatedAt) }
                catch (cancelled: CancellationException) { throw cancelled }
                catch (_: Exception) { /* Continue with other official sources and cached rows. */ }
            }
            val imoUrl = "https://www.imo.net/calendar/"
            try { events += parseImoMeteorCalendar(fetch(imoUrl), imoUrl, updatedAt, LocalDate.ofInstant(updatedAt, ZoneOffset.UTC)) }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { /* The source may be temporarily unavailable. */ }
            require(events.isNotEmpty()) { "Resmî kaynaklardan etkinlik alınamadı." }
            dao.upsertAll(events.distinctBy { it.id }.map(AstronomyEventEntity::from))
            dao.deleteOlderThan(updatedAt.minusSeconds(60L * 60 * 24 * 400).toEpochMilli())
            events.size
        }
    }
}

internal fun parseNasaEclipses(html: String, sourceUrl: String, updatedAt: Instant): List<AstronomyEvent> {
    val pattern = Regex("(?is)(\\d{4})\\s+([A-Z][a-z]{2})\\s+(\\d{1,2}):\\s*((?:(?:Annular|Total|Partial|Hybrid)\\s+)?(?:Solar|Lunar) Eclipse)")
    return pattern.findAll(html).mapNotNull { match ->
        val date = runCatching { LocalDate.of(match.groupValues[1].toInt(), Month.from(java.time.format.DateTimeFormatter.ofPattern("MMM", java.util.Locale.US).parse(match.groupValues[2])), match.groupValues[3].toInt()) }.getOrNull() ?: return@mapNotNull null
        val title = match.groupValues[4].replace(Regex("\\s+"), " ").trim()
        val category = if (title.endsWith("Solar Eclipse")) EventCategory.SOLAR_ECLIPSE else EventCategory.LUNAR_ECLIPSE
        val time = date.atStartOfDay().toInstant(ZoneOffset.UTC)
        AstronomyEvent("nasa-eclipse-${date}-$category", title, category, time, time, date, null,
            "NASA eclipse catalog entry dated ${date} (Universal Time). Local circumstances depend on the observer's location.",
            "NASA attributes this prediction to the Five Millennium Canon of Solar Eclipses or Lunar Eclipses (Espenak and Meeus).",
            "Global catalog event. This catalog summary does not establish whether the eclipse is visible from your location.",
            "Check the NASA event page for path and local circumstances before planning an observation. Never look at the Sun without certified solar viewing protection.",
            "NASA GSFC eclipse catalog", sourceUrl, updatedAt)
    }.toList()
}

internal fun parseImoMeteorCalendar(html: String, sourceUrl: String, updatedAt: Instant, today: LocalDate): List<AstronomyEvent> {
    val plain = html.replace(Regex("(?i)<br\\s*/?>|</h[1-6]>|</p>|</li>|</div>|</section>"), "\n")
        .replace(Regex("<[^>]*>"), "\n")
        .replace("&nbsp;", " ").replace("&#8211;", "–").replace("&#8217;", "’").replace("&amp;", "&")
    val lines = plain.lines().map { it.trim().replace(Regex("\\s+"), " ") }.filter { it.isNotBlank() }
    val months = mapOf("Jan" to 1, "Feb" to 2, "Mar" to 3, "Apr" to 4, "May" to 5, "Jun" to 6, "Jul" to 7, "Aug" to 8, "Sep" to 9, "Oct" to 10, "Nov" to 11, "Dec" to 12)
    val monthNames = months + mapOf("January" to 1, "February" to 2, "March" to 3, "April" to 4, "June" to 6, "July" to 7, "August" to 8, "September" to 9, "October" to 10, "November" to 11, "December" to 12)
    val peakLine = Regex("(?i)^PEAK NIGHT$")
    val peakDate = Regex("(?i)^(\\d{1,2})\\s*[–-]\\s*(\\d{1,2})\\s*(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)$")
    val output = mutableListOf<AstronomyEvent>()
    lines.forEachIndexed { index, line ->
        if (!peakLine.matches(line)) return@forEachIndexed
        val dateLineIndex = (index + 1 until minOf(index + 5, lines.size)).firstOrNull { peakDate.matches(lines[it]) } ?: return@forEachIndexed
        val dateMatch = peakDate.matchEntire(lines[dateLineIndex]) ?: return@forEachIndexed
        val titleLine = lines.drop(dateLineIndex + 1).firstOrNull { it != "Currently Active" && !it.startsWith("Active through", ignoreCase = true) } ?: return@forEachIndexed
        val title = titleLine.removePrefix("#").trim().takeIf { it.matches(Regex("[A-Z][A-Za-z]+(?: [A-Z][A-Za-z]+){0,2}")) } ?: return@forEachIndexed
        val month = months[dateMatch.groupValues[3].replaceFirstChar(Char::uppercase)] ?: return@forEachIndexed
        val peakDay = dateMatch.groupValues[1].toInt()
        var year = today.year
        if (month < today.monthValue && today.monthValue - month > 2) year++
        val date = runCatching { LocalDate.of(year, month, peakDay) }.getOrNull() ?: return@forEachIndexed
        val endDate = runCatching { LocalDate.of(year, month, dateMatch.groupValues[2].toInt()) }.getOrNull() ?: date
        val nextPeak = (index + 1 until lines.size).firstOrNull { peakLine.matches(lines[it] ) } ?: lines.size
        val block = lines.subList(index, nextPeak).joinToString(" ")
        val monthsPattern = "January|February|March|April|May|June|July|August|September|October|November|December|Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec"
        val activePattern = Regex("(?i)Active through\\s+(\\d{1,2})\\s*($monthsPattern)\\s*[–-]\\s*(\\d{1,2})\\s*($monthsPattern)\\s*(\\d{4})")
        val active = activePattern.find(block)
        val starts = active?.let { LocalDate.of(it.groupValues[5].toInt(), monthNames.entries.first { entry -> entry.key.equals(it.groupValues[2], true) }.value, it.groupValues[1].toInt()) } ?: date
        val ends = active?.let { LocalDate.of(it.groupValues[5].toInt(), monthNames.entries.first { entry -> entry.key.equals(it.groupValues[4], true) }.value, it.groupValues[3].toInt()) } ?: endDate
        val start = starts.atStartOfDay().toInstant(ZoneOffset.UTC)
        val end = ends.atTime(23, 59).toInstant(ZoneOffset.UTC)
        output += AstronomyEvent("imo-shower-${title.lowercase().replace(' ', '-')}-${date.year}", title, EventCategory.METEOR, start, end, date, null,
            "IMO annual meteor shower calendar: active ${starts}–${ends}; peak night ${date}–${endDate}. Published peak dates are approximate observing windows.",
            "Meteor shower calendar compiled by the International Meteor Organization using its Visual Meteor Database and cited research.",
            "Meteor visibility varies by radiant altitude, darkness, moonlight, weather, and observer location; no local prediction is included here.",
            "Observe from a dark site, allow your eyes time to adapt, and check local weather and moonrise. The IMO calendar provides further shower-specific guidance.",
            "International Meteor Organization", sourceUrl, updatedAt)
    }
    return output
}

private suspend fun downloadText(address: String): String = withContext(Dispatchers.IO) {
    val connection = URL(address).openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = 12_000
        connection.readTimeout = 12_000
        connection.setRequestProperty("User-Agent", "SkyWatch/1.0 (astronomy event calendar)")
        connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    } finally { connection.disconnect() }
}
