package com.skywatch.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skywatch.app.domain.explore.ExploreCategory
import com.skywatch.app.domain.explore.ExploreObject
import com.skywatch.app.ui.ExploreViewModel
import com.skywatch.app.ui.components.Eyebrow
import com.skywatch.app.ui.components.SectionTitle
import com.skywatch.app.ui.components.StarField
import com.skywatch.app.ui.theme.*
import java.util.Locale

@Composable
fun DiscoverScreen(viewModel: ExploreViewModel, onCategory: (ExploreCategory) -> Unit, onObject: (String) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StarField(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp).widthIn(max = 720.dp).align(Alignment.TopCenter), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Eyebrow("Kaynaklı keşif")
            Text("Evreni keşfet.", fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Text("Gök cisimlerini ve temel astronomi konularını güvenilir kaynaklarla tanı.", color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
            ExploreSearch(state.query, viewModel::search)
            if (state.query.isBlank()) {
                SectionTitle("Keşif başlıkları")
                state.categories.forEach { category -> CategoryCard(category, onClick = { onCategory(category) }) }
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = SurfaceNight)) {
                    Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        OrbitArtwork(ExploreCategory.SOLAR_SYSTEM, Modifier.size(76.dp), orbitalRing = true)
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Eyebrow("Güvenilir kaynaklar")
                            Text("Bilgi, kaynağıyla birlikte", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text("Bilimsel ölçümler ilgili katalog sayfasına bağlanır; eksik değerler uydurulmaz.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                        }
                    }
                }
            } else {
                SectionTitle("Arama sonuçları")
                when {
                    state.loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally), color = Teal)
                    state.error != null -> Text(state.error!!, color = Muted)
                    state.objects.isEmpty() -> Text("Bu aramayla eşleşen içerik bulunamadı.", color = Muted)
                    else -> state.objects.forEach { ExploreItemCard(it) { onObject(it.id) } }
                }
            }
            Text("İllüstrasyonlar temsili çizimdir; ölçek veya gerçek teleskop görüntüsü değildir.", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
fun ExploreCategoryScreen(category: ExploreCategory, viewModel: ExploreViewModel, onBack: () -> Unit, onObject: (String) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(category) { viewModel.selectCategory(category) }
    BackHandler { viewModel.selectCategory(null); onBack() }
    StarField(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp).widthIn(max = 720.dp).align(Alignment.TopCenter)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconButton(onClick = { viewModel.selectCategory(null); onBack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri") }
                Column { Eyebrow(category.label); Text(category.description, color = Muted, fontSize = 12.sp) }
            }
            Spacer(Modifier.height(14.dp))
            ExploreSearch(state.query, viewModel::search)
            Spacer(Modifier.height(12.dp))
            when {
                state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Teal) }
                state.error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(state.error!!, color = Muted) }
                state.objects.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Bu başlıkta eşleşen içerik bulunamadı.", color = Muted) }
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 28.dp)) {
                    items(state.objects, key = { it.id }) { item -> ExploreItemCard(item) { onObject(item.id) } }
                }
            }
        }
    }
}

@Composable
fun ExploreDetailScreen(objectId: String, viewModel: ExploreViewModel, onBack: () -> Unit, onRelated: (String) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val item = state.details[objectId] ?: state.detail?.takeIf { it.id == objectId }
    LaunchedEffect(objectId) { viewModel.loadObject(objectId) }
    BackHandler(onBack = onBack)
    StarField(Modifier.fillMaxSize()) {
        when {
            state.detailLoading || (item == null && state.error == null) -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Teal) }
            item == null -> Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Text(state.error ?: "İçerik bulunamadı.", color = Muted); TextButton(onClick = onBack) { Text("Geri dön") } }
            else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp).widthIn(max = 720.dp).align(Alignment.TopCenter), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri") }
            OrbitArtwork(item.category, Modifier.fillMaxWidth().height(190.dp), orbitalRing = item.id == "saturn")
                Eyebrow(item.kind)
                Text(item.title, fontSize = 31.sp, fontWeight = FontWeight.Bold, lineHeight = 37.sp)
                Text(item.summary, color = Teal, fontSize = 15.sp, lineHeight = 22.sp)
                InfoCard("Genel bakış", item.description)
                if (item.measurements.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Eyebrow("Kaynakta belirtilen ölçümler")
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = SurfaceNight)) {
                            Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                                item.measurements.forEachIndexed { index, measurement ->
                                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(measurement.label, color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                        Text(measurement.value, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    }
                                    if (index != item.measurements.lastIndex) HorizontalDivider(color = Color.White.copy(alpha = .06f))
                                }
                            }
                        }
                    }
                }
                if (item.facts.isNotEmpty()) InfoCard("Öne çıkan bilgiler", item.facts.joinToString("\n\n"))
                item.observing?.let { InfoCard("Gözlem notu", it) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Eyebrow("Kaynaklar")
                    item.sources.forEach { SourceCard(it.name, it.url) }
                }
                val related = viewModel.relatedObjects(item)
                if (related.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Eyebrow("İlgili keşifler")
                        related.forEach { ExploreItemCard(it) { onRelated(it.id) } }
                    }
                }
                Text("Bilgi kartı kaynak bağlantılarındaki genel tanıtımlara dayanır. Ölçümlerde yöntem ve belirsizlik için kaynak kaydını inceleyin.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
            }
        }
    }
}

