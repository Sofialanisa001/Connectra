package com.example.connectra.ui.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.connectra.R

class EditDraftActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Hace que el contenido respete los bordes del sistema (reloj, notch, barra de navegación)
        WindowCompat.setDecorFitsSystemWindows(window, true)

        setContentView(R.layout.activity_edit_draft)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.editDraftContainer, EditDraftFragment())
                .commit()
        }

    }

}