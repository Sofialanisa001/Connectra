package com.example.connectra.ui.post_create

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectra.data.model.Imagen
import com.example.connectra.data.model.Publicacion
import com.example.connectra.data.repository.PublicacionRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class PostCreationResult {
    object Success : PostCreationResult()
    data class Error(val message: String) : PostCreationResult()
}

class CreatePostViewModel(private val repository: PublicacionRepository) : ViewModel() {

    private val _creationStatus = MutableLiveData<PostCreationResult>()
    val creationStatus: LiveData<PostCreationResult> = _creationStatus

    fun crearPublicacion(
        idUsuario: Int,
        titulo: String,
        descripcion: String?,
        estado: String, // "PUBLICADO" o "BORRADOR"
        listaImagenes: List<Pair<ByteArray, String?>> // Pair<ByteArray de la foto, Descripcion de la foto>
    ) {
        viewModelScope.launch {
            try {
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                // Crea el objeto
                val publicacion = Publicacion(
                    id_usuario = idUsuario,
                    titulo = titulo,
                    descripcion = descripcion,
                    estado = estado,
                    fecha_creacion = timestamp,
                    fecha_modificacion = timestamp
                )

                // Crea la lista de imagenes
                val imagenes = listaImagenes.map { (bytes, desc) ->
                    Imagen(
                        id_publicacion = 0, // Se asignara en el DAO
                        imagen = bytes,
                        descripcion = desc,
                        estado = "ACTIVO",
                        fecha_creacion = timestamp,
                        fecha_modificacion = timestamp
                    )
                }

                // Llama al repositorio para guardar todo
                repository.crearPublicacion(publicacion, imagenes)

                _creationStatus.postValue(PostCreationResult.Success)

            } catch (e: Exception) {
                _creationStatus.postValue(PostCreationResult.Error(e.message ?: "Error al guardar"))
            }
        }
    }
}