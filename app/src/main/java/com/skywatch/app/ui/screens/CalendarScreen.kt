package com.skywatch.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skywatch.app.domain.AstronomyEvent
import com.skywatch.app.domain.EventCategory
import com.skywatch.app.ui.CalendarViewModel
import com.skywatch.app.ui.components.*
import com.skywatch.app.ui.theme.*
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(viewModel: CalendarViewModel, onEvent: (AstronomyEvent) -> Unit) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val month by viewModel.month.collectAsStateWithLifecycle()
    val category by viewModel.category.collectAsStateWithLifecycle()
    val refreshing by viewModel.refreshing.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    StarField(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp).widthIn(max = 720.dp).align(Alignment.TopCenter), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Eyebrow("Gökyüzü takvimi"); Spacer(Modifier.weight(1f)); TextButton(onClick = viewModel::refresh, enabled = !refreshing) { Text(if (refreshing) "Yükleniyor…" else "Kaynakları yenile", color = Teal) } }
            Text("Gökyüzü\ntakvimi", fontSize = 32.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = SurfaceNight)) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        IconButton(onClick = { viewModel.moveMonth(-1) }) { Icon(Icons.Default.ChevronLeft, "Önceki ay", tint = Teal) }
                        Text("${month.month.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("tr-TR")).replaceFirstChar { it.uppercase() }} ${month.year}", fontWeight = FontWeight.SemiBold)
                        IconButton(onClick = { viewModel.moveMonth(1) }) { Icon(Icons.Default.ChevronRight, "Sonraki ay", tint = Teal) }
                    }
                    MonthGrid(month, events)
                    Text("Tarihler kaynakların yayımladığı zaman dilimine göre gösterilir. Yerel görünürlük her olay için ayrıca doğrulanmalıdır.", color = Muted, fontSize = 11.sp)
                }
            }
            SectionTitle("Etkinlik türü")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = category == null, onClick = { viewModel.selectCategory(null) }, label = { Text("Tümü") })
                EventCategory.entries.forEach { item -> FilterChip(selected = category == item, onClick = { viewModel.selectCategory(if (category == item) null else item) }, label = { Text(item.label) }) }
            }
            SectionTitle("Yaklaşan etkinlikler")
            if (error != null) Text("Kaynak verisi yenilenemedi. Kayıtlı veriler varsa çevrimdışı gösteriliyor. ${error.orEmpty()}", color = Muted, fontSize = 12.sp)
            if (events.isEmpty()) Text("Bu ay ve filtre için doğrulanmış etkinlik yok. Kaynakta bulunmayan tarih üretilmez.", color = Muted, fontSize = 13.sp)
            events.forEach { EventCard(it, { onEvent(it) }, true) }
        }
    }
}

@Composable
private fun MonthGrid(month: YearMonth, events: List<AstronomyEvent>) {
    val headers = listOf("Pt", "Sa", "Ça", "Pe", "Cu", "Ct", "Pa")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth()) { headers.forEach { Text(it, Modifier.weight(1f), color = Muted, fontSize = 11.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center) } }
        val first = month.atDay(1).dayOfWeek.value - 1
        val cells = ((first + month.lengthOfMonth() + 6) / 7) * 7
        for (week in 0 until cells / 7) Row(Modifier.fillMaxWidth()) {
            for (col in 0..6) {
                val day = week * 7 + col - first + 1
                Box(Modifier.weight(1f).height(36.dp), contentAlignment = Alignment.Center) {
                    if (day in 1..month.lengthOfMonth()) Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(day.toString(), color = if (month.atDay(day).isEqual(java.time.LocalDate.now())) Teal else MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                        if (events.any { (it.peakDate ?: it.startsAt.atZone(java.time.ZoneOffset.UTC).toLocalDate()) == month.atDay(day) }) Box(Modifier.size(4.dp).background(Violet, CircleShape))
                    }
                }
            }
        }
    }
}
