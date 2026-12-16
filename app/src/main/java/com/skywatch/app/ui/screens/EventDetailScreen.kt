package com.skywatch.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skywatch.app.domain.AstronomyEvent
import com.skywatch.app.data.AstronomyEventRepository
import com.skywatch.app.ui.EventDetailViewModel
import com.skywatch.app.ui.components.*
import com.skywatch.app.ui.theme.*
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun EventDetailScreen(eventId: String, repository: AstronomyEventRepository, onBack: () -> Unit) {
    val detailModel: EventDetailViewModel = viewModel(key = "event-$eventId", factory = DetailFactory(eventId, repository))
    val event by detailModel.event.collectAsStateWithLifecycle()
    StarField(Modifier.fillMaxSize()) {
        val item = event
        if (item == null) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = Teal) }
                Text("Etkinlik bulunamadı veya kaynak verisi henüz yüklenmedi.", color = Muted)
            }
        } else EventDetailContent(item, onBack)
    }
}

@Composable
private fun EventDetailContent(event: AstronomyEvent, onBack: () -> Unit) {
    var favorite by remember(event.id) { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 12.dp).widthIn(max = 720.dp), verticalArrangement = Arrangement.spacedBy(19.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = Teal) }
            Spacer(Modifier.weight(1f)); IconButton(onClick = { favorite = !favorite }) { Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Favorilere ekle", tint = if (favorite) Violet else Muted) }
        }
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = SurfaceLift)) {
            Box(Modifier.fillMaxWidth().height(208.dp).background(Brush.linearGradient(listOf(Color(0xFF27234A), Color(0xFF12303A), Color(0xFF13182D)))), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) { repeat(45) { i -> drawCircle(Color.White.copy(alpha = .25f), if (i % 7 == 0) 2f else 1f, Offset((i * 43f) % size.width, (i * 79f) % size.height)) } }
                Box(Modifier.size(110.dp).background(Brush.radialGradient(listOf(Color(0xFFF8EDFF), Color(0xFF8A78C3), Color(0xFF322D60))), CircleShape))
                Box(Modifier.size(100.dp).offset(x = 29.dp, y = (-13).dp).background(Color(0xFF222541), CircleShape))
                Column(Modifier.align(Alignment.BottomStart).padding(17.dp)) { Text("Astronomik olay", color = Color.White, fontSize = 11.sp) }
            }
        }
        Eyebrow(event.category.label)
        Text(event.title, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
        Text(event.peakAt?.atZone(java.time.ZoneId.systemDefault())?.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy · HH:mm z", Locale.forLanguageTag("tr-TR"))) ?: "En etkin tarih: ${(event.peakDate ?: event.startsAt.atZone(java.time.ZoneOffset.UTC).toLocalDate()).format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr-TR")))} · saat kaynağın takviminde belirtilmiyor", color = Teal, fontSize = 13.sp)
        Text("Etkinlik aralığı: ${event.startsAt.atZone(java.time.ZoneOffset.UTC).toLocalDate()} – ${(event.endsAt ?: event.startsAt).atZone(java.time.ZoneOffset.UTC).toLocalDate()} (kaynak takvimi)", color = Muted, fontSize = 11.sp)
        Text("${event.dataSource} · Son güncelleme ${event.lastUpdated.atZone(java.time.ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("d MMM yyyy HH:mm", Locale.forLanguageTag("tr-TR")))}", color = Muted, fontSize = 11.sp)
        Text("Kaynak: ${event.sourceUrl}", color = Muted, fontSize = 10.sp)
        DetailSection("Etkinlik hakkında", event.description)
        DetailSection("Bilimsel açıklama", event.scientificExplanation)
        DetailSection("Görünürlük", event.visibility)
        DetailSection("Gözlem önerileri", event.observationRecommendations)
    }
}

@Composable private fun DetailSection(title: String, body: String) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = SurfaceNight)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) { Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp); Text(body, color = Muted, fontSize = 13.sp, lineHeight = 20.sp) }
    }
}

private class DetailFactory(private val eventId: String, private val repository: AstronomyEventRepository) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = EventDetailViewModel(eventId, repository) as T
}
