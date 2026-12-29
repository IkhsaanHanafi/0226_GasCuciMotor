package com.example.gascucimotor.ui.pesanan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gascucimotor.data.model.Karyawan
import com.example.gascucimotor.data.model.Layanan
import com.example.gascucimotor.data.model.Motor
import com.example.gascucimotor.data.model.Pesanan
import com.example.gascucimotor.data.model.PesananBody
import com.example.gascucimotor.data.remote.Resource
import com.example.gascucimotor.data.repository.KaryawanRepository
import com.example.gascucimotor.data.repository.LayananRepository
import com.example.gascucimotor.data.repository.MotorRepository
import com.example.gascucimotor.data.repository.PesananRepository
import com.example.gascucimotor.ui.common.ListState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ==================== LIST ====================
class PesananListViewModel(
    private val pesananRepo: PesananRepository,
    private val karyawanRepo: KaryawanRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ListState<Pesanan>())
    val state: StateFlow<ListState<Pesanan>> = _state.asStateFlow()

    private val _karyawan = MutableStateFlow<List<Karyawan>>(emptyList())
    val karyawan: StateFlow<List<Karyawan>> = _karyawan.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var keyword: String? = null
    private var status: String? = null

    fun load() {
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            when (val r = pesananRepo.list(keyword, status)) {
                is Resource.Success -> _state.value = ListState(items = r.data, loading = false)
                is Resource.Error -> _state.value = _state.value.copy(loading = false, error = r.message)
            }
        }
    }

    fun loadKaryawan() {
        viewModelScope.launch {
            when (val r = karyawanRepo.list(null)) {
                is Resource.Success -> _karyawan.value = r.data.filter { it.isAktif }
                is Resource.Error -> _message.value = r.message
            }
        }
    }

    fun search(q: String) {
        keyword = q.takeIf { it.isNotBlank() }
        load()
    }

    fun filterStatus(s: String?) {
        status = s
        load()
    }

    fun assignKaryawan(pesananId: Int, karyawanId: Int) {
        viewModelScope.launch {
            when (val r = pesananRepo.setKaryawan(pesananId, karyawanId)) {
                is Resource.Success -> {
                    _message.value = "Karyawan berhasil ditugaskan"
                    load()
                }
                is Resource.Error -> _message.value = r.message
            }
        }
    }

    fun clearMessage() { _message.value = null }
}

// ==================== DETAIL ====================
class PesananDetailViewModel(
    private val pesananRepo: PesananRepository,
    private val karyawanRepo: KaryawanRepository
) : ViewModel() {

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _pesanan = MutableStateFlow<Pesanan?>(null)
    val pesanan: StateFlow<Pesanan?> = _pesanan.asStateFlow()

    private val _karyawan = MutableStateFlow<List<Karyawan>>(emptyList())
    val karyawan: StateFlow<List<Karyawan>> = _karyawan.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun load(id: Int, isAdmin: Boolean) {
        _loading.value = true
        viewModelScope.launch {
            if (isAdmin) {
                when (val k = karyawanRepo.list(null)) {
                    is Resource.Success -> _karyawan.value = k.data.filter { it.isAktif }
                    is Resource.Error -> _message.value = k.message
                }
            }
            when (val r = pesananRepo.get(id)) {
                is Resource.Success -> _pesanan.value = r.data
                is Resource.Error -> _message.value = r.message
            }
            _loading.value = false
        }
    }

    fun assign(id: Int, karyawanId: Int) = viewModelScope.launch {
        when (val r = pesananRepo.setKaryawan(id, karyawanId)) {
            is Resource.Success -> {
                _pesanan.value = r.data
                _message.value = "Karyawan ditugaskan"
            }
            is Resource.Error -> _message.value = r.message
        }
    }

    fun setStatus(id: Int, status: String) = viewModelScope.launch {
        when (val r = pesananRepo.setStatus(id, status)) {
            is Resource.Success -> {
                _pesanan.value = r.data
                _message.value = "Status diperbarui"
            }
            is Resource.Error -> _message.value = r.message
        }
    }

    fun bayar(id: Int) = viewModelScope.launch {
        when (val r = pesananRepo.bayar(id)) {
            is Resource.Success -> {
                _pesanan.value = r.data
                _message.value = "Pembayaran lunas"
            }
            is Resource.Error -> _message.value = r.message
        }
    }

    fun clearMessage() { _message.value = null }
}

// ==================== FORM ====================
class PesananFormViewModel(
    private val pesananRepo: PesananRepository,
    private val motorRepo: MotorRepository,
    private val layananRepo: LayananRepository
) : ViewModel() {

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _done = MutableStateFlow(false)
    val done: StateFlow<Boolean> = _done.asStateFlow()

    private val _motors = MutableStateFlow<List<Motor>>(emptyList())
    val motors: StateFlow<List<Motor>> = _motors.asStateFlow()

    private val _layanan = MutableStateFlow<List<Layanan>>(emptyList())
    val layanan: StateFlow<List<Layanan>> = _layanan.asStateFlow()

    fun loadMaster() {
        viewModelScope.launch {
            (motorRepo.list(null) as? Resource.Success)?.let { _motors.value = it.data }
            (layananRepo.list(null) as? Resource.Success)?.let {
                _layanan.value = it.data.filter { l -> l.isAktif }
            }
        }
    }

    fun save(id: Int, body: PesananBody) {
        _loading.value = true
        viewModelScope.launch {
            val r = if (id == 0) pesananRepo.create(body) else pesananRepo.update(id, body)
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