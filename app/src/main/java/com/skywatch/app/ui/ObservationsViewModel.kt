package com.skywatch.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skywatch.app.data.ObservationDao
import com.skywatch.app.data.ObservationEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ObservationsViewModel(private val dao: ObservationDao) : ViewModel() {
    val entries = dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun save(entry: ObservationEntity) { viewModelScope.launch { if (entry.id == 0L) dao.insert(entry) else dao.update(entry) } }
    fun delete(id: Long) { viewModelScope.launch { dao.delete(id) } }
}
