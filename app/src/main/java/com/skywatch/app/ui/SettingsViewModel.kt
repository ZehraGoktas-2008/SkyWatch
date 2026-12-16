package com.skywatch.app.ui

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skywatch.app.data.LocationRepository
import com.skywatch.app.data.SkyWatchSettingsStore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SettingsViewModel(private val store: SkyWatchSettingsStore, private val locationRepository: LocationRepository) : ViewModel() {
    val notificationsEnabled = store.notificationsEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
    val savedLocation = store.savedLocation.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    private val _locationMessage = MutableStateFlow<String?>(null)
    val locationMessage: StateFlow<String?> = _locationMessage
    fun setNotificationsEnabled(enabled: Boolean) { viewModelScope.launch { store.setNotificationsEnabled(enabled) } }
    fun refreshLocation() { viewModelScope.launch {
        _locationMessage.value = null
        val location: Location? = runCatching { locationRepository.currentLocation() }.getOrNull()
        _locationMessage.value = if (location == null) "Konum bulunamadı. Konum servislerini açıp yeniden deneyin." else "Konum alındı · ±${location.accuracy.toInt()} m"
    } }
    fun permissionDenied() { _locationMessage.value = "Konum izni verilmedi. İzin vermeden de uygulamayı kullanabilirsiniz." }
}
