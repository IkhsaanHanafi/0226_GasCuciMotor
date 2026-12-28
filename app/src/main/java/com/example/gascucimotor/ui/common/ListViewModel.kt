package com.example.gascucimotor.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gascucimotor.data.model.MessageResponse
import com.example.gascucimotor.data.remote.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ListState<T>(
    val items: List<T> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val query: String = "",
    val filter: String? = null,
    val message: String? = null
)

/** Dasar semua layar daftar: memuat data, pencarian (debounce), hapus, dan pesan snackbar. */
abstract class ListViewModel<T> : ViewModel() {
    private val _state = MutableStateFlow(ListState<T>())
    val state: StateFlow<ListState<T>> = _state.asStateFlow()

    private var loadJob: Job? = null
    private var searchJob: Job? = null

    protected abstract suspend fun fetch(query: String, filter: String?): Resource<List<T>>
    protected open suspend fun removeItem(item: T): Resource<MessageResponse> = Resource.Error("Tidak didukung")

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = fetch(_state.value.query, _state.value.filter)) {
                is Resource.Success -> _state.update { it.copy(items = r.data, loading = false) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = r.message) }
            }
        }
    }

    fun setQuery(q: String) {
        _state.update { it.copy(query = q) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            load()
        }
    }

    fun setFilter(f: String?) {
        _state.update { it.copy(filter = f) }
        load()
    }

    fun delete(item: T) {
        viewModelScope.launch {
            when (val r = removeItem(item)) {
                is Resource.Success -> {
                    _state.update { it.copy(message = r.data.message ?: "Data dihapus") }
                    load()
                }
                is Resource.Error -> _state.update { it.copy(message = r.message) }
            }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }
}
