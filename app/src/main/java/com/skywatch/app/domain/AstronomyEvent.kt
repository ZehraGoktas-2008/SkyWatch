package com.skywatch.app.domain

import java.time.Instant
import java.time.LocalDate

enum class EventCategory(val label: String) {
    METEOR("Göktaşı yağmurları"), SOLAR_ECLIPSE("Güneş tutulmaları"), LUNAR_ECLIPSE("Ay tutulmaları"),
    CONJUNCTION("Kavuşumlar"), OPPOSITION("Karşı konumlar"), MOON("Ay evreleri"), OTHER("Diğer gök olayları")
}

/** An event is displayable as verified only when it carries an attributable source. */
data class AstronomyEvent(
    val id: String,
    val title: String,
    val category: EventCategory,
    val startsAt: Instant,
    val endsAt: Instant?,
    val peakDate: LocalDate?,
    val peakAt: Instant?,
    val description: String,
    val scientificExplanation: String,
    val visibility: String,
    val observationRecommendations: String,
    val dataSource: String,
    val sourceUrl: String,
    val lastUpdated: Instant,
)
