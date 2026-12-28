package com.example.gascucimotor.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gascucimotor.data.remote.Resource
import com.example.gascucimotor.data.repository.AuthRepository
import com.example.gascucimotor.util.isDigits
import com.example.gascucimotor.util.isEmail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val loading: Boolean = false,
    val message: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val loggedIn: Boolean = false,
    val registered: Boolean = false
)

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        val errors = mutableMapOf<String, String>()
        if (email.isBlank()) errors["email"] = "Email wajib diisi"
        else if (!isEmail(email.trim())) errors["email"] = "Format email tidak valid"
        if (password.isEmpty()) errors["password"] = "Password wajib diisi"
        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors) }
            return
        }
        _state.update { it.copy(loading = true, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            when (val r = repo.login(email.trim(), password)) {
                is Resource.Success -> _state.update { it.copy(loading = false, loggedIn = true) }
                is Resource.Error -> _state.update { it.copy(loading = false, message = r.message) }
            }
        }
    }

    fun register(nama: String, email: String, noHp: String, alamat: String, password: String) {
        val errors = mutableMapOf<String, String>()
        if (nama.isBlank()) errors["nama"] = "Nama wajib diisi"
        if (email.isBlank()) errors["email"] = "Email wajib diisi"
        else if (!isEmail(email.trim())) errors["email"] = "Format email tidak valid"
        if (noHp.isNotBlank() && !isDigits(noHp.trim())) errors["no_hp"] = "No HP hanya boleh berisi angka"
        if (password.length < 6) errors["password"] = "Password minimal 6 karakter"
        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors) }
            return
        }
        _state.update { it.copy(loading = true, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            when (val r = repo.register(nama.trim(), email.trim(), noHp.trim(), alamat.trim(), password)) {
                is Resource.Success -> _state.update { it.copy(loading = false, registered = true) }
                is Resource.Error -> _state.update { it.copy(loading = false, message = r.message) }
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.logout()
            onDone()
        }
    }

    fun consumeFlags() {
        _state.update { it.copy(loggedIn = false, registered = false) }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }
}
