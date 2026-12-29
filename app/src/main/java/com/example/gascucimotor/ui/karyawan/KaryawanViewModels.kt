package com.example.gascucimotor.ui.karyawan

import com.example.gascucimotor.data.model.Karyawan
import com.example.gascucimotor.data.model.KaryawanBody
import com.example.gascucimotor.data.repository.KaryawanRepository
import com.example.gascucimotor.ui.common.FormViewModel
import com.example.gascucimotor.ui.common.ListViewModel

class KaryawanListViewModel(private val repo: KaryawanRepository) : ListViewModel<Karyawan>() {
    override suspend fun fetch(query: String, filter: String?) = repo.list(query)
    override suspend fun removeItem(item: Karyawan) = repo.delete(item.id)
}

class KaryawanFormViewModel(private val repo: KaryawanRepository) : FormViewModel<Karyawan, KaryawanBody>() {
    override suspend fun fetch(id: Int) = repo.get(id)
    override suspend fun create(body: KaryawanBody) = repo.create(body)
    override suspend fun update(id: Int, body: KaryawanBody) = repo.update(id, body)
}
