package com.example.ucp2.data.model

import com.google.gson.annotations.SerializedName

data class Katalog(
    val id: Int? = null,   // null saat membuat data baru
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,   // format "YYYY-MM-DD"
    val harga: Int,
    val status: String = "tersedia",    // "tersedia" atau "terjual"
    val createdAt: String? = null,
    val updatedAt: String? = null
)