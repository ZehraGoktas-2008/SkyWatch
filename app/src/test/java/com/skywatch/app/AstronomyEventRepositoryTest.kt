package com.skywatch.app

import com.skywatch.app.data.*
import com.skywatch.app.domain.EventCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class AstronomyEventRepositoryTest {
    private val updated = Instant.parse("2026-11-04T12:00:00Z")

    @Test fun nasaCatalogParserKeepsPublishedEclipseDatesAndAttribution() {
        val html = "<a>2027 Aug 02: Total Solar Eclipse</a><a>2027 Aug 17: Partial Lunar Eclipse</a>"
        val events = parseNasaEclipses(html, "https://eclipse.gsfc.nasa.gov/OH/OH2027.html", updated)
        assertEquals(2, events.size)
        assertEquals(EventCategory.SOLAR_ECLIPSE, events.first().category)
        assertEquals(LocalDate.parse("2027-08-02"), events.first().startsAt.atZone(java.time.ZoneOffset.UTC).toLocalDate())
        assertTrue(events.all { it.dataSource == "NASA GSFC eclipse catalog" && it.sourceUrl.startsWith("https://") })
    }

    @Test fun imoParserConvertsPublishedPeakNightAndDoesNotInventOtherEvents() {
        val html = "<h3>PEAK NIGHT</h3><p>21–22 Oct</p><h2>Orionids</h2><p>Active through 2 October – 7 November 2026</p>"
        val events = parseImoMeteorCalendar(html, "https://www.imo.net/calendar/", updated, LocalDate.parse("2026-11-04"))
        assertEquals(1, events.size)
        assertEquals("Orionids", events.single().title)
        assertEquals(EventCategory.METEOR, events.single().category)
        assertEquals(LocalDate.parse("2026-10-21"), events.single().peakDate)
        assertEquals(LocalDate.parse("2026-10-02"), events.single().startsAt.atZone(java.time.ZoneOffset.UTC).toLocalDate())
        assertTrue(events.single().dataSource.contains("International Meteor Organization"))
    }

    @Test fun repositoryCachesOnlyEventsReturnedByOfficialSources() = runBlocking {
        val dao = MemoryEventDao()
        val repository = OfficialAstronomyEventRepository(dao, { updated }) { url ->
            when {
                url.endsWith("OH2026.html") -> "<a>2026 Aug 12: Total Solar Eclipse</a>"
                url.endsWith("OH2027.html") || url.endsWith("OH2028.html") -> ""
                else -> "<h3>PEAK NIGHT</h3><p>13–14 Dec</p><h2>Geminids</h2>"
            }
        }
        val result = repository.refresh()
        assertTrue(result.isSuccess)
        assertEquals(2, dao.rows.size)
        assertTrue(dao.rows.all { it.sourceUrl.startsWith("https://") && !it.id.startsWith("demo-") })
    }

    private class MemoryEventDao : AstronomyEventDao {
        val rows = mutableListOf<AstronomyEventEntity>()
        override fun observeAll(): Flow<List<AstronomyEventEntity>> = flowOf(rows)
        override suspend fun find(id: String) = rows.firstOrNull { it.id == id }
        override suspend fun upsertAll(events: List<AstronomyEventEntity>) { events.forEach { incoming -> rows.removeAll { it.id == incoming.id }; rows += incoming } }
        override suspend fun deleteOlderThan(timestamp: Long) { rows.removeAll { it.lastUpdated < timestamp } }
    }
}
