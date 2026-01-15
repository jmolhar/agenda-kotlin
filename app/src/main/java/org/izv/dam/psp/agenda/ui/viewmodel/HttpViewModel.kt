package org.izv.dam.psp.agenda.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.izv.dam.psp.agenda.model.repository.HttpRepository

class HttpViewModel(private val repository: HttpRepository) : ViewModel() {

    private val _response = MutableStateFlow("")
    val response = _response.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun makeRequest(url: String) {
        if (url.isBlank()) {
            _error.value = "La URL no puede estar vacía"
            return
        }

        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                _response.value = ""

                val result = repository.makeGetRequest(url)

                result.fold(
                    onSuccess = { data ->
                        _response.value = data
                    },
                    onFailure = { exception ->
                        _error.value = exception.localizedMessage ?: "Error desconocido"
                    }
                )
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}