package com.example.connectra.ui.feed

import android.content.Context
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.cancellation.CancellationException

class FeedViewModel(
    private val publicacionRepository: PublicacionRepository,
    private val votoRepository: VotoRepository,
    private val favoritoRepository: FavoritoRepository,
    private val comentarioRepository: ComentarioRepository,
    private val loggedInUserId: Int
) : ViewModel() {
    private val _publicaciones = MutableLiveData<List<PublicacionConDetalles>>()
    val publicaciones: LiveData<List<PublicacionConDetalles>> = _publicaciones
    private var sincronizacionEnProgreso = false

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    private val sincronizando = AtomicBoolean(false)


    init {
        cargarPublicaciones()
    }

    /*
    suspend fun syncFull() {
        if (sincronizando) return
        sincronizando = true

        try {
            publicacionRepository.syncPendientes()
            syncVotosPendientes()
            delay(100)
            publicacionRepository.syncFeedConServidor(loggedInUserId)
            votoRepository.syncVotosUsuario(loggedInUserId)

            cargarPublicaciones(showLoading = false)
            sincronizando = false

        } catch (e: Exception) {
            _error.postValue("Error al sincronizar ${e.message}")
        } finally {
            sincronizando = false
        }
    }*/

    suspend fun syncFull() = withContext(Dispatchers.IO) {
        if (!sincronizando.compareAndSet(false, true)) return@withContext

        try {
            //cargarPublicaciones(showLoading = false)
            comentarioRepository.syncPendientes()

            publicacionRepository.syncPendientes()
            syncVotosPendientes()

            try {
                favoritoRepository.syncPendientes()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            delay(100)


            publicacionRepository.syncFeedConServidor(loggedInUserId)

            try {
                val usuario = publicacionRepository.getUsuarioPorId(loggedInUserId)
                if(usuario?.id_remoto != null){
                    votoRepository.syncVotosUsuario(usuario.id_remoto)
                }
                val idRemoto = usuario?.id_remoto ?: loggedInUserId
                if (idRemoto != -1) {
                    favoritoRepository.descargarFavoritosDelServidor(idRemoto)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            cargarPublicaciones(showLoading = false)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _error.postValue("Error al sincronizar: ${e.message}")
        } finally {
            sincronizando.set(false)
        }
    }

    // Función para obtener los datos
    fun cargarPublicaciones(showLoading: Boolean = true) {
        viewModelScope.launch {
            try {
                if (showLoading) _isLoading.value = true
                val lista = publicacionRepository.getPublicacionesConDetalles()

                for (pub in lista) {
                    pub.likeCount = pub.publicacion.likes!!
                    pub.dislikeCount = pub.publicacion.dislikes!!
                    //pub.dislikeCount = votoRepository.getDislikesPublicacion(pub.publicacion.id_publicacion)
                    //pub.comentarioCount = comentarioRepository.getComentarioCountForPublicacion(pub.publicacion.id_publicacion)
                    pub.comentarioCount = pub.publicacion.comentarios!!
                    pub.userVote = votoRepository.getVotoPublicacion(
                        pub.publicacion.id_publicacion,
                        loggedInUserId
                    )

                    pub.isFavorito = favoritoRepository.isFavorito(pub.publicacion.id_publicacion, loggedInUserId)
                }

                val listaAnterior = _publicaciones.value

                if (listaAnterior != null && listaAnterior.isNotEmpty()) {
                    if (listaAnterior.size == lista.size) {
                        _publicaciones.postValue(lista)
                        return@launch
                    }
                }

                _publicaciones.value = lista
                if (showLoading) _isLoading.value = false
                return@launch

            } catch (e: Exception) {
                if (showLoading) _isLoading.value = false
                _error.value = "Error al cargar las publicaciones: ${e.message}"
                return@launch

            }
        }
    }

    fun syncPendientes() = viewModelScope.launch {
        publicacionRepository.syncPendientes()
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

            // obtener el voto actual
            val votoActual = votoRepository.getVotoPublicacion(publicacionId, loggedInUserId)

            val nuevoVoto: Voto = when {

                // si no existe el voto se crea
                votoActual == null -> Voto(
                    id_usuario = loggedInUserId,
                    id_publicacion = publicacionId,
                    id_usuario_remoto = null,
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
            actualizarItemEnLista(publicacionId)

            // mandar al server
            val enviado = votoRepository.enviarVotoAlServidor(nuevoVoto)

            if (enviado) {
                val votoFinal = votoRepository.getVotoPublicacion(publicacionId, loggedInUserId)

                if (nuevoVoto.estado == "INACTIVO") {
                    if (votoFinal != null) {
                        votoRepository.borrarVotoPublicacion(loggedInUserId, publicacionId)
                        actualizarItemEnLista(publicacionId)

                    }
                } else {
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
            val nuevoFavorito: Favorito

            if (favoritoActual == null) {
                nuevoFavorito = Favorito(
                    id_usuario = loggedInUserId,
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

            actualizarItemEnLista(publicacionId)
        }
    }

    private suspend fun actualizarItemEnLista(publicacionId: Int) {
        val listaActual = _publicaciones.value?.toMutableList() ?: return
        val index = listaActual.indexOfFirst { it.publicacion.id_publicacion == publicacionId }

        if (index != -1) {
            val pubActualizada = publicacionRepository.getPublicacionPorId(publicacionId) ?: return

            pubActualizada.likeCount = pubActualizada.publicacion.likes!!
            pubActualizada.dislikeCount = pubActualizada.publicacion.dislikes!!
            pubActualizada.comentarioCount = pubActualizada.publicacion.comentarios!!

            //pubActualizada.dislikeCount = votoRepository.getDislikesPublicacion(pubActualizada.publicacion.id_publicacion)
            //pubActualizada.comentarioCount = comentarioRepository.getComentarioCountForPublicacion(pubActualizada.publicacion.id_publicacion)
            pubActualizada.userVote = votoRepository.getVotoPublicacion(pubActualizada.publicacion.id_publicacion, loggedInUserId)
            pubActualizada.isFavorito = favoritoRepository.isFavorito(pubActualizada.publicacion.id_publicacion, loggedInUserId)

            listaActual[index] = pubActualizada
            _publicaciones.value = listaActual
        }
    }


}