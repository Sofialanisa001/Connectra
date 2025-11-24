package com.example.connectra.ui.post_detail

import android.util.Log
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
                _publicacion.value = publicacionRepository.getPublicacionPorId(publicacionId)

                recargarContadoresVotos()

                _votoUsuario.value = votoRepository.getVotoPublicacion(publicacionId, ID_USUARIO_ACTUAL)
                _isFavorito.value = favoritoRepository.isFavorito(publicacionId, ID_USUARIO_ACTUAL)

                recargarComentarios()
                recargarContadorComentarios()

                try {
                    favoritoRepository.syncPendientes()

                } catch (e: Exception) {
                    e.printStackTrace()
                }

            } catch (e: Exception) {
                _error.value = "Error al cargar los datos: ${e.message}"
            }
        }
    }

    private suspend fun recargarComentarios() {
        val comentariosRaiz = comentarioRepository.getComentariosRaiz(publicacionId)
        for (ccu in comentariosRaiz) {
            ccu.cargarDatosVotos()
            ccu.hasChildren = comentarioRepository.getRespuestasCount(ccu.comentario.id_comentario) > 0
            ccu.nivel = 0
            ccu.areRepliesVisible = false
        }
        _comentarios.value = comentariosRaiz
    }

    private suspend fun recargarContadoresVotos() {
        _likeCount.value = votoRepository.getLikesPublicacion(publicacionId)
        _dislikeCount.value = votoRepository.getDislikesPublicacion(publicacionId)
    }

    private suspend fun recargarContadorComentarios() {
        _totalComentarioCount.value = comentarioRepository.getComentarioCountForPublicacion(publicacionId)
    }

    fun agregarComentario(texto: String) {
        viewModelScope.launch {
            val nuevoComentario = Comentario(
                id_publicacion = publicacionId,
                id_usuario = ID_USUARIO_ACTUAL,
                id_padre = null,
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

            cargarRespuestas(comentarioPadre)

            recargarContadorComentarios()
        }
    }

    fun cargarRespuestas(comentarioPadre: ComentarioConUsuario) {
        viewModelScope.launch {
            val currentList = _comentarios.value ?: return@launch
            val parentIndex = currentList.indexOfFirst { it.comentario.id_comentario == comentarioPadre.comentario.id_comentario }
            if (parentIndex == -1) return@launch

            val oldDescendantsMap = currentList
                .drop(parentIndex + 1)
                .takeWhile { it.nivel > comentarioPadre.nivel }
                .associateBy { it.comentario.id_comentario }

            val newReplies = comentarioRepository.getRespuestas(comentarioPadre.comentario.id_comentario)

            val newDescendants = mutableListOf<ComentarioConUsuario>()

            for (reply in newReplies) {
                val oldItem = oldDescendantsMap[reply.comentario.id_comentario]

                reply.cargarDatosVotos()
                reply.hasChildren = comentarioRepository.getRespuestasCount(reply.comentario.id_comentario) > 0
                reply.nivel = comentarioPadre.nivel + 1

                if (oldItem != null) {
                    reply.areRepliesVisible = oldItem.areRepliesVisible
                } else {
                    reply.areRepliesVisible = false
                }

                newDescendants.add(reply)

                if (reply.areRepliesVisible) {
                    val childrenOfThisReply = currentList
                        .dropWhile { it.comentario.id_comentario != reply.comentario.id_comentario }
                        .drop(1)
                        .takeWhile { it.nivel > reply.nivel }

                    newDescendants.addAll(childrenOfThisReply)
                }
            }

            val newList = mutableListOf<ComentarioConUsuario>()

            newList.addAll(currentList.take(parentIndex))

            val updatedParent = currentList[parentIndex].shallowCopy()
            updatedParent.areRepliesVisible = true
            updatedParent.hasChildren = newReplies.isNotEmpty()
            newList.add(updatedParent)

            newList.addAll(newDescendants)

            newList.addAll(currentList.drop(parentIndex + 1 + oldDescendantsMap.size))

            _comentarios.value = newList
        }
    }

    fun ocultarRespuestas(comentarioPadre: ComentarioConUsuario) {
        viewModelScope.launch {
            val currentList = _comentarios.value ?: return@launch
            val parentIndex = currentList.indexOfFirst { it.comentario.id_comentario == comentarioPadre.comentario.id_comentario }
            if (parentIndex == -1) return@launch

            val newList = mutableListOf<ComentarioConUsuario>()

            newList.addAll(currentList.take(parentIndex))

            val updatedParent = currentList[parentIndex].shallowCopy()
            updatedParent.areRepliesVisible = false
            newList.add(updatedParent)

            var i = parentIndex + 1
            while (i < currentList.size && currentList[i].nivel > comentarioPadre.nivel) {
                i++
            }

            newList.addAll(currentList.drop(i))

            _comentarios.value = newList
        }
    }

    private suspend fun ComentarioConUsuario.cargarDatosVotos() {
        //this.likeCount = votoRepository.getLikesComentario(this.comentario.id_comentario)
        this.likeCount = votoRepository.getLikesComentario(this.comentario.id_comentario)
        this.dislikeCount = votoRepository.getDislikesComentario(this.comentario.id_comentario)
        this.userVote = votoRepository.getVotoComentario(this.comentario.id_comentario, ID_USUARIO_ACTUAL)
    }

    /*fun togglePostVoto(publicacionId: Int, tipoVoto: String) {
        viewModelScope.launch {

            val votoActual = votoRepository.getVotoPublicacion(publicacionId, loggedInUserId)

            val nuevoVoto: Voto = when {
                votoActual == null -> Voto(
                    id_usuario = loggedInUserId,
                    id_publicacion = publicacionId,
                    id_comentario = null,
                    target = "PUBLICACION",
                    tipo = tipoVoto,
                    estado = "ACTIVO",
                    sincronizado = false,
                    estado_local = "CREADO"
                )

                votoActual.tipo == tipoVoto && votoActual.estado == "ACTIVO" ->
                    votoActual.copy(
                        estado = "INACTIVO",
                        sincronizado = false,
                        estado_local = "ELIMINADO"
                    )

                else ->
                    votoActual.copy(
                        tipo = tipoVoto,
                        estado = "ACTIVO",
                        sincronizado = false,
                        estado_local = "ACTUALIZADO"
                    )
            }

            // Guardar en local inmediatamente
            votoRepository.upsertVoto(nuevoVoto)

            // Enviar al servidor
            val enviado = votoRepository.enviarVotoAlServidor(nuevoVoto)

            if (enviado) {

                if (nuevoVoto.estado == "INACTIVO") {
                    // Borrar local sí o sí
                    votoRepository.borrarVotoPublicacion(loggedInUserId, publicacionId)
                    _votoUsuario.value = null
                } else {
                    // Obtener ID asignado por Room
                    val votoFinal = votoRepository.getVotoPublicacion(publicacionId, loggedInUserId)
                    votoFinal?.let { votoRepository.marcarComoSincronizado(it.id_voto) }
                    _votoUsuario.value = votoFinal
                }
            }

            // SIEMPRE refrescar contadores al final
            recargarContadoresVotos()
        }
    }*/

    fun togglePostVoto(publicacionId: Int, tipoVoto: String) {
        viewModelScope.launch {

            // obtener el voto actual
            val votoActual = votoRepository.getVotoPublicacion(publicacionId, loggedInUserId)

            val nuevoVoto: Voto = when {

                // si no existe el voto se crea
                votoActual == null -> Voto(
                    id_usuario = loggedInUserId,
                    id_publicacion = publicacionId,
                    id_comentario = null,
                    target = "PUBLICACION",
                    tipo = tipoVoto,        // LIKE / DISLIKE
                    estado = "ACTIVO",
                    sincronizado = false,
                    estado_local = "CREADO"
                )

                // EXISTE y el mismo tipo se hace toggle
                votoActual.tipo == tipoVoto && votoActual.estado == "ACTIVO" ->
                    votoActual.copy(
                        estado = "INACTIVO",
                        sincronizado = false,
                        estado_local = "ELIMINADO"
                    )

                // EXISTE pero cambia de tipo
                else ->
                    votoActual.copy(
                        tipo = tipoVoto,
                        estado = "ACTIVO",
                        sincronizado = false,
                        estado_local = "ACTUALIZADO"
                    )
            }


            //  ACTUALIZAR CONTADORES LOCALMENTE
            if (votoActual == null) {
                // Primer voto
                if (tipoVoto == "LIKE") publicacionRepository.incrementarLike(publicacionId)
                else publicacionRepository.incrementarDislike(publicacionId)

            } else if (votoActual.tipo == tipoVoto && votoActual.estado == "ACTIVO") {
                // se elimina
                if (tipoVoto == "LIKE") publicacionRepository.decrementarLike(publicacionId)
                else publicacionRepository.decrementarDislike(publicacionId)

            } else {
                // Cambió de tipo
                if (tipoVoto == "LIKE") {
                    publicacionRepository.incrementarLike(publicacionId)
                    publicacionRepository.decrementarDislike(publicacionId)
                } else {
                    publicacionRepository.incrementarDislike(publicacionId)
                    publicacionRepository.decrementarLike(publicacionId)
                }
            }
            // guardar localmente
            votoRepository.upsertVoto(nuevoVoto)

            // actualizar UI
            recargarContadoresVotos()

            // mandar al server
            val enviado = votoRepository.enviarVotoAlServidor(nuevoVoto)
            Log.d("Connectra", "Voto enviado al servidor: $enviado")
            Log.d("Connectra", "Voto enviado al servidor: $nuevoVoto")

            if (enviado) {
                val votoFinal = votoRepository.getVotoPublicacion(publicacionId, loggedInUserId)

                if (nuevoVoto.estado == "INACTIVO") {
                    if (votoFinal != null) {
                        votoRepository.borrarVotoPublicacion(loggedInUserId, publicacionId)
                        recargarContadoresVotos()
                    }
                } else {
                    votoFinal?.let {
                        votoRepository.marcarComoSincronizado(it.id_voto)
                    }
                }
            }
        }
    }

    fun toggleVoto(tipoVoto: String) {
        viewModelScope.launch {

            val votoActual = votoRepository.getVotoPublicacion(publicacionId, loggedInUserId)

            val nuevoVoto: Voto = when {
                votoActual == null -> Voto(
                    id_usuario = loggedInUserId,
                    id_publicacion = publicacionId,
                    id_comentario = null,
                    target = "PUBLICACION",
                    tipo = tipoVoto,
                    estado = "ACTIVO",
                    sincronizado = false,
                    estado_local = "CREADO"
                )

                votoActual.tipo == tipoVoto && votoActual.estado == "ACTIVO" ->
                    votoActual.copy(
                        estado = "INACTIVO",
                        sincronizado = false,
                        estado_local = "ELIMINADO"
                    )

                else ->
                    votoActual.copy(
                        tipo = tipoVoto,
                        estado = "ACTIVO",
                        sincronizado = false,
                        estado_local = "ACTUALIZADO"
                    )
            }

            //  ACTUALIZAR CONTADORES LOCALMENTE
            if (votoActual == null) {
                // Primer voto
                if (tipoVoto == "LIKE") publicacionRepository.incrementarLike(publicacionId)
                else publicacionRepository.incrementarDislike(publicacionId)

            } else if (votoActual.tipo == tipoVoto && votoActual.estado == "ACTIVO") {
                // se elimina
                if (tipoVoto == "LIKE") publicacionRepository.decrementarLike(publicacionId)
                else publicacionRepository.decrementarDislike(publicacionId)

            } else {
                // Cambió de tipo
                if (tipoVoto == "LIKE") {
                    publicacionRepository.incrementarLike(publicacionId)
                    publicacionRepository.decrementarDislike(publicacionId)
                } else {
                    publicacionRepository.incrementarDislike(publicacionId)
                    publicacionRepository.decrementarLike(publicacionId)
                }
            }

            // Guardar local
            votoRepository.upsertVoto(nuevoVoto)
            recargarContadoresVotos()

            // Enviar al servidor
            val enviado = votoRepository.enviarVotoAlServidor(nuevoVoto)

            if (enviado) {
                val votoFinal = votoRepository.getVotoPublicacion(publicacionId, loggedInUserId)

                if (nuevoVoto.estado == "INACTIVO") {
                    if (votoFinal != null) {
                        votoRepository.borrarVotoPublicacion(loggedInUserId, publicacionId)
                        recargarContadoresVotos()

                    }
                } else {
                    votoFinal?.let {
                        votoRepository.marcarComoSincronizado(it.id_voto)
                    }
                }
            }

            // Actualizar contadores visuales SIEMPRE
            recargarContadoresVotos()
        }
    }


    fun toggleFavorito() {
        viewModelScope.launch {
            val favoritoActual = favoritoRepository.getFavorito(publicacionId, ID_USUARIO_ACTUAL)
            val nuevoFavorito: Favorito

            if (favoritoActual == null) {
                nuevoFavorito = Favorito(
                    id_usuario = ID_USUARIO_ACTUAL,
                    id_publicacion = publicacionId,
                    estado = "ACTIVO",
                    sincronizado = false,
                    estado_local = "CREADO"
                )
            } else {
                val nuevoEstado = if (favoritoActual.estado == "ACTIVO") "INACTIVO" else "ACTIVO"
                nuevoFavorito = favoritoActual.copy(
                    estado = nuevoEstado,
                    sincronizado = false,
                    estado_local = "ACTUALIZADO"
                )
            }

            _isFavorito.value = (nuevoFavorito.estado == "ACTIVO")

            favoritoRepository.upsertFavorito(nuevoFavorito)
            recargarContadoresVotos()
        }
    }

    fun toggleComentarioVoto(comentarioId: Int, tipoVoto: String) {
        viewModelScope.launch {
            val votoActual = votoRepository.getVotoComentario(comentarioId, ID_USUARIO_ACTUAL)
            val nuevoVoto: Voto

            if (votoActual == null) {
                nuevoVoto = Voto(
                    id_usuario = loggedInUserId,
                    id_publicacion = publicacionId,
                    id_comentario = null,
                    target = "PUBLICACION",
                    tipo = tipoVoto,
                    estado = "ACTIVO",
                    sincronizado = false,
                    estado_local = "CREADO"
                )
            } else {
                if (votoActual.tipo == tipoVoto && votoActual.estado == "ACTIVO") {
                    nuevoVoto = votoActual.copy(estado = "INACTIVO")
                } else {
                    nuevoVoto = votoActual.copy(tipo = tipoVoto, estado = "ACTIVO")
                }
            }
            votoRepository.upsertVoto(nuevoVoto)

            val currentList = _comentarios.value ?: return@launch

            val likes = votoRepository.getLikesComentario(comentarioId)
            val dislikes = votoRepository.getDislikesComentario(comentarioId)

            val newList = currentList.map { ccu ->
                if (ccu.comentario.id_comentario == comentarioId) {
                    val newCCU = ccu.shallowCopy()
                    newCCU.likeCount = likes
                    newCCU.dislikeCount = dislikes
                    newCCU.userVote = nuevoVoto
                    newCCU
                } else {
                    ccu
                }
            }

            _comentarios.value = newList
        }
    }
    private fun getTimestampActual(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    }
}