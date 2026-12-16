package com.skywatch.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.skywatch.app.domain.AstronomyEvent
import com.skywatch.app.domain.EventCategory
import java.time.Instant
import java.time.LocalDate

@Entity(tableName = "astronomy_events")
data class AstronomyEventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val startsAt: Long,
    val endsAt: Long?,
    val peakDate: Int?,
    val peakAt: Long?,
    val description: String,
    val scientificExplanation: String,
    val visibility: String,
    val observationRecommendations: String,
    val dataSource: String,
    val sourceUrl: String,
    val lastUpdated: Long,
) {
    fun toDomain() = AstronomyEvent(id, title, EventCategory.valueOf(category), Instant.ofEpochMilli(startsAt), endsAt?.let(Instant::ofEpochMilli), peakDate?.let { LocalDate.ofEpochDay(it.toLong()) }, peakAt?.let(Instant::ofEpochMilli), description, scientificExplanation, visibility, observationRecommendations, dataSource, sourceUrl, Instant.ofEpochMilli(lastUpdated))
    companion object {
        fun from(event: AstronomyEvent) = AstronomyEventEntity(event.id, event.title, event.category.name, event.startsAt.toEpochMilli(), event.endsAt?.toEpochMilli(), event.peakDate?.toEpochDay()?.toInt(), event.peakAt?.toEpochMilli(), event.description, event.scientificExplanation, event.visibility, event.observationRecommendations, event.dataSource, event.sourceUrl, event.lastUpdated.toEpochMilli())
    }
}

@Entity(tableName = "observation_entries")
data class ObservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val observedAt: Long,
    val location: String,
    val latitude: Double?,
    val longitude: Double?,
    val title: String,
    val notes: String,
    val photoUris: String,
)
