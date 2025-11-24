package com.example.connectra.ui.account.edit_posts

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectra.data.model.PublicacionConDetalles
import com.example.connectra.data.repository.PublicacionRepository
import kotlinx.coroutines.launch
import com.example.connectra.data.model.Imagen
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
                e.printStackTrace()
            }
        }
    }


    fun actualizarPublicacion(
        titulo: String, descripcion: String?, estado: String, listaFotoItems: List<FotoItem>
    ) {
        viewModelScope.launch {
            try {
                val publicacionActual = _publicacion.value?.publicacion ?: return@launch
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                val (pubActualizada, imagenesParaRepo) = withContext(Dispatchers.IO) {
                    val pub = publicacionActual.copy(
                        titulo = titulo,
                        descripcion = descripcion,
                        estado = estado,
                        fecha_modificacion = timestamp,
                        sincronizado = false
                    )

                    // Procesar imágenes (Bitmaps a Bytes)
                    val imgs = listaFotoItems.map { item ->
                        val stream = ByteArrayOutputStream()
                        item.bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
                        Imagen(
                            id_imagen = item.id_imagen,
                            id_publicacion = publicacionId,
                            imagen = stream.toByteArray(),
                            descripcion = item.descripcion,
                            estado = "ACTIVO",
                            fecha_creacion = item.fecha_creacion ?: timestamp,
                            fecha_modificacion = timestamp
                        )
                    }
                    Pair(pub, imgs)
                }

                // Guardar en Room
                publicacionRepository.actualizarPublicacion(pubActualizada, imagenesParaRepo)

                _updateStatus.postValue(PostUpdateResult.Success)

                // Sincronizar en segundo plano
                if (estado == "PUBLICADO") {
                    try { publicacionRepository.syncPendientes() } catch (e: Exception) { e.printStackTrace() }
                }

            } catch (e: Exception) {
                _updateStatus.postValue(PostUpdateResult.Error(e.message ?: "Error"))
            }
        }
    }
}