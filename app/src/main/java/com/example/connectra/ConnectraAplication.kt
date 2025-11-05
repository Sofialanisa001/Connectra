package com.example.connectra

import android.app.Application
import com.example.connectra.data.local.AppDatabase
import com.example.connectra.data.model.Usuario
import com.example.connectra.data.repository.UsuarioRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ConnectraApplication : Application() {
    // Se crea la instancia de la base de datos
    val database by lazy { AppDatabase.getDatabase(this) }

    // Crea la instancia del repositorio, pasandole el DAO
    val userRepository by lazy { UsuarioRepository(database.userDao()) }

    override fun onCreate() {
        super.onCreate()

        // Fuerza la inicialización de la base de datos al arrancar la app
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Se hace una consulta para forzar la creación de la tabla
                database.userDao().findUsuarioById(-1)
            } catch (e: Exception) {
                // Ignoramos cualquier excepción
            }
        }
    }
}