package com.example.connectra.ui.view

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.connectra.R
import com.example.connectra.databinding.ActivityMainBinding
import android.view.View


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNavigationMenu.setupWithNavController(navController)

        // 👇 Escuchar cambios de destino para ocultar o mostrar el BottomNav
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.createPostFragment,
                R.id.detallePostFragment -> binding.bottomNavigationMenu.visibility = View.GONE
                else -> binding.bottomNavigationMenu.visibility = View.VISIBLE
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())

            view.updatePadding(left = insets.left, right = insets.right)
            binding.navHostFragment.updatePadding(top = insets.top)
            binding.bottomNavigationMenu.updatePadding(bottom = insets.bottom)

            windowInsets
        }
    }
}
