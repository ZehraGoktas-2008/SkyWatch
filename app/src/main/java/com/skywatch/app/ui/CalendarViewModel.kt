package com.skywatch.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skywatch.app.data.AstronomyEventRepository
import com.skywatch.app.domain.AstronomyEvent
import com.skywatch.app.domain.EventCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

class CalendarViewModel(private val repository: AstronomyEventRepository) : ViewModel() {
    private val selectedCategory = MutableStateFlow<EventCategory?>(null)
    private val selectedMonth = MutableStateFlow(YearMonth.now())
    val month: StateFlow<YearMonth> = selectedMonth
    val category: StateFlow<EventCategory?> = selectedCategory
    val events: StateFlow<List<AstronomyEvent>> = combine(repository.observeEvents(), selectedCategory, selectedMonth) { all, filter, month ->
        all.filter { YearMonth.from(it.peakDate ?: it.startsAt.atZone(java.time.ZoneOffset.UTC).toLocalDate()) == month && (filter == null || it.category == filter) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun selectCategory(value: EventCategory?) { selectedCategory.value = value }
    fun moveMonth(amount: Long) { selectedMonth.value = selectedMonth.value.plusMonths(amount) }
    fun refresh() { viewModelScope.launch { _refreshing.value = true; _error.value = repository.refresh().exceptionOrNull()?.localizedMessage; _refreshing.value = false } }
}
