package com.example.connectra.ui.post_detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectra.data.model.*
import com.example.connectra.data.repository.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetallePostViewModel(
    private val publicacionId: Int,
    private val loggedInUserId: Int,
    private val usuarioRepository: UsuarioRepository,
    private val publicacionRepository: PublicacionRepository,
    private val comentarioRepository: ComentarioRepository,
    private val votoRepository: VotoRepository,
    private val favoritoRepository: FavoritoRepository
) : ViewModel() {

    private val ID_USUARIO_ACTUAL = loggedInUserId

    private val _publicacion = MutableLiveData<PublicacionConDetalles?>()
    val publicacion: LiveData<PublicacionConDetalles?> = _publicacion

    private val _comentarios = MutableLiveData<List<ComentarioConUsuario>>()
    val comentarios: LiveData<List<ComentarioConUsuario>> = _comentarios

    private val _totalComentarioCount = MutableLiveData(0)
    val totalComentarioCount: LiveData<Int> = _totalComentarioCount

    private val _likeCount = MutableLiveData(0)
    val likeCount: LiveData<Int> = _likeCount

    private val _dislikeCount = MutableLiveData(0)
    val dislikeCount: LiveData<Int> = _dislikeCount

    private val _votoUsuario = MutableLiveData<Voto?>()
    val votoUsuario: LiveData<Voto?> = _votoUsuario

    private val _isFavorito = MutableLiveData(false)
    val isFavorito: LiveData<Boolean> = _isFavorito

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        cargarDatos()
    }

    private fun cargarDatos() {
        viewModelScope.launch {
            try {
                // Carga la publicación principal
                _publicacion.value = publicacionRepository.getPublicacionPorId(publicacionId)

                // Carga contadores de votos del post
                recargarContadoresVotos()

                // Carga el estado de voto y favorito del usuario para el post
                _votoUsuario.value = votoRepository.getVotoPublicacion(publicacionId, ID_USUARIO_ACTUAL)
                _isFavorito.value = favoritoRepository.isFavorito(publicacionId, ID_USUARIO_ACTUAL)

                recargarComentarios()

                recargarContadorComentarios()

            } catch (e: Exception) {
                _error.value = "Error al cargar los datos: ${e.message}"
            }
        }
    }

    // Carga los comentarios de la publicacion
    private suspend fun recargarComentarios() {
        val comentariosRaiz = comentarioRepository.getComentariosRaiz(publicacionId)
        for (ccu in comentariosRaiz) {
            ccu.cargarDatosVotos() // Carga votos
            ccu.hasChildren = comentarioRepository.getRespuestasCount(ccu.comentario.id_comentario) > 0
        }
        _comentarios.value = comentariosRaiz
    }

    // Contador de votos de la publicacion
    private suspend fun recargarContadoresVotos() {
        _likeCount.value = votoRepository.getLikesPublicacion(publicacionId)
        _dislikeCount.value = votoRepository.getDislikesPublicacion(publicacionId)
    }

    // Contador de comentarios de la publicacion
    private suspend fun recargarContadorComentarios() {
        _totalComentarioCount.value = comentarioRepository.getComentarioCountForPublicacion(publicacionId)
    }

    // Agregar comentario a la publicacion
    fun agregarComentario(texto: String) {
        viewModelScope.launch {
            val nuevoComentario = Comentario(
                id_publicacion = publicacionId,
                id_usuario = ID_USUARIO_ACTUAL,
                id_padre = null, // Es un comentario raíz
                comentario = texto,
                fecha_hora_creacion = getTimestampActual()
            )
            comentarioRepository.insertarComentario(nuevoComentario)

            recargarComentarios()
            recargarContadorComentarios()
        }
    }

    fun agregarRespuesta(comentarioPadre: ComentarioConUsuario, textoRespuesta: String) {
        viewModelScope.launch {
            val nuevaRespuesta = Comentario(
                id_publicacion = publicacionId,
                id_usuario = ID_USUARIO_ACTUAL,
                id_padre = comentarioPadre.comentario.id_comentario,
                comentario = textoRespuesta,
                fecha_hora_creacion = getTimestampActual()
            )
            comentarioRepository.insertarComentario(nuevaRespuesta)

            comentarioPadre.hasChildren = true

            cargarRespuestas(comentarioPadre)
            recargarContadorComentarios()
        }
    }

    fun cargarRespuestas(comentarioPadre: ComentarioConUsuario) {
        viewModelScope.launch {
            val respuestas = comentarioRepository.getRespuestas(comentarioPadre.comentario.id_comentario)
            for (ccu in respuestas) {
                ccu.cargarDatosVotos()
                ccu.hasChildren = comentarioRepository.getRespuestasCount(ccu.comentario.id_comentario) > 0
            }

            comentarioPadre.respuestas.clear()
            comentarioPadre.respuestas.addAll(respuestas)
            comentarioPadre.areRepliesVisible = true

            _comentarios.value = _comentarios.value
        }
    }

    fun ocultarRespuestas(comentarioPadre: ComentarioConUsuario) {
        comentarioPadre.respuestas.clear()
        comentarioPadre.areRepliesVisible = false
        _comentarios.value = _comentarios.value
    }

    // Votos de los comentarios
    private suspend fun ComentarioConUsuario.cargarDatosVotos() {
        this.likeCount = votoRepository.getLikesComentario(this.comentario.id_comentario)
        this.dislikeCount = votoRepository.getDislikesComentario(this.comentario.id_comentario)
        this.userVote = votoRepository.getVotoComentario(this.comentario.id_comentario, ID_USUARIO_ACTUAL)
    }

    // Busqueda de comentario por ID
    private fun findCommentById(list: List<ComentarioConUsuario>, id: Int): ComentarioConUsuario? {
        for (ccu in list) {
            if (ccu.comentario.id_comentario == id) {
                return ccu
            }
            val foundInReply = findCommentById(ccu.respuestas, id)
            if (foundInReply != null) {
                return foundInReply
            }
        }
        return null
    }

    // Click votos publicacion
    fun toggleVoto(tipoVoto: String) {
        viewModelScope.launch {
            val votoActual = votoRepository.getVotoPublicacion(publicacionId, ID_USUARIO_ACTUAL)
            val nuevoVoto: Voto

            if (votoActual == null) {
                nuevoVoto = Voto(
                    id_usuario = ID_USUARIO_ACTUAL,
                    id_publicacion = publicacionId,
                    id_comentario = null,
                    tipo = tipoVoto,
                    estado = "ACTIVO"
                )
            } else {
                if (votoActual.tipo == tipoVoto && votoActual.estado == "ACTIVO") {
                    nuevoVoto = votoActual.copy(estado = "INACTIVO")
                } else {
                    nuevoVoto = votoActual.copy(tipo = tipoVoto, estado = "ACTIVO")
                }
            }

            votoRepository.upsertVoto(nuevoVoto)
            _votoUsuario.value = nuevoVoto
            recargarContadoresVotos()
        }
    }

    // Click fav
    fun toggleFavorito() {
        viewModelScope.launch {
            val favoritoActual = favoritoRepository.getFavorito(publicacionId, ID_USUARIO_ACTUAL)
            val nuevoFavorito: Favorito

            if (favoritoActual == null) {
                nuevoFavorito = Favorito(
                    id_usuario = ID_USUARIO_ACTUAL,
                    id_publicacion = publicacionId,
                    estado = "ACTIVO"
                )
            } else {
                if (favoritoActual.estado == "ACTIVO") {
                    nuevoFavorito = favoritoActual.copy(estado = "INACTIVO")
                } else {
                    nuevoFavorito = favoritoActual.copy(estado = "ACTIVO")
                }
            }

            favoritoRepository.upsertFavorito(nuevoFavorito)
            _isFavorito.value = (nuevoFavorito.estado == "ACTIVO")
        }
    }

    // Click votos comentarios
    fun toggleComentarioVoto(comentarioId: Int, tipoVoto: String) {
        viewModelScope.launch {
            val votoActual = votoRepository.getVotoComentario(comentarioId, ID_USUARIO_ACTUAL)
            val nuevoVoto: Voto

            if (votoActual == null) {
                nuevoVoto = Voto(
                    id_usuario = ID_USUARIO_ACTUAL,
                    id_publicacion = null,
                    id_comentario = comentarioId,
                    tipo = tipoVoto,
                    estado = "ACTIVO"
                )
            } else {
                if (votoActual.tipo == tipoVoto && votoActual.estado == "ACTIVO") {
                    nuevoVoto = votoActual.copy(estado = "INACTIVO")
                } else {
                    nuevoVoto = votoActual.copy(tipo = tipoVoto, estado = "ACTIVO")
                }
            }
            votoRepository.upsertVoto(nuevoVoto)

            val listaActual = _comentarios.value
            if (listaActual != null) {
                val comentarioAfectado = findCommentById(listaActual, comentarioId)
                if (comentarioAfectado != null) {
                    comentarioAfectado.cargarDatosVotos()
                    _comentarios.value = listaActual
                } else {
                    recargarComentarios()
                }
            }
        }
    }

    private fun getTimestampActual(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    }
}