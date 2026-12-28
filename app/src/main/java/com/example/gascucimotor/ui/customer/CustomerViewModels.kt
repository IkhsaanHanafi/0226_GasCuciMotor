package com.example.gascucimotor.ui.customer

import com.example.gascucimotor.data.model.Customer
import com.example.gascucimotor.data.model.CustomerBody
import com.example.gascucimotor.data.repository.CustomerRepository
import com.example.gascucimotor.ui.common.FormViewModel
import com.example.gascucimotor.ui.common.ListViewModel

class CustomerListViewModel(private val repo: CustomerRepository) : ListViewModel<Customer>() {
    override suspend fun fetch(query: String, filter: String?) = repo.list(query)
    override suspend fun removeItem(item: Customer) = repo.delete(item.id)
}

class CustomerFormViewModel(private val repo: CustomerRepository) : FormViewModel<Customer, CustomerBody>() {
    override suspend fun fetch(id: Int) = repo.get(id)
    override suspend fun create(body: CustomerBody) = repo.create(body)
    override suspend fun update(id: Int, body: CustomerBody) = repo.update(id, body)
}
