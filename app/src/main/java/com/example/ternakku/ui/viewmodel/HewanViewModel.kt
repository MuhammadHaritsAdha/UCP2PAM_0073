package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class HewanUiState(
    val isLoading: Boolean = false,
    val allHewan: List<Hewan> = emptyList(),
    val filteredHewan: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val actionSuccessMessage: String? = null
)

class HewanViewModel(private val repo: TernakRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repo.getAllHewan()
                .onSuccess { list ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        allHewan = list,
                        filteredHewan = filterList(list, _uiState.value.searchQuery)
                    )
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            filteredHewan = filterList(_uiState.value.allHewan, query)
        )
    }

    private fun filterList(list: List<Hewan>, query: String): List<Hewan> {
        if (query.isBlank()) return list
        return list.filter {
            it.nama.contains(query, ignoreCase = true) ||
                    it.jenis.contains(query, ignoreCase = true) ||
                    it.status.contains(query, ignoreCase = true)
        }
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repo.getHewanById(id)
                .onSuccess { hewan -> _uiState.value = _uiState.value.copy(isLoading = false, selectedHewan = hewan) }
                .onFailure { err -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = err.message) }
        }
    }

    fun createHewan(request: HewanRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repo.createHewan(request)
                .onSuccess {
                    loadHewan()
                    _uiState.value = _uiState.value.copy(actionSuccessMessage = "Hewan berhasil ditambahkan")
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun updateHewan(id: Int, request: HewanRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repo.updateHewan(id, request)
                .onSuccess {
                    loadHewan()
                    _uiState.value = _uiState.value.copy(actionSuccessMessage = "Hewan berhasil diperbarui")
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun deleteHewan(id: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repo.deleteHewan(id)
                .onSuccess { msg ->
                    loadHewan()
                    _uiState.value = _uiState.value.copy(actionSuccessMessage = msg)
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null, actionSuccessMessage = null)
    }
}