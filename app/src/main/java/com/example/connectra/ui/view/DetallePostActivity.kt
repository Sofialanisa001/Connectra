package com.example.connectra.ui.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.connectra.R

class DetallePostActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_post)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.container_detalle_post, DetallePostFragment())
                .commit()
        }
    }
}
