package com.example.connectra.ui.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.connectra.R

class BusquedaFavoritosActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        setContentView(R.layout.activity_busqueda_favoritos)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.busquedaFavoritosContainer, BusquedaFavoritosFragment())
                .commit()
        }
    }
}
