package com.example.connectra.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.connectra.data.model.Usuario
import com.example.connectra.data.model.Publicacion
import com.example.connectra.data.model.Imagen


@Database(entities = [Usuario::class, Publicacion::class, Imagen::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    // Lista DAOs
    abstract fun userDao(): UsuarioDao
    abstract fun publicacionDao(): PublicacionDao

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