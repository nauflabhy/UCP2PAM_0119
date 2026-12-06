package com.example.ucp2.data.model

data class RegisterResponse(
    val message: String,    // "Registrasi Berhasil"
    val data: User          // password sudah dihapus oleh backend
)