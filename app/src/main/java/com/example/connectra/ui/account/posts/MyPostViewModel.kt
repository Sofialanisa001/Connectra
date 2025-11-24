package com.example.connectra.ui.account.posts

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectra.data.model.Favorito
import com.example.connectra.data.model.PublicacionConDetalles
import com.example.connectra.data.model.Voto
import com.example.connectra.data.repository.ComentarioRepository
import com.example.connectra.data.repository.FavoritoRepository
import com.example.connectra.data.repository.PublicacionRepository
import com.example.connectra.data.repository.VotoRepository
import kotlinx.coroutines.launch

class MyPostViewModel(
    private val publicacionRepository: PublicacionRepository,
    private val votoRepository: VotoRepository,
    private val favoritoRepository: FavoritoRepository,
    private val comentarioRepository: ComentarioRepository,
    private val loggedInUserId: Int
) : ViewModel() {

    private val _publicaciones = MutableLiveData<List<PublicacionConDetalles>>()
    val publicaciones: LiveData<List<PublicacionConDetalles>> = _publicaciones

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        cargarPublicaciones(showLoading = true)
    }

    fun cargarPublicaciones(showLoading: Boolean = true) {
        viewModelScope.launch {
            if (showLoading) _isLoading.value = true
            try {
                val lista = publicacionRepository.getPublicacionesPorUsuario(loggedInUserId)

                for (pub in lista) {
                    pub.likeCount = votoRepository.getLikesPublicacion(pub.publicacion.id_publicacion)
                    pub.dislikeCount = votoRepository.getDislikesPublicacion(pub.publicacion.id_publicacion)
                    pub.comentarioCount = comentarioRepository.getComentarioCountForPublicacion(pub.publicacion.id_publicacion)
                    pub.userVote = votoRepository.getVotoPublicacion(pub.publicacion.id_publicacion, loggedInUserId)
                    pub.isFavorito = favoritoRepository.isFavorito(pub.publicacion.id_publicacion, loggedInUserId)
                }

                _publicaciones.value = lista
                if (showLoading) _isLoading.value = false
            } catch (e: Exception) {
                if (showLoading) _isLoading.value = false
                _error.value = "Error al cargar mis publicaciones: ${e.message}"
            }
        }
    }


    fun togglePostVoto(publicacionId: Int, tipoVoto: String) {
        viewModelScope.launch {

            // 1. Obtener el voto actual
            val votoActual = votoRepository.getVotoPublicacion(publicacionId, loggedInUserId)

            val nuevoVoto: Voto = when {

                // NO EXISTE voto → crear uno
                votoActual == null -> Voto(
                    id_usuario = loggedInUserId,
                    id_publicacion = publicacionId,
                    id_comentario = null,
                    target = "PUBLICACION",
                    tipo = tipoVoto,        // LIKE / DISLIKE
                    estado = "ACTIVO",      // crea voto
                    sincronizado = false,
                    estado_local = "CREADO"
                )

                // EXISTE y el mismo tipo (LIKE→LIKE o DISLIKE→DISLIKE)
                // => QUITAR VOTO
                votoActual.tipo == tipoVoto && votoActual.estado == "ACTIVO" ->
                    votoActual.copy(
                        estado = "INACTIVO", // <-- esto es lo que borra en el server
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

            // 2. Guardar localmente
            votoRepository.upsertVoto(nuevoVoto)

            // 3. Actualizar UI
            actualizarItemEnLista(publicacionId)

            // 4. Mandar al server
            val enviado = votoRepository.enviarVotoAlServidor(nuevoVoto)
            Log.d("Connectra", "Voto enviado al servidor: $enviado")
            Log.d("Connectra", "Voto enviado al servidor: $nuevoVoto")

            if (enviado) {
                // Leer nuevamente para obtener id_voto exacto
                val votoFinal = votoRepository.getVotoPublicacion(publicacionId, loggedInUserId)

                if (nuevoVoto.estado == "INACTIVO") {
                    // ❗ Si el SP borró el voto, bórralo también en LOCAL
                    if (votoFinal != null) {
                        // aun hay voto en local → eliminarlo
                        // necesitas agregar un DAO delete (te lo dejo abajo)
                        votoRepository.borrarVotoPublicacion(loggedInUserId, publicacionId)
                        actualizarItemEnLista(publicacionId)

                    }
                } else {
                    // Voto queda registrado, marcar sincronizado
                    votoFinal?.let {
                        votoRepository.marcarComoSincronizado(it.id_voto)
                    }
                }
            }
        }
    }

    fun togglePostFavorito(publicacionId: Int) {
        viewModelScope.launch {
            val favoritoActual = favoritoRepository.getFavorito(publicacionId, loggedInUserId)
            val nuevoFavorito: Favorito = if (favoritoActual == null) {
                Favorito(id_usuario = loggedInUserId, id_publicacion = publicacionId, estado = "ACTIVO")
            } else {
                if (favoritoActual.estado == "ACTIVO") {
                    favoritoActual.copy(estado = "INACTIVO")
                } else {
                    favoritoActual.copy(estado = "ACTIVO")
                }
            }
            favoritoRepository.upsertFavorito(nuevoFavorito)
            actualizarItemEnLista(publicacionId)
        }
    }

    private suspend fun actualizarItemEnLista(publicacionId: Int) {
        val listaActual = _publicaciones.value?.toMutableList() ?: return
        val index = listaActual.indexOfFirst { it.publicacion.id_publicacion == publicacionId }

        if (index != -1) {
            val pubActualizada = publicacionRepository.getPublicacionPorId(publicacionId) ?: return

            pubActualizada.likeCount = votoRepository.getLikesPublicacion(pubActualizada.publicacion.id_publicacion)
            pubActualizada.dislikeCount = votoRepository.getDislikesPublicacion(pubActualizada.publicacion.id_publicacion)
            pubActualizada.comentarioCount = comentarioRepository.getComentarioCountForPublicacion(pubActualizada.publicacion.id_publicacion)
            pubActualizada.userVote = votoRepository.getVotoPublicacion(pubActualizada.publicacion.id_publicacion, loggedInUserId)
            pubActualizada.isFavorito = favoritoRepository.isFavorito(pubActualizada.publicacion.id_publicacion, loggedInUserId)

            listaActual[index] = pubActualizada
            _publicaciones.value = listaActual
        }
    }

    fun eliminarPublicacion(publicacionId: Int) {
        viewModelScope.launch {
            try {
                publicacionRepository.eliminarPublicacionLogicamente(publicacionId)
                refrescarPublicaciones()
            } catch (e: Exception) {
                _error.value = "Error al eliminar la publicación: ${e.message}"
            }
        }
    }

    fun refrescarPublicaciones() {
        cargarPublicaciones(showLoading = false)
    }
}