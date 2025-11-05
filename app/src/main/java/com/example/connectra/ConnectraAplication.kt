package com.example.connectra

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.connectra.data.local.AppDatabase
import com.example.connectra.data.repository.UsuarioRepository
import com.example.connectra.data.repository.PublicacionRepository

class ConnectraApplication : Application() {
    // Se crea la instancia de la base de datos
    val database by lazy { AppDatabase.getDatabase(this) }

    // Crea la instancia del repositorio, pasandole el DAO
    val userRepository by lazy { UsuarioRepository(database.userDao()) }
    val publicacionRepository by lazy { PublicacionRepository(database.publicacionDao()) }

    override fun onCreate() {
        super.onCreate()

        // Fuerza la inicialización de la base de datos al arrancar la app
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Se hace una consulta para forzar la creación de la tabla
                database.userDao().findUsuarioById(-1)

                // Fuerza la creacion de publicaciones e imágenes
                database.publicacionDao().insertPublicacionConImagenes(
                    publicacion = com.example.connectra.data.model.Publicacion(
                        id_usuario = -1,
                        titulo = "",
                        descripcion = null,
                        estado = "BORRADOR",
                        fecha_creacion = "",
                        fecha_modificacion = null
                    ),
                    imagenes = emptyList()
                )
            } catch (e: Exception) {
                // No se hace nada xd
            }
        }
    }
}