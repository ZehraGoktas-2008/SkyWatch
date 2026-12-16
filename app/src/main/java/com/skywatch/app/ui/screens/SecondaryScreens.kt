package com.skywatch.app.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skywatch.app.data.ObservationEntity
import com.skywatch.app.ui.ObservationsViewModel
import com.skywatch.app.ui.SettingsViewModel
import com.skywatch.app.ui.components.*
import com.skywatch.app.ui.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun ObservationsScreen(viewModel: ObservationsViewModel, coordinates: String?) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var editing by remember { mutableStateOf<ObservationEntity?>(null) }
    var editorOpen by remember { mutableStateOf(false) }
    var selectedPhotos by remember { mutableStateOf("") }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(5)) { uris ->
        uris.forEach { uri -> runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } }
        selectedPhotos = uris.joinToString("|") { it.toString() }
    }
    StarField(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 26.dp).widthIn(max = 640.dp).align(Alignment.TopCenter), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Eyebrow("Kişisel gökyüzü günlüğün")
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("Gözlemlerim", fontSize = 32.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.weight(1f)); FilledTonalButton(onClick = { editing = null; selectedPhotos = ""; editorOpen = true }) { Icon(Icons.Default.Add, null); Text("Yeni kayıt") } }
            if (entries.isEmpty()) {
                Spacer(Modifier.height(18.dp)); Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { EmptyArtwork() }
                Text("Gözlem defterin henüz boş.", Modifier.fillMaxWidth(), fontSize = 23.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("Tarih, konum, not ve fotoğraf ekleyerek gözlemlerini bu cihazda sakla.", Modifier.fillMaxWidth(), color = Muted, textAlign = TextAlign.Center, lineHeight = 21.sp)
                OutlinedButton(onClick = { editing = null; selectedPhotos = ""; editorOpen = true }, modifier = Modifier.align(Alignment.CenterHorizontally), shape = RoundedCornerShape(15.dp)) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Gözlem ekle") }
            }
            entries.forEach { entry ->
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = SurfaceNight)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(entry.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text("${LocalDate.ofInstant(Instant.ofEpochMilli(entry.observedAt), ZoneId.systemDefault())} · ${entry.location}", color = Teal, fontSize = 11.sp)
                        if (entry.notes.isNotBlank()) Text(entry.notes, color = Muted, fontSize = 13.sp)
                        if (entry.photoUris.isNotBlank()) Text("${entry.photoUris.split('|').size} fotoğraf eklendi", color = Muted, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { TextButton(onClick = { editing = entry; selectedPhotos = entry.photoUris; editorOpen = true }) { Text("Düzenle") }; TextButton(onClick = { viewModel.delete(entry.id) }) { Text("Sil", color = MaterialTheme.colorScheme.error) } }
                    }
                }
            }
        }
    }
    if (editorOpen) ObservationEditor(initial = editing, coordinates = coordinates, photos = selectedPhotos, onPhotos = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, onDismiss = { editorOpen = false }, onSave = { entry -> viewModel.save(entry); editorOpen = false })
}

@Composable private fun ObservationEditor(initial: ObservationEntity?, coordinates: String?, photos: String, onPhotos: () -> Unit, onDismiss: () -> Unit, onSave: (ObservationEntity) -> Unit) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var location by remember { mutableStateOf(initial?.location ?: "") }
    var date by remember { mutableStateOf(initial?.let { LocalDate.ofInstant(Instant.ofEpochMilli(it.observedAt), ZoneId.systemDefault()).toString() } ?: LocalDate.now().toString()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest = onDismiss, containerColor = SurfaceNight,
        title = { Text(if (initial == null) "Gözlem ekle" else "Gözlemi düzenle") },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Başlık") }, singleLine = true)
            OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Tarih (YYYY-AA-GG)") }, singleLine = true)
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Gözlem yeri") }, singleLine = true)
            if (coordinates != null) Text("Cihaz konumu: $coordinates", color = Muted, fontSize = 10.sp)
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notlar ve açıklama") }, minLines = 3)
            OutlinedButton(onClick = onPhotos) { Icon(Icons.Default.AddAPhoto, null); Spacer(Modifier.width(8.dp)); Text("Fotoğraf seç") }
            if (photos.isNotBlank()) Text("${photos.split('|').size} fotoğraf seçili", color = Teal, fontSize = 11.sp)
            if (invalid) Text("Başlık ve geçerli bir tarih gerekli.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        } },
        confirmButton = { TextButton(onClick = {
            val parsedDate = runCatching { LocalDate.parse(date) }.getOrNull()
            if (title.isBlank() || parsedDate == null) invalid = true else {
                val coords = coordinates?.split(',')?.mapNotNull { it.trim().toDoubleOrNull() }
                onSave(ObservationEntity(initial?.id ?: 0, parsedDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(), location, coords?.getOrNull(0), coords?.getOrNull(1), title.trim(), notes.trim(), photos))
            }
        }) { Text("Kaydet") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } })
}

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val notifications by viewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val location by viewModel.savedLocation.collectAsStateWithLifecycle()
    val locationMessage by viewModel.locationMessage.collectAsStateWithLifecycle()
    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true || grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true) viewModel.refreshLocation() else viewModel.permissionDenied()
    }
    StarField(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp).widthIn(max = 720.dp).align(Alignment.TopCenter), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Eyebrow("Tercihlerin")
            Text("Ayarlar", fontSize = 34.sp, fontWeight = FontWeight.Bold)
            SettingsGroup("Uygulama") {
                SettingRow(Icons.Default.Language, "Dil", "Türkçe")
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.LocationOn, null, tint = Teal); Spacer(Modifier.width(13.dp)); Column(Modifier.weight(1f)) { Text("Gözlem konumu", fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text(location ?: "Henüz konum alınmadı", color = Muted, fontSize = 11.sp) }; TextButton(onClick = { locationPermission.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)) }) { Text("Konum al") } }
                    locationMessage?.let { Text(it, color = Muted, fontSize = 11.sp) }
                    Text("Konum yalnızca isteğinizle alınır. İzin vermezseniz uygulama çalışmaya devam eder.", color = Muted, fontSize = 10.sp)
                }
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.NotificationsNone, null, tint = Teal); Spacer(Modifier.width(13.dp)); Column(Modifier.weight(1f)) { Text("Bildirim tercihleri", fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text("Tercih cihazda kaydedilir; bildirim gönderimi etkin değil.", color = Muted, fontSize = 11.sp) }; Switch(checked = notifications, onCheckedChange = viewModel::setNotificationsEnabled) }
                }
            }
            SettingsGroup("SkyWatch hakkında") { SettingRow(Icons.Default.StarOutline, "Sürüm", "1.0 · Astronomi takvimi ve gözlem günlüğü") }
            Text("Astronomi kaynakları etkinlik ayrıntılarında belirtilir.", Modifier.fillMaxWidth(), color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) { Eyebrow(title); Card(shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = SurfaceNight), content = content) }
}
@Composable private fun SettingRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Teal); Spacer(Modifier.width(13.dp)); Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text(subtitle, color = Muted, fontSize = 11.sp) }
    }
}
