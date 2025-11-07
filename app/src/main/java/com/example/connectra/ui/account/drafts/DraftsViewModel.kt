package com.example.connectra.ui.account.drafts

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectra.data.model.PublicacionConDetalles
import com.example.connectra.data.repository.PublicacionRepository
import kotlinx.coroutines.launch

class DraftsViewModel(
    private val publicacionRepository: PublicacionRepository,
    private val loggedInUserId: Int
) : ViewModel() {

    private val _borradores = MutableLiveData<List<PublicacionConDetalles>>()
    val borradores: LiveData<List<PublicacionConDetalles>> = _borradores

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        cargarBorradores()
    }

    fun cargarBorradores() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _borradores.value = publicacionRepository.getBorradoresPorUsuario(loggedInUserId)
            } catch (e: Exception) {
                _error.value = "Error al cargar borradores: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun publicarBorrador(publicacion: PublicacionConDetalles) {
        viewModelScope.launch {
            try {
                publicacionRepository.publicarBorrador(publicacion.publicacion.id_publicacion)
                cargarBorradores()
            } catch (e: Exception) {
                _error.value = "Error al publicar: ${e.message}"
            }
        }
    }

    fun eliminarBorrador(publicacion: PublicacionConDetalles) {
        viewModelScope.launch {
            try {
                publicacionRepository.eliminarPublicacionLogicamente(publicacion.publicacion.id_publicacion)
                cargarBorradores()
            } catch (e: Exception) {
                _error.value = "Error al eliminar: ${e.message}"
            }
        }
    }
}