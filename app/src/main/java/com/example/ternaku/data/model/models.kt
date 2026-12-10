package com.example.ternaku.data.model

// ----- Auth -----
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class RegisterResponse(
    val message: String,
    val data: UserData?
)

data class UserData(
    val id: String,
    val username: String,
    val email: String?
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserDto
)

data class UserDto(
    val id: String,
    val username: String
)

// ----- Hewan -----
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Long,
    val status: String
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Long,
    val status: String
)

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Hewan>
)

data class HewanResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan?
)

data class BaseResponse(
    val success: Boolean,
    val message: String
)