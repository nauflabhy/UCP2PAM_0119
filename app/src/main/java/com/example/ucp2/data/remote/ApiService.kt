package com.example.ucp2.data.remote

import com.example.ucp2.data.model.ApiResponse
import com.example.ucp2.data.model.Katalog
import com.example.ucp2.data.model.LoginRequest
import com.example.ucp2.data.model.LoginResponse
import com.example.ucp2.data.model.RegisterRequest
import com.example.ucp2.data.model.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    // ---------- AUTH (tanpa token) ----------
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    // ---------- HEWAN / KATALOG (wajib token, ditempel AuthInterceptor) ----------
    @GET("hewan")
    suspend fun getHewan(): ApiResponse<List<Katalog>>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): ApiResponse<Katalog>

    @POST("hewan")
    suspend fun createHewan(@Body body: Katalog): ApiResponse<Katalog>

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: Katalog): ApiResponse<Katalog>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): ApiResponse<Any>
}