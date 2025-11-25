package com.example.connectra

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.connectra.data.local.AppDatabase
import com.example.connectra.data.model.Publicacion
import com.example.connectra.data.repository.UsuarioRepository
import com.example.connectra.data.repository.PublicacionRepository
import com.example.connectra.data.repository.ComentarioRepository
import com.example.connectra.data.repository.VotoRepository
import com.example.connectra.data.repository.FavoritoRepository

class ConnectraApplication : Application() {
    // Se crea la instancia de la base de datos
    val database by lazy { AppDatabase.getDatabase(this) }

    // Crea la instancia del repositorio, pasandole el DAO
    val userRepository by lazy { UsuarioRepository(database.userDao()) }
    val publicacionRepository by lazy { PublicacionRepository(database.publicacionDao(), applicationContext, database.userDao()) }
    val comentarioRepository by lazy { ComentarioRepository(database.comentarioDao(), database.userDao()) }
    val votoRepository by lazy { VotoRepository(database.votoDao(), publicacionRepository, userRepository, comentarioRepository) }
    val favoritoRepository by lazy {
        FavoritoRepository(database.favoritoDao(), database.userDao())
    }

    override fun onCreate() {
        super.onCreate()

        // Fuerza la inicialización de la base de datos al arrancar la app
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Fuerza la creacion de usuarios
                database.userDao().findUsuarioById(-1)

                // Fuerza la creacion de publicaciones e imagenes
                database.publicacionDao().insertPublicacionConImagenes(
                    publicacion = Publicacion(
                        id_publicacion = 0,
                        id_usuario = -1,          // NO hay usuario
                        id_usuario_remoto = null, // NO existe en servidor

                        titulo = "",
                        descripcion = null,

                        estado = "BORRADOR",
                        fecha_creacion = "",
                        fecha_modificacion = "",
                        sincronizado = false,
                        likes = null,
                        dislikes = null
                    ),
                    imagenes = emptyList()
                )


                // Fuerza la creación de la tabla de comentarios
                database.comentarioDao().getComentariosRaizPorPublicacion(-1)

                // Fuerza la creación de la tabla de votos
                database.votoDao().getVotoPublicacion(-1, -1)

                // Fuerza la creación de la tabla de favoritos
                database.favoritoDao().getFavorito(-1, -1)
            } catch (e: Exception) {
                // No se hace nada xd
            }
        }
    }
}