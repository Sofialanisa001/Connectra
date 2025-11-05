package com.example.connectra.ui.busqueda

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectra.data.model.PublicacionConDetalles
import com.example.connectra.data.repository.PublicacionRepository
import kotlinx.coroutines.launch

class BusquedaViewModel(
    private val publicacionRepository: PublicacionRepository
) : ViewModel() {

    private val _publicaciones = MutableLiveData<List<PublicacionConDetalles>>()
    val publicaciones: LiveData<List<PublicacionConDetalles>> = _publicaciones

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun buscar(query: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null

                val resultados = publicacionRepository.buscarPublicaciones(query)

                _publicaciones.value = resultados
                _isLoading.value = false
            } catch (e: Exception) {
                _isLoading.value = false
                _error.value = "Error en la búsqueda: ${e.message}"
            }
        }
    }
}