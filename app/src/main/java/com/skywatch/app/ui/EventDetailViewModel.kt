package com.skywatch.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skywatch.app.data.AstronomyEventRepository
import com.skywatch.app.domain.AstronomyEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EventDetailViewModel(eventId: String, repository: AstronomyEventRepository) : ViewModel() {
    private val _event = MutableStateFlow<AstronomyEvent?>(null)
    val event: StateFlow<AstronomyEvent?> = _event
    init { viewModelScope.launch { _event.value = repository.findEvent(eventId) } }
}
