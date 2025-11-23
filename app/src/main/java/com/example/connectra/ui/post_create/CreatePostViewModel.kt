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

class CreatePostViewModel(
    private val repository: PublicacionRepository,
    private val userRepository: UsuarioRepository
) : ViewModel() {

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
                val usuarioLocal = userRepository.findUserById(idUsuario)
                    ?: throw Exception("No se encontró usuario con id $idUsuario")

                val timestamp = SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
                ).format(Date())

                val publicacion = Publicacion(
                    id_publicacion = 0,
                    id_usuario = usuarioLocal.id_usuario,           // ID local
                    id_usuario_remoto = usuarioLocal.id_remoto,     // ID remoto del usuario
                    titulo = titulo,
                    descripcion = descripcion,
                    estado = estado,
                    fecha_creacion = timestamp,
                    fecha_modificacion = timestamp,
                    sincronizado = false
                )

                val imagenes = listaImagenes.map { (bytes, desc) ->
                    Imagen(
                        id_imagen = 0,
                        id_publicacion = 0,
                        imagen = bytes,
                        descripcion = desc,
                        estado = "ACTIVO",
                        fecha_creacion = timestamp,
                        fecha_modificacion = timestamp
                    )
                }

                // Si NO hay internet o es borrador solo guardar local
                if (estado != "PUBLICADO" || usuarioLocal.id_remoto == null) {
                    repository.crearPublicacion(publicacion, imagenes)
                    _creationStatus.postValue(PostCreationResult.Success)
                    return@launch
                }

                // Subir publicación al servidor
                val idRemotoPub = repository.crearPublicacionEnServidor(publicacion)

                if (idRemotoPub != null) {

                    // Subir imágenes al servidor
                    for (img in imagenes) {
                        repository.crearImagenEnServidor(idRemotoPub, img)
                    }

                    // Guardar la publicación local con ID remoto correcto
                    repository.reemplazarPublicacionLocalConRemota(
                        idLocal = publicacion.id_publicacion,
                        idRemoto = idRemotoPub,
                        titulo = publicacion.titulo,
                        descripcion = publicacion.descripcion,
                        estado = "PUBLICADO",
                        fecha = publicacion.fecha_creacion
                    )


                    _creationStatus.postValue(PostCreationResult.Success)
                    return@launch
                }

                //  si falló la subida se guarda como pendiente
                repository.crearPublicacion(publicacion, imagenes)
                _creationStatus.postValue(PostCreationResult.Success)

            } catch (e: Exception) {
                _creationStatus.postValue(
                    PostCreationResult.Error(e.message ?: "Error al guardar")
                )
            }
        }
    }

    fun debugUsuarioActual(id: Int) {
        viewModelScope.launch {
            try {
                userRepository.debugUsuarioActual(id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
