package com.example.connectra.ui.account.edit_posts.edit_draft

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.WindowCompat
import com.example.connectra.R

class EditDraftActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Forzar siempre modo claro
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        super.onCreate(savedInstanceState)

        // Hace que el contenido respete los bordes del sistema (reloj, barra de navegación)
        WindowCompat.setDecorFitsSystemWindows(window, true)

        setContentView(R.layout.activity_edit_draft)

        if (savedInstanceState == null) {
            val fragment = EditDraftFragment()

            fragment.arguments = intent.extras

            supportFragmentManager.beginTransaction()
                .replace(R.id.editDraftContainer, fragment)
                .commit()
        }

    }

}