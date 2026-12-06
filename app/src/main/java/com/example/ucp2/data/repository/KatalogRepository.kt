package com.example.ucp2.data.repository

import com.example.ucp2.data.model.Katalog
import com.example.ucp2.data.remote.ApiService

class KatalogRepository(
    private val apiService: ApiService
) {

    /** GET /hewan, daftar terbaru lebih dulu (diurutkan backend lewat createdAt DESC). */
    suspend fun getAll(): List<Katalog> =
        apiService.getHewan().data.orEmpty()

    /** GET /hewan/{id}. Backend membalas 404 kalau id tidak ada. */
    suspend fun getById(id: Int): Katalog =
        apiService.getHewanById(id).data
            ?: throw IllegalStateException("Data hewan kosong")

    /** POST /hewan. */
    suspend fun create(katalog: Katalog): Katalog =
        apiService.createHewan(katalog.toRequestBody()).data
            ?: throw IllegalStateException("Data hewan kosong")

    /** PUT /hewan/{id}. */
    suspend fun update(id: Int, katalog: Katalog): Katalog =
        apiService.updateHewan(id, katalog.toRequestBody()).data
            ?: throw IllegalStateException("Data hewan kosong")

    /** DELETE /hewan/{id}. Respons backend hanya success + message. */
    suspend fun delete(id: Int) {
        apiService.deleteHewan(id)
    }

    // id, createdAt, updatedAt diatur backend, jadi tidak ikut dikirim.
    // Gson membuang properti bernilai null, sehingga body request bersih.
    private fun Katalog.toRequestBody(): Katalog =
        copy(id = null, createdAt = null, updatedAt = null)
}