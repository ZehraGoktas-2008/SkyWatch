package com.skywatch.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skywatch.app.domain.AstronomyEvent
import com.skywatch.app.ui.theme.*
import java.time.format.DateTimeFormatter
import java.time.ZoneId
import java.util.Locale
import kotlin.math.absoluteValue

@Composable
fun StarField(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    Box(modifier.background(Brush.verticalGradient(listOf(Color(0xFF11152D), Night)))) {
        Canvas(Modifier.fillMaxSize()) {
            val stars = listOf(0.08f to .13f, .21f to .36f, .38f to .17f, .57f to .29f, .75f to .12f, .91f to .31f, .15f to .72f, .82f to .78f, .49f to .86f, .68f to .57f, .29f to .58f)
            stars.forEachIndexed { i, (x, y) -> drawCircle(Color.White.copy(alpha = if (i % 3 == 0) .72f else .3f), radius = if (i % 3 == 0) 2.2f else 1.3f, center = Offset(size.width * x, size.height * y)) }
            drawCircle(Brush.radialGradient(listOf(Violet.copy(alpha = .24f), Color.Transparent), Offset(size.width * .76f, size.height * .22f), size.width * .52f), radius = size.width * .52f, center = Offset(size.width * .76f, size.height * .22f))
        }
        content()
    }
}

@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier) {
    Text(text.uppercase(Locale.forLanguageTag("tr-TR")), modifier, color = Teal, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
}

@Composable
fun SectionTitle(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        if (action != null) TextButton(onClick = { onAction?.invoke() }, contentPadding = PaddingValues(0.dp)) { Text(action, color = Teal, fontSize = 12.sp) }
    }
}

@Composable
fun EventCard(event: AstronomyEvent, onClick: () -> Unit, compact: Boolean = false, modifier: Modifier = Modifier) {
    val date = event.peakAt?.atZone(ZoneId.systemDefault())?.format(DateTimeFormatter.ofPattern("d MMM · HH:mm z", Locale.forLanguageTag("tr-TR")))
        ?: (event.peakDate ?: event.startsAt.atZone(java.time.ZoneOffset.UTC).toLocalDate()).format(DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("tr-TR"))) + " · tarih"
    Card(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SurfaceNight)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(if (compact) 44.dp else 52.dp).background(Violet.copy(alpha = .13f), CircleShape), contentAlignment = Alignment.Center) {
                Text(categoryGlyph(event.category), fontSize = 21.sp, color = if (event.category.name == "MOON") Violet else Teal)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(event.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("${event.category.label}  ·  $date", color = Muted, fontSize = 11.sp)
                Text("Kaynak: ${event.dataSource}", color = Teal, fontSize = 9.sp, maxLines = 1)
            }
            Text("›", color = Muted, fontSize = 27.sp)
        }
    }
}

fun categoryGlyph(category: com.skywatch.app.domain.EventCategory): String = when (category) {
    com.skywatch.app.domain.EventCategory.MOON -> "☾"
    com.skywatch.app.domain.EventCategory.METEOR -> "✦"
    com.skywatch.app.domain.EventCategory.SOLAR_ECLIPSE, com.skywatch.app.domain.EventCategory.LUNAR_ECLIPSE -> "◐"
    com.skywatch.app.domain.EventCategory.CONJUNCTION, com.skywatch.app.domain.EventCategory.OPPOSITION -> "◉"
    com.skywatch.app.domain.EventCategory.OTHER -> "✧"
}

@Composable
fun EmptyArtwork() {
    Box(Modifier.size(176.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(154.dp).background(Brush.radialGradient(listOf(Violet.copy(alpha = .18f), SurfaceNight, Night)), CircleShape))
        Box(Modifier.size(106.dp).background(Color(0xFFE3DDFB), CircleShape))
        Box(Modifier.size(98.dp).offset(x = 27.dp, y = (-12).dp).background(Night, CircleShape))
        Text("✦", Modifier.offset(x = (-47).dp, y = (-49).dp), color = Teal, fontSize = 17.sp)
        Text("·", Modifier.offset(x = 61.dp, y = 42.dp), color = Violet, fontSize = 30.sp)
    }
}
