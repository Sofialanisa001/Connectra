package com.example.connectra.ui.post_detail

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.connectra.R

class DetallePostActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Forzar siempre modo claro
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_post)

        if (savedInstanceState == null) {
            val fragment = DetallePostFragment()

            fragment.arguments = intent.extras

           supportFragmentManager.beginTransaction()
                .replace(R.id.container_detalle_post, fragment)
                .commit()
        }

    }
}