package com.example.ternaku.data.repository

import com.example.ternaku.data.Resource
import com.example.ternaku.data.errorMessage
import com.example.ternaku.data.local.TokenManager
import com.example.ternaku.data.model.*
import com.example.ternaku.data.remote.ApiService
import com.example.ternaku.data.remote.RetrofitClient
import java.io.IOException

class AuthRepository(
    private val tokenManager: TokenManager,
    private val api: ApiService = RetrofitClient.api
) {

    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        return try {
            val res = api.login(LoginRequest(email, password))
            val body = res.body()
            if (res.isSuccessful && body != null) {
                tokenManager.saveSession(body.token, body.user.username)
                RetrofitClient.token = body.token
                Resource.Success(body)
            } else {
                Resource.Error(res.errorMessage())
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server. Pastikan backend dan MySQL berjalan.")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Terjadi kesalahan")
        }
    }

    suspend fun register(
        username: String, email: String, password: String
    ): Resource<RegisterResponse> {
        return try {
            val res = api.register(RegisterRequest(username, email, password))
            val body = res.body()
            if (res.isSuccessful && body != null) Resource.Success(body)
            else Resource.Error(res.errorMessage())
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server. Pastikan backend dan MySQL berjalan.")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Terjadi kesalahan")
        }
    }

    suspend fun restoreSession(): Boolean {
        val saved = tokenManager.getToken()
        RetrofitClient.token = saved
        return !saved.isNullOrBlank()
    }

    suspend fun logout() {
        tokenManager.clear()
        RetrofitClient.token = null
    }
}