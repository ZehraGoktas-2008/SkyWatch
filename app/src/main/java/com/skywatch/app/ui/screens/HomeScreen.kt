package com.skywatch.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skywatch.app.domain.AstronomyEvent
import com.skywatch.app.ui.HomeViewModel
import com.skywatch.app.ui.components.*
import com.skywatch.app.ui.theme.*
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(viewModel: HomeViewModel, onEvent: (AstronomyEvent) -> Unit, onCalendar: () -> Unit) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val refreshing by viewModel.refreshing.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val today = LocalDate.now(ZoneOffset.UTC)
    val upcoming = events.filter { (it.peakDate ?: it.startsAt.atZone(ZoneOffset.UTC).toLocalDate()) >= today }
    val date = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("tr-TR"))) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 700.dp
        StarField(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = if (wide) 32.dp else 22.dp).padding(top = 20.dp, bottom = 28.dp).widthIn(max = 760.dp).align(Alignment.TopCenter), verticalArrangement = Arrangement.spacedBy(23.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Violet.copy(alpha = .18f), CircleShape), contentAlignment = Alignment.Center) { Text("✦", color = Teal, fontSize = 22.sp) }
                    Spacer(Modifier.width(10.dp)); Text("SKYWATCH", fontSize = 16.sp, letterSpacing = 2.4.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f)); Icon(Icons.Default.DarkMode, contentDescription = null, tint = Violet)
                }
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Eyebrow(date)
                    Text("Gökyüzüne\nhoş geldin.", fontSize = if (wide) 38.sp else 34.sp, lineHeight = 41.sp, fontWeight = FontWeight.Bold)
                    Text("Bu gece evrenin neresine bakalım?", color = Muted, fontSize = 14.sp)
                }
                val next = upcoming.firstOrNull()
                if (next != null) FeaturedEvent(next, onClick = { onEvent(next) })
                else if (refreshing && events.isEmpty()) LoadingCard("Resmî gökyüzü verileri yükleniyor…")
                else if (upcoming.isEmpty() && error != null) EmptyEventsCard(error, viewModel::refresh)
                else if (upcoming.isEmpty()) EmptyEventsCard(null, viewModel::refresh)
                SectionTitle("Yaklaşan etkinlikler", "Tümünü gör", onCalendar)
                if (upcoming.isNotEmpty() && wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        upcoming.filter { it.id != next?.id }.take(2).forEach { EventCard(it, { onEvent(it) }, true, Modifier.weight(1f)) }
                    }
                } else upcoming.filter { it.id != next?.id }.take(3).forEach { EventCard(it, { onEvent(it) }, true) }
                SectionTitle("Günün gökyüzü")
                SourceStatusCard(events.firstOrNull()?.dataSource)
                FactCard()
            }
        }
    }
}

@Composable
private fun FeaturedEvent(event: AstronomyEvent, onClick: () -> Unit) {
    val rotation by rememberInfiniteTransition(label = "orbit").animateFloat(0f, 360f, infiniteRepeatable(tween(24_000, easing = LinearEasing)), label = "rotation")
    Card(onClick = onClick, shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = SurfaceLift)) {
        Box(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xFF24244A), Color(0xFF152C3C)))).padding(20.dp)) {
            Column(Modifier.fillMaxWidth(.68f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Eyebrow("Sıradaki doğrulanmış olay")
                Text(event.title, fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp)
                Text(event.peakAt?.atZone(ZoneId.systemDefault())?.format(DateTimeFormatter.ofPattern("d MMMM · HH:mm z", Locale.forLanguageTag("tr-TR"))) ?: (event.peakDate ?: event.startsAt.atZone(ZoneOffset.UTC).toLocalDate()).format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr-TR"))) + " · tarih", color = Muted, fontSize = 12.sp)
                Text("Kaynak: ${event.dataSource}", color = Teal, fontSize = 10.sp)
                Text("Etkinlik ayrıntıları  →", color = Violet, fontSize = 12.sp)
            }
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 8.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(106.dp).rotate(rotation).border(1.dp, Teal.copy(alpha = .25f), CircleShape))
                Box(Modifier.size(78.dp).background(Brush.linearGradient(listOf(Color(0xFFF3E9FF), Color(0xFF9B83DB), Color(0xFF403A73))), CircleShape))
                Box(Modifier.size(71.dp).offset(x = 22.dp, y = (-10).dp).background(Color(0xFF202343), CircleShape))
                Text("✦", Modifier.offset(x = 47.dp, y = (-38).dp), color = Teal, fontSize = 15.sp)
            }
        }
    }
}

@Composable private fun LoadingCard(message: String) { Card(colors = CardDefaults.cardColors(containerColor = SurfaceNight), shape = RoundedCornerShape(20.dp)) { Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) { CircularProgressIndicator(Modifier.size(20.dp), color = Teal, strokeWidth = 2.dp); Text(message, color = Muted) } } }

@Composable private fun EmptyEventsCard(error: String?, retry: () -> Unit) { Card(colors = CardDefaults.cardColors(containerColor = SurfaceNight), shape = RoundedCornerShape(20.dp)) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(if (error == null) "Şu an gösterilecek doğrulanmış bir olay bulunamadı." else "Astronomi kaynaklarına ulaşılamadı.", color = Muted); if (error != null) { Text("Bağlantınızı kontrol edip yeniden deneyin. Sahte etkinlik gösterilmiyor.", color = Muted, fontSize = 12.sp); TextButton(onClick = retry) { Text("Yeniden dene", color = Teal) } } } } }

@Composable private fun SourceStatusCard(source: String?) { Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = SurfaceNight)) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Eyebrow("Kaynak durumu"); Text(if (source == null) "Resmî kaynaklardan alınmış güncel etkinlik bulunamadı." else "Etkinlik takvimi doğrulanabilir kaynaklardan besleniyor.", fontWeight = FontWeight.SemiBold); Text(source ?: "NASA GSFC · International Meteor Organization", color = Muted, fontSize = 12.sp) } } }

@Composable
private fun FactCard() {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SurfaceNight)) {
        Row(Modifier.padding(17.dp), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Text("✧", color = Teal, fontSize = 24.sp)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Eyebrow("Gözlem önerisi")
                Text("Göktaşı yağmurlarını izlerken geniş bir gökyüzü alanını görüşte tutun; karanlığa uyum için gözlerinize zaman tanıyın.", fontSize = 13.sp, lineHeight = 19.sp)
                Text("Kaynak: International Meteor Organization gözlem takvimi", color = Muted, fontSize = 10.sp)
            }
        }
    }
}
