package com.example.gascucimotor.ui.layanan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gascucimotor.data.model.Layanan
import com.example.gascucimotor.data.model.LayananBody
import com.example.gascucimotor.data.remote.Resource
import com.example.gascucimotor.data.repository.LayananRepository
import com.example.gascucimotor.ui.common.ListState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LayananListViewModel(private val repo: LayananRepository) : ViewModel() {
    private val _state = MutableStateFlow(ListState<Layanan>())
    val state: StateFlow<ListState<Layanan>> = _state.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var keyword: String? = null

    fun load() {
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            when (val r = repo.list(keyword)) {
                is Resource.Success -> _state.value = ListState(items = r.data, loading = false)
                is Resource.Error -> _state.value = _state.value.copy(loading = false, error = r.message)
            }
        }
    }

    fun search(q: String) {
        keyword = q.takeIf { it.isNotBlank() }
        load()
    }

    fun delete(id: Int, onDone: () -> Unit) {
        viewModelScope.launch {
            when (val r = repo.delete(id)) {
                is Resource.Success -> {
                    _message.value = r.data.message ?: "Layanan dihapus"
                    load()
                    onDone()
                }
                is Resource.Error -> _message.value = r.message
            }
        }
    }

    fun clearMessage() { _message.value = null }
}

class LayananFormViewModel(private val repo: LayananRepository) : ViewModel() {
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _done = MutableStateFlow(false)
    val done: StateFlow<Boolean> = _done.asStateFlow()

    fun save(id: Int, body: LayananBody) {
        _loading.value = true
        viewModelScope.launch {
            val r = if (id == 0) repo.create(body) else repo.update(id, body)
            _loading.value = false
            when (r) {
                is Resource.Success -> _done.value = true
                is Resource.Error -> _message.value = r.message
            }
        }
    }

    fun clearMessage() { _message.value = null }
    fun consumeDone() { _done.value = false }
}

class LayananDetailViewModel(private val repo: LayananRepository) : ViewModel() {
    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _item = MutableStateFlow<Layanan?>(null)
    val item: StateFlow<Layanan?> = _item.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun load(id: Int) {
        _loading.value = true
        viewModelScope.launch {
            when (val r = repo.get(id)) {
                is Resource.Success -> { _item.value = r.data; _loading.value = false }
                is Resource.Error -> { _message.value = r.message; _loading.value = false }
            }
        }
    }

    fun clearMessage() { _message.value = null }
}