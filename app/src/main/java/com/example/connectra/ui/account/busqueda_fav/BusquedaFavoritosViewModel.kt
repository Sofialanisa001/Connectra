package com.example.connectra.ui.account.busqueda_fav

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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BusquedaFavoritosViewModel(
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
        viewModelScope.launch {
            try {
                favoritoRepository.syncPendientes()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                buscarPublicacionesFavoritas(
                    query = "", aliasQuery = "", orderBy = "fecha", sortOrder = "DESC"
                )
            }
        }
    }

    fun buscarPublicacionesFavoritas(
        query: String,
        aliasQuery: String,
        orderBy: String,
        sortOrder: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val lista = publicacionRepository.getPublicacionesFavoritas(
                    loggedInUserId,
                    query,
                    aliasQuery,
                    orderBy,
                    sortOrder
                )

                for (pub in lista) {
                    pub.likeCount = votoRepository.getLikesPublicacion(pub.publicacion.id_publicacion)
                    pub.dislikeCount = votoRepository.getDislikesPublicacion(pub.publicacion.id_publicacion)
                    pub.comentarioCount = comentarioRepository.getComentarioCountForPublicacion(pub.publicacion.id_publicacion)
                    pub.userVote = votoRepository.getVotoPublicacion(pub.publicacion.id_publicacion, loggedInUserId)
                    pub.isFavorito = favoritoRepository.isFavorito(pub.publicacion.id_publicacion, loggedInUserId)
                }

                _publicaciones.value = lista
                _isLoading.value = false
            } catch (e: Exception) {
                _isLoading.value = false
                _error.value = "Error al cargar favoritos: ${e.message}"
            }
        }
    }

    fun syncVotosPendientes() = viewModelScope.launch(Dispatchers.IO) {
        val pendientes = votoRepository.getPendientes()

        for (v in pendientes) {
            val enviado = votoRepository.enviarVotoAlServidor(v)

            if (enviado) {
                votoRepository.marcarComoSincronizado(v.id_voto)
            }
        }
    }


    fun togglePostVoto(publicacionId: Int, tipoVoto: String) {
        viewModelScope.launch {

            // obtener voto actual en BD local
            val votoActual = votoRepository.getVotoPublicacion(publicacionId, loggedInUserId)

            val nuevoVoto: Voto = when {


                //  NO EXISTE voto previo → crear uno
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

                //  B) Existe y es el mismo tipo (LIKE→LIKE o DISLIKE→DISLIKE)
                //     → el usuario está quitando su voto
                votoActual.tipo == tipoVoto && votoActual.estado == "ACTIVO" -> votoActual.copy(
                    estado = "INACTIVO",
                    sincronizado = false,
                    estado_local = "ACTUALIZADO"
                )

                //  C) Existe pero el usuario cambia LIKE ↔ DISLIKE
                else -> votoActual.copy(
                    tipo = tipoVoto,
                    estado = "ACTIVO",
                    sincronizado = false,
                    estado_local = "ACTUALIZADO"
                )
            }

            // 2. Guardar local (se enviará al servidor luego)
            votoRepository.upsertVoto(nuevoVoto)

            // 3. Actualizar UI sin refrescar todo
            actualizarItemEnLista(publicacionId)
        }
    }



    fun togglePostFavorito(publicacionId: Int) {
        viewModelScope.launch {
            val favoritoActual = favoritoRepository.getFavorito(publicacionId, loggedInUserId)

            val nuevoFavorito: Favorito = if (favoritoActual == null) {
                Favorito(
                    id_usuario = loggedInUserId,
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

            val listaActualizada = _publicaciones.value?.filter {
                it.publicacion.id_publicacion != publicacionId || nuevoFavorito.estado == "ACTIVO"
            }
            _publicaciones.value = listaActualizada ?: emptyList()

            try { favoritoRepository.syncPendientes() } catch (e: Exception) { e.printStackTrace() }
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
}