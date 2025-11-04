package com.example.connectra

import android.app.Application
import com.example.connectra.data.local.AppDatabase
import com.example.connectra.data.repository.UsuarioRepository

class ConnectraApplication : Application() {
    // Se crea la instancia de la base de datos
    val database by lazy { AppDatabase.getDatabase(this) }

    // Crea la instancia del repositorio, pasandole el DAO
    val userRepository by lazy { UsuarioRepository(database.userDao()) }

    override fun onCreate() {
        super.onCreate()

        // Fuerza la inicialización de la base de datos al arrancar la app
        database.userDao()
    }
}