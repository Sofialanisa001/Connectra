package com.example.connectra.ui.feed

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectra.data.model.PublicacionConDetalles
import com.example.connectra.data.repository.PublicacionRepository
import kotlinx.coroutines.launch

class FeedViewModel(
    private val publicacionRepository: PublicacionRepository
) : ViewModel() {
    private val _publicaciones = MutableLiveData<List<PublicacionConDetalles>>()
    val publicaciones: LiveData<List<PublicacionConDetalles>> = _publicaciones

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        cargarPublicaciones()
    }

    // Función para obtener los datos
    private fun cargarPublicaciones() {
        viewModelScope.launch {
            try {
                _isLoading.value = true // Mostrar spinner de carga
                _error.value = null     // Limpiar errores previos

                val lista = publicacionRepository.getPublicacionesConDetalles()

                _publicaciones.value = lista
                _isLoading.value = false // Ocultar spinner

            } catch (e: Exception) {
                _isLoading.value = false // Ocultar spinner
                _error.value = "Error al cargar las publicaciones: ${e.message}"
            }
        }
    }

    fun refrescarPublicaciones() {
        cargarPublicaciones()
    }
}