package com.example.gascucimotor.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gascucimotor.data.remote.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormState<T>(
    val loading: Boolean = false,
    val item: T? = null,
    val saving: Boolean = false,
    val message: String? = null,
    val saved: Boolean = false
)

/** Dasar semua layar form tambah/ubah. id = 0 berarti data baru. */
abstract class FormViewModel<T, B> : ViewModel() {
    private val _state = MutableStateFlow(FormState<T>())
    val state: StateFlow<FormState<T>> = _state.asStateFlow()

    protected abstract suspend fun fetch(id: Int): Resource<T>
    protected abstract suspend fun create(body: B): Resource<T>
    protected abstract suspend fun update(id: Int, body: B): Resource<T>

    fun load(id: Int, force: Boolean = false) {
        if (id == 0 || (!force && _state.value.item != null)) return
        viewModelScope.launch {
            _state.update { it.copy(loading = it.item == null) }
            when (val r = fetch(id)) {
                is Resource.Success -> _state.update { it.copy(loading = false, item = r.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, message = r.message) }
            }
        }
    }

    fun save(id: Int, body: B) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            val r = if (id == 0) create(body) else update(id, body)
            when (r) {
                is Resource.Success -> _state.update { it.copy(saving = false, saved = true) }
                is Resource.Error -> _state.update { it.copy(saving = false, message = r.message) }
            }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }
}
