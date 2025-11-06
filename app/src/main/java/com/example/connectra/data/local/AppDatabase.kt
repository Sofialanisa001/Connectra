package com.example.connectra.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.connectra.data.model.Usuario
import com.example.connectra.data.model.Publicacion
import com.example.connectra.data.model.Imagen
import com.example.connectra.data.model.Comentario
import com.example.connectra.data.model.Voto
import com.example.connectra.data.model.Favorito



@Database(entities = [
    Usuario::class,
    Publicacion::class,
    Imagen::class,
    Comentario::class,
    Voto::class,
    Favorito::class
], version = 1)
abstract class AppDatabase : RoomDatabase() {

    // Lista DAOs
    abstract fun userDao(): UsuarioDao
    abstract fun publicacionDao(): PublicacionDao
    abstract fun comentarioDao(): ComentarioDao
    abstract fun votoDao(): VotoDao
    abstract fun favoritoDao(): FavoritoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "connectra_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}