package com.skywatch.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skywatch.app.data.explore.CatalogExploreRepository
import com.skywatch.app.data.explore.ExploreRepository
import com.skywatch.app.domain.explore.ExploreCategory
import com.skywatch.app.domain.explore.ExploreObject
import com.skywatch.app.data.explore.ExploreCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExploreUiState(
    val categories: List<ExploreCategory> = emptyList(),
    val objects: List<ExploreObject> = emptyList(),
    val selectedCategory: ExploreCategory? = null,
    val query: String = "",
    val loading: Boolean = true,
    val error: String? = null,
    val detail: ExploreObject? = null,
    val details: Map<String, ExploreObject> = emptyMap(),
    val detailLoading: Boolean = false,
)

class ExploreViewModel(private val repository: ExploreRepository = CatalogExploreRepository()) : ViewModel() {
    private val _state = MutableStateFlow(ExploreUiState())
    val state: StateFlow<ExploreUiState> = _state.asStateFlow()

    init { refresh() }

    fun selectCategory(category: ExploreCategory?) {
        _state.value = _state.value.copy(selectedCategory = category)
        refresh()
    }

    fun search(query: String) {
        _state.value = _state.value.copy(query = query)
        refresh()
    }

    fun loadObject(id: String) {
        _state.value.details[id]?.let { cached ->
            _state.value = _state.value.copy(detail = cached, detailLoading = false)
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(detail = null, detailLoading = true)
            runCatching { repository.objectById(id) }
                .onSuccess { found -> _state.value = _state.value.copy(detail = found, details = if (found == null) _state.value.details else _state.value.details + (id to found), detailLoading = false) }
                .onFailure { _state.value = _state.value.copy(detailLoading = false, error = "Bilgi yüklenemedi.") }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            runCatching {
                val categories = repository.categories()
                val items = repository.objects(_state.value.selectedCategory, _state.value.query)
                categories to items
            }.onSuccess { (categories, items) ->
                _state.value = _state.value.copy(categories = categories, objects = items, loading = false)
            }.onFailure {
                _state.value = _state.value.copy(loading = false, error = "Keşif içeriği şu anda yüklenemedi.")
            }
        }
    }

    suspend fun findObject(id: String) = repository.objectById(id)
    fun relatedObjects(item: ExploreObject): List<ExploreObject> = item.relatedIds.mapNotNull(ExploreCatalog::get)
}
