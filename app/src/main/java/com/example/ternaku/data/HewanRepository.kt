package com.example.ternaku.data.repository

import com.example.ternaku.data.parseValidationError
import com.example.ternaku.data.Resource
import com.example.ternaku.data.model.Hewan
import com.example.ternaku.data.model.HewanRequest
import com.example.ternaku.data.remote.ApiService
import com.example.ternaku.data.remote.RetrofitClient
import com.example.ternaku.data.local.TokenManager
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

class HewanRepository(
    private val tokenManager: TokenManager,
    private val api: ApiService = RetrofitClient.api
) {

    suspend fun getHewan(query: String? = null): Resource<List<Hewan>> {
        return try {
            val res = api.getHewan()
            val body = res.body()
            if (res.isSuccessful && body != null) {
                // Filter berdasarkan query (nama atau jenis) jika ada
                val filtered = if (query != null && !query.isBlank()) {
                    body.data.filter {
                        it.nama.lowercase().contains(query.lowercase()) ||
                            it.jenis.lowercase().contains(query.lowercase())
                    }
                } else {
                    body.data
                }
                Resource.Success(filtered)
            } else {
                handleError(res, body)
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server. Pastikan backend dan MySQL berjalan.")
        } catch (e: SocketTimeoutException) {
            Resource.Error("Request timeout. Coba lagi nanti.")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Terjadi kesalahan")
        }
    }

    suspend fun getHewanById(id: Int): Resource<Hewan?> {
        return try {
            val res = api.getHewanById(id)
            val body = res.body()
            if (res.isSuccessful && body != null && body.data != null) {
                Resource.Success(body.data)
            } else {
                handleError(res, body)
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server.")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Terjadi kesalahan")
        }
    }

    suspend fun createHewan(request: HewanRequest): Resource<Hewan> {
        return try {
            val res = api.createHewan(request)
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Resource.Success(body.data!!)
            } else {
                handleError(res, body)
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server.")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Terjadi kesalahan")
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Resource<Hewan> {
        return try {
            val res = api.updateHewan(id, request)
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Resource.Success(body.data!!)
            } else {
                handleError(res, body)
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server.")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Terjadi kesalahan")
        }
    }

    suspend fun deleteHewan(id: Int): Resource<Boolean> {
        return try {
            val res = api.deleteHewan(id)
            val body = res.body()
            if (res.isSuccessful) {
                Resource.Success(true)
            } else if (res.code() == 404) {
                Resource.Error("Data hewan tidak ditemukan.")
            } else {
                handleError(res, body)
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server.")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Terjadi kesalahan")
        }
    }


    private fun <T> handleError(res: Response<*>?, body: Any?): Resource<T> {
        val status = res?.code() ?: 0

        // 401/403: hapus token dan kembali ke login
        if (status == 401 || status == 403) {
            // TokenManager.clear() is suspend, but this is not a suspend function
            // We'll just clear the token locally and let the UI handle navigation
            RetrofitClient.token = null
            return Resource.Error("Sesi berakhir. Silakan login ulang.")
        }

        // 404: data tidak ditemukan
        if (status == 404) {
            return Resource.Error("Data hewan tidak ditemukan.")
        }

        // 500: kesalahan server
        if (status == 500) {
            return Resource.Error("Terjadi kesalahan di server. Coba lagi nanti.")
        }

        // 400: tampilkan validation errors
        if (status == 400 && body != null) {
            val errorMsg = parseValidationError(body)
            return Resource.Error(errorMsg)
        }

        // Error umum
        val message = when (status) {
            in 400..499 -> "Kesalahan klien (kode $status)"
            in 500..599 -> "Kesalahan server (kode $status)"
            else -> "Kesalahan (kode $status)"
        }
        return Resource.Error(message)
    }
}