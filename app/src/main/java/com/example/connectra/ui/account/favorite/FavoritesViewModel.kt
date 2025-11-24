package com.example.connectra.ui.account.favorite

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
import com.example.connectra.data.repository.UsuarioRepository
import com.example.connectra.data.repository.VotoRepository
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val publicacionRepository: PublicacionRepository,
    private val votoRepository: VotoRepository,
    private val favoritoRepository: FavoritoRepository,
    private val comentarioRepository: ComentarioRepository,
    private val usuarioRepository: UsuarioRepository,
    private val loggedInUserId: Int
) : ViewModel() {

    private val _publicaciones = MutableLiveData<List<PublicacionConDetalles>>()
    val publicaciones: LiveData<List<PublicacionConDetalles>> = _publicaciones

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var currentQuery = ""
    private var currentAliasQuery = ""
    private var currentOrderBy = "fecha"
    private var currentSortOrder = "DESC"

    init {
        iniciarCargaYSincronizacion()
    }

    private fun iniciarCargaYSincronizacion() {
        viewModelScope.launch {
            try {
                favoritoRepository.syncPendientes()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                cargarPublicaciones(
                    showLoading = true,
                    query = "",
                    aliasQuery = "",
                    orderBy = "fecha",
                    sortOrder = "DESC"
                )
            }
        }
    }

    fun cargarPublicaciones(
        showLoading: Boolean = true,
        query: String = currentQuery,
        aliasQuery: String = currentAliasQuery,
        orderBy: String = currentOrderBy,
        sortOrder: String = currentSortOrder
    ) {
        currentQuery = query
        currentAliasQuery = aliasQuery
        currentOrderBy = orderBy
        currentSortOrder = sortOrder

        viewModelScope.launch {
            if (showLoading) _isLoading.value = true
            try {
                val lista = publicacionRepository.getPublicacionesFavoritas(
                    loggedInUserId,
                    currentQuery,
                    currentAliasQuery,
                    currentOrderBy,
                    currentSortOrder
                )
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
                _error.value = "Error al cargar favoritos: ${e.message}"
            }
        }
    }


    fun togglePostVoto(publicacionId: Int, tipoVoto: String) {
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

                votoActual.tipo == tipoVoto && votoActual.estado == "ACTIVO" -> votoActual.copy(
                    estado = "INACTIVO",
                    sincronizado = false,
                    estado_local = "ACTUALIZADO"
                )

                else -> votoActual.copy(
                    tipo = tipoVoto,
                    estado = "ACTIVO",
                    sincronizado = false,
                    estado_local = "ACTUALIZADO"
                )
            }

            votoRepository.upsertVoto(nuevoVoto)

            actualizarItemEnLista(publicacionId)

        }
    }

    fun togglePostFavorito(publicacionId: Int) {
        viewModelScope.launch {
            val usuario = usuarioRepository.findUserById(loggedInUserId)
            val idUsuarioParaFav = usuario?.id_remoto ?: loggedInUserId

            val favoritoActual = favoritoRepository.getFavorito(publicacionId, loggedInUserId)

            val nuevoFavorito: Favorito = if (favoritoActual == null) {
                Favorito(
                    id_usuario = loggedInUserId, // Guardamos ID Local en Room
                    id_publicacion = publicacionId,
                    estado = "ACTIVO",
                    sincronizado = false,
                    estado_local = "CREADO"
                )
            } else {
                val nuevoEstado = if (favoritoActual.estado == "ACTIVO") "INACTIVO" else "ACTIVO"
                favoritoActual.copy(
                    estado = nuevoEstado,
                    sincronizado = false,
                    estado_local = "ACTUALIZADO"
                )
            }

            favoritoRepository.upsertFavorito(nuevoFavorito)
            refrescarPublicaciones()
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

    fun refrescarPublicaciones() {
        cargarPublicaciones(showLoading = false)
    }
}