package com.example.connectra.ui.account.posts

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectra.data.model.PublicacionConDetalles
import com.example.connectra.data.repository.PublicacionRepository
import kotlinx.coroutines.launch
import com.example.connectra.data.model.Imagen
import com.example.connectra.data.model.Publicacion
import com.example.connectra.ui.common.FotoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class PostUpdateResult {
    object Success : PostUpdateResult()
    data class Error(val message: String) : PostUpdateResult()
}

class EditPostViewModel(
    private val publicacionRepository: PublicacionRepository,
    private val publicacionId: Int
) : ViewModel() {
    private val _publicacion = MutableLiveData<PublicacionConDetalles?>()
    val publicacion: LiveData<PublicacionConDetalles?> = _publicacion

    private val _updateStatus = MutableLiveData<PostUpdateResult>()
    val updateStatus: LiveData<PostUpdateResult> = _updateStatus

    init {
        if (publicacionId != -1) {
            loadPublicacion()
        }
    }

    private fun loadPublicacion() {
        viewModelScope.launch {
            try {
                _publicacion.value = publicacionRepository.getPublicacionPorId(publicacionId)
            } catch (e: Exception) {
            }
        }
    }


    fun actualizarPublicacion(
        titulo: String,
        descripcion: String?,
        estado: String, // "PUBLICADO" o "BORRADOR"
        listaFotoItems: List<FotoItem>
    ) {
        viewModelScope.launch {
            try {
                val publicacionActual = _publicacion.value?.publicacion
                if (publicacionActual == null) {
                    _updateStatus.postValue(PostUpdateResult.Error("No se pudo cargar la publicación original."))
                    return@launch
                }

                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                val (publicacionActualizada, imagenesParaRepo) = withContext(Dispatchers.IO) {

                    val pubActualizada = publicacionActual.copy(
                        titulo = titulo,
                        descripcion = descripcion,
                        estado = estado,
                        fecha_modificacion = timestamp
                    )

                    val imagenesDeUI = listaFotoItems.map { fotoItem ->
                        val outputStream = ByteArrayOutputStream()
                        fotoItem.bitmap.compress(Bitmap.CompressFormat.PNG, 90, outputStream)

                        Imagen(
                            id_imagen = fotoItem.id_imagen,
                            id_publicacion = publicacionId,
                            imagen = outputStream.toByteArray(),
                            descripcion = fotoItem.descripcion,
                            estado = "ACTIVO",
                            fecha_creacion = fotoItem.fecha_creacion,
                            fecha_modificacion = timestamp
                        )
                    }

                    Pair(pubActualizada, imagenesDeUI)
                }

                publicacionRepository.actualizarPublicacion(publicacionActualizada, imagenesParaRepo)

                _updateStatus.postValue(PostUpdateResult.Success)

            } catch (e: Exception) {
                _updateStatus.postValue(PostUpdateResult.Error(e.message ?: "Error al actualizar"))
            }
        }
    }
}