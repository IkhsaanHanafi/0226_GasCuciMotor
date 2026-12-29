package com.example.gascucimotor.ui.motor

import androidx.lifecycle.viewModelScope
import com.example.gascucimotor.data.model.Customer
import com.example.gascucimotor.data.model.Motor
import com.example.gascucimotor.data.model.MotorBody
import com.example.gascucimotor.data.remote.Resource
import com.example.gascucimotor.data.repository.CustomerRepository
import com.example.gascucimotor.data.repository.MotorRepository
import com.example.gascucimotor.ui.common.FormViewModel
import com.example.gascucimotor.ui.common.ListViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MotorListViewModel(private val repo: MotorRepository) : ListViewModel<Motor>() {
    override suspend fun fetch(query: String, filter: String?) = repo.list(query)
    override suspend fun removeItem(item: Motor) = repo.delete(item.id)
}

class MotorFormViewModel(
    private val repo: MotorRepository,
    private val customerRepo: CustomerRepository
) : FormViewModel<Motor, MotorBody>() {

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers.asStateFlow()

    /** Hanya dipanggil Admin: daftar customer untuk memilih pemilik motor. */
    fun loadCustomers() {
        viewModelScope.launch {
            val r = customerRepo.list(null)
            if (r is Resource.Success) _customers.value = r.data
        }
    }

    override suspend fun fetch(id: Int) = repo.get(id)
    override suspend fun create(body: MotorBody) = repo.create(body)
    override suspend fun update(id: Int, body: MotorBody) = repo.update(id, body)
}