@Composable private fun ExploreSearch(query: String, onQuery: (String) -> Unit) {
    OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(), singleLine = true,
        placeholder = { Text("Gök cismi veya konu ara", color = Muted) }, leadingIcon = { Icon(Icons.Default.Search, null, tint = Teal) },
        shape = RoundedCornerShape(16.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Teal, unfocusedBorderColor = Color.White.copy(alpha = .13f), cursorColor = Teal))
}

@Composable private fun CategoryCard(category: ExploreCategory, onClick: () -> Unit) {
    Card(onClick = onClick, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = SurfaceNight)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            OrbitArtwork(category, Modifier.size(50.dp), orbitalRing = category == ExploreCategory.SOLAR_SYSTEM || category == ExploreCategory.DEEP_SPACE)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) { Text(category.label, fontWeight = FontWeight.SemiBold, fontSize = 15.sp); Text(category.description, color = Muted, fontSize = 11.sp) }
            Text("›", color = Teal, fontSize = 25.sp)
        }
    }
}

@Composable private fun ExploreItemCard(item: ExploreObject, onClick: () -> Unit) {
    Card(onClick = onClick, shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = SurfaceNight)) {
        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OrbitArtwork(item.category, Modifier.size(46.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(item.kind, color = Teal, fontSize = 10.sp)
                Text(item.summary, color = Muted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Text("›", color = Muted, fontSize = 24.sp)
        }
    }
}

@Composable private fun InfoCard(title: String, body: String) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = SurfaceNight)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Eyebrow(title); Text(body, color = Color.White.copy(alpha = .86f), fontSize = 13.sp, lineHeight = 20.sp) }
    }
}

@Composable private fun SourceCard(name: String, url: String) {
    val uriHandler = LocalUriHandler.current
    Card(onClick = { runCatching { uriHandler.openUri(url) } }, shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = SurfaceNight)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f)) { Text(name, fontWeight = FontWeight.Medium, fontSize = 12.sp); Text(url, color = Teal, fontSize = 9.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) }
            Icon(Icons.AutoMirrored.Filled.OpenInNew, "Kaynağı aç", tint = Teal, modifier = Modifier.size(17.dp))
        }
    }
}

@Composable private fun OrbitArtwork(category: ExploreCategory, modifier: Modifier = Modifier, orbitalRing: Boolean = false) {
    val base = when (category) {
        ExploreCategory.SOLAR_SYSTEM -> Color(0xFFF1A764)
        ExploreCategory.CONSTELLATIONS -> Teal
        ExploreCategory.STARS -> Color(0xFFFFD782)
        ExploreCategory.DEEP_SPACE -> Violet
        ExploreCategory.MOONS -> Color(0xFFC9D5F6)
        ExploreCategory.LEARNING -> Color(0xFF8D9CFF)
    }
    Box(modifier.clip(RoundedCornerShape(22.dp)).background(Brush.radialGradient(listOf(base.copy(alpha = .20f), Color(0xFF14182F), Color(0xFF101327))))) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width * .5f, size.height * .5f)
            val r = size.minDimension * .23f
            drawCircle(Brush.radialGradient(listOf(base.copy(alpha = .9f), base.copy(alpha = .3f), Color.Transparent), center, r * 1.8f), r * 1.8f, center)
            drawCircle(Brush.linearGradient(listOf(Color.White.copy(alpha = .85f), base, base.copy(alpha = .52f)), Offset(center.x - r, center.y - r), Offset(center.x + r, center.y + r)), r, center)
            if (orbitalRing) {
                drawOval(Color.White.copy(alpha = .25f), topLeft = Offset(center.x - r * 1.8f, center.y - r * .45f), size = androidx.compose.ui.geometry.Size(r * 3.6f, r * .9f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2.dp.toPx()))
            }
            listOf(.13f to .25f, .83f to .19f, .78f to .79f, .17f to .74f).forEach { (x, y) -> drawCircle(Color.White.copy(alpha = .62f), radius = 1.2.dp.toPx(), center = Offset(size.width * x, size.height * y)) }
        }
    }
}
