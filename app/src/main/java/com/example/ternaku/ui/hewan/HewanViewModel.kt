package com.example.ternaku.ui.hewan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternaku.data.Resource
import com.example.ternaku.data.model.Hewan
import com.example.ternaku.data.model.HewanRequest
import com.example.ternaku.data.repository.HewanRepository
import com.example.ternaku.data.local.TokenManager
import com.example.ternaku.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HewanUiState(
    val loading: Boolean = false,
    val list: List<Hewan> = emptyList(),
    val query: String = "",
    val error: String? = null,
    val pesan: String? = null,
    val statusSimpan: String? = null
) {
    val isEmpty: Boolean
        get() = list.isEmpty()
}

class HewanViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = HewanRepository(TokenManager(application))
    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()


    suspend fun loadHewanForEdit(id: Int): Hewan? {
        val result = repository.getHewanById(id)
        return if (result is Resource.Success) result.data else null
    }

    fun searchHewan(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        val currentState = _uiState.value
        viewModelScope.launch {
            val result = repository.getHewan(query)
            _uiState.value = currentState.copy(
                error = when (result) {
                    is Resource.Error -> result.message
                    else -> null
                },
                list = when (result) {
                    is Resource.Success -> result.data
                    else -> emptyList()
                }
            )
        }
    }

    fun refreshHewan() {
        val currentState = _uiState.value
        viewModelScope.launch {
            val result = repository.getHewan(currentState.query)
            _uiState.value = currentState.copy(
                error = when (result) {
                    is Resource.Error -> result.message
                    else -> null
                },
                list = when (result) {
                    is Resource.Success -> result.data
                    else -> emptyList()
                }
            )
        }
    }

    fun createHewan(request: HewanRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(statusSimpan = "Menyimpan...")
            val result = repository.createHewan(request)
            _uiState.value = when (result) {
                is Resource.Success -> {
                    val currentState = _uiState.value
                    currentState.copy(
                        list = currentState.list + result.data,
                        statusSimpan = null,
                        pesan = "Hewan berhasil disimpan"
                    )
                }
                is Resource.Error -> {
                    val currentState = _uiState.value
                    currentState.copy(
                        statusSimpan = null,
                        error = result.message
                    )
                }
            }
        }
    }

    fun updateHewan(id: Int, request: HewanRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(statusSimpan = "Memperbarui...")
            val result = repository.updateHewan(id, request)
            _uiState.value = when (result) {
                is Resource.Success -> {
                    val currentState = _uiState.value
                    // Ganti item di list yang sesuai
                    val updatedList = currentState.list.map { hewan ->
                        if (hewan.id == id) result.data else hewan
                    }
                    currentState.copy(
                        list = updatedList,
                        statusSimpan = null,
                        pesan = "Hewan berhasil diperbarui"
                    )
                }
                is Resource.Error -> {
                    val currentState = _uiState.value
                    currentState.copy(
                        statusSimpan = null,
                        error = result.message
                    )
                }
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(statusSimpan = "Menghapus...")
            val result = repository.deleteHewan(id)
            _uiState.value = when (result) {
                is Resource.Success -> {
                    val currentState = _uiState.value
                    val filteredList = currentState.list.filter { it.id != id }
                    currentState.copy(
                        list = filteredList,
                        statusSimpan = null,
                        pesan = "Hewan berhasil dihapus"
                    )
                }
                is Resource.Error -> {
                    val currentState = _uiState.value
                    currentState.copy(
                        statusSimpan = null,
                        error = result.message
                    )
                }
            }
        }
    }

}