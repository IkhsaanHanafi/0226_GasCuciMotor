package com.example.gascucimotor.ui.laporan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gascucimotor.data.local.ReportFileStore
import com.example.gascucimotor.data.model.LaporanHarian
import com.example.gascucimotor.data.remote.Resource
import com.example.gascucimotor.data.repository.LaporanRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

data class LaporanState(
    val tanggal: String = LocalDate.now().toString(),
    val loading: Boolean = false,
    val data: LaporanHarian? = null,
    val error: String? = null,
    val message: String? = null
)

class LaporanViewModel(
    private val repo: LaporanRepository,
    private val files: ReportFileStore
) : ViewModel() {
    private val _state = MutableStateFlow(LaporanState())
    val state: StateFlow<LaporanState> = _state.asStateFlow()

    fun setTanggal(t: String) {
        _state.update { it.copy(tanggal = t) }
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = repo.harian(_state.value.tanggal)) {
                is Resource.Success -> _state.update { it.copy(loading = false, data = r.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, data = null, error = r.message) }
            }
        }
    }

    fun export() {
        val data = _state.value.data ?: return
        viewModelScope.launch {
            val msg = withContext(Dispatchers.IO) {
                try {
                    "Laporan disimpan: ${files.save(data).name}"
                } catch (e: Exception) {
                    "Gagal mengekspor: ${e.message}"
                }
            }
            _state.update { it.copy(message = msg) }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }
}

data class ReportFilesState(
    val files: List<File> = emptyList(),
    val selectedName: String? = null,
    val content: String? = null,
    val error: String? = null
)

class ReportFilesViewModel(private val files: ReportFileStore) : ViewModel() {
    private val _state = MutableStateFlow(ReportFilesState())
    val state: StateFlow<ReportFilesState> = _state.asStateFlow()

    fun refresh() {
        _state.update { it.copy(files = files.list()) }
    }

    fun open(name: String) {
        when (val r = files.read(name)) {
            is Resource.Success -> _state.update { it.copy(selectedName = name, content = r.data, error = null) }
            is Resource.Error -> _state.update { it.copy(selectedName = name, content = null, error = r.message) }
        }
    }

    fun close() {
        _state.update { it.copy(selectedName = null, content = null, error = null) }
    }
}
