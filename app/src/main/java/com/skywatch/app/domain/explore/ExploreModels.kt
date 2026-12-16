package com.skywatch.app.domain.explore

enum class ExploreCategory(val label: String, val description: String) {
    SOLAR_SYSTEM("Güneş Sistemi", "Güneş, gezegenler ve cüce gezegenler"),
    CONSTELLATIONS("Takımyıldızlar", "Gökyüzünün tanınan yıldız desenleri"),
    STARS("Yıldızlar", "Yakın ve dikkat çekici yıldızlar"),
    DEEP_SPACE("Derin Uzay", "Bulutsular, galaksiler ve yıldız kümeleri"),
    MOONS("Ay ve Uydular", "Ay, evreleri ve doğal uydular"),
    LEARNING("Öğrenme Rehberi", "Gözleme başlamak için kısa rehberler"),
}

data class ExploreMeasurement(val label: String, val value: String)
data class ExploreSource(val name: String, val url: String)

data class ExploreObject(
    val id: String,
    val title: String,
    val category: ExploreCategory,
    val kind: String,
    val summary: String,
    val description: String,
    val facts: List<String> = emptyList(),
    val measurements: List<ExploreMeasurement> = emptyList(),
    val observing: String? = null,
    val sources: List<ExploreSource>,
    val relatedIds: List<String> = emptyList(),
)
