package com.example.ternaku.data.remote

import com.example.ternaku.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ----- Auth -----
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    // ----- Hewan (butuh token JWT) -----
    @GET("hewan")
    suspend fun getHewan(): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<HewanResponse>

    @POST("hewan")
    suspend fun createHewan(@Body body: HewanRequest): Response<HewanResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body body: HewanRequest
    ): Response<HewanResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<BaseResponse>
}