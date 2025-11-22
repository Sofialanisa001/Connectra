package com.example.connectra.ui.post_create

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectra.data.model.Imagen
import com.example.connectra.data.model.Publicacion
import com.example.connectra.data.repository.PublicacionRepository
import com.example.connectra.data.repository.UsuarioRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class PostCreationResult {
    object Success : PostCreationResult()
    data class Error(val message: String) : PostCreationResult()
}

class CreatePostViewModel(private val repository: PublicacionRepository, val userRepository: UsuarioRepository) : ViewModel() {

    private val _creationStatus = MutableLiveData<PostCreationResult>()
    val creationStatus: LiveData<PostCreationResult> = _creationStatus

    fun crearPublicacion(
        idUsuario: Int,
        titulo: String,
        descripcion: String?,
        estado: String,
        listaImagenes: List<Pair<ByteArray, String?>>
    ) {
        viewModelScope.launch {
            try {
                // obtener el usuario dueño de la publicación por id LOCAL
                val usuarioLocal = userRepository.findUserById(idUsuario)
                    ?: throw Exception("No se encontró usuario con id $idUsuario")

                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                // crear la publicación con id_local + id_remoto
                val publicacion = Publicacion(
                    id_publicacion = 0,
                    id_usuario = usuarioLocal.id_usuario,          // ID local Room
                    id_usuario_remoto = usuarioLocal.id_remoto,    // ID del servidor

                    titulo = titulo,
                    descripcion = descripcion,
                    estado = estado,
                    fecha_creacion = timestamp,
                    fecha_modificacion = timestamp,
                    sincronizado = false
                )

                // crear lista de imágenes
                val imagenes = listaImagenes.map { (bytes, desc) ->
                    Imagen(
                        id_publicacion = 0,
                        imagen = bytes,
                        descripcion = desc,
                        estado = "ACTIVO",
                        fecha_creacion = timestamp,
                        fecha_modificacion = timestamp
                    )
                }

                // guardar local
                repository.crearPublicacion(publicacion, imagenes)

                // subir al servidor solo si es PUBLICADO
                if (estado == "PUBLICADO") {
                    val idRemotoPub = repository.crearPublicacionEnServidor(publicacion)

                    if (idRemotoPub != null) {
                        for (img in imagenes) {
                            repository.crearImagenEnServidor(idRemotoPub, img)
                        }
                    }
                }

                _creationStatus.postValue(PostCreationResult.Success)

            } catch (e: Exception) {
                _creationStatus.postValue(PostCreationResult.Error(e.message ?: "Error al guardar"))
            }
        }
    }

}