package com.example.connectra.ui.account.profile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.WindowCompat
import com.example.connectra.R

class EditPerfilActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Forzar siempre modo claro
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        setContentView(R.layout.activity_edit_perfil)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.editPerfilContainer, EditPerfilFragment())
                .commit()
        }

    }
}
