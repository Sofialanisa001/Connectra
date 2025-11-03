package com.example.connectra.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.connectra.R
import com.example.connectra.databinding.ActivityMainBinding
import com.example.connectra.ui.account.drafts.EditDraftActivity
import com.example.connectra.ui.account.posts.EditPostActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Launcher para abrir EditPostActivity y recibir el resultado
    private val editPostLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val tab = result.data?.getStringExtra("startTab")
            val navHostFragment =
                supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
            val navController = navHostFragment.navController

            when(tab) {
                "myPost" -> navController.navigate(
                    R.id.accountFragment,
                    bundleOf("startTab" to "myPost")
                )
                "drafts" -> navController.navigate(
                    R.id.accountFragment,
                    bundleOf("startTab" to "drafts")
                )
                "feed" -> navController.navigate(R.id.feedFragment)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configurar NavController y BottomNavigation
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNavigationMenu.setupWithNavController(navController)

        // Ocultar BottomNav en fragments específicos
        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.bottomNavigationMenu.visibility = when(destination.id) {
                R.id.createPostFragment, R.id.detallePostFragment -> View.GONE
                else -> View.VISIBLE
            }
        }

        // Ajustar márgenes por notch/barra de estado
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(left = insets.left, right = insets.right)
            binding.navHostFragment.updatePadding(top = insets.top)
            binding.bottomNavigationMenu.updatePadding(bottom = insets.bottom)
            windowInsets
        }

        // Si la actividad se abrió con un parámetro de redirección
        intent.getStringExtra("startTab")?.let { startTab ->
            val navController = (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment).navController
            when (startTab) {
                "myPost" -> navController.navigate(
                    R.id.accountFragment,
                    bundleOf("startTab" to "myPost")
                )
                "drafts" -> navController.navigate(
                    R.id.accountFragment,
                    bundleOf("startTab" to "drafts")
                )
                "feed" -> navController.navigate(R.id.feedFragment)
                "detallePost" -> navController.navigate(R.id.detallePostFragment)
            }
        }

        // Forzar siempre modo claro
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

    }

    // Función pública para abrir EditPostActivity desde cualquier fragmento
    fun openEditPostActivity() {
        val intent = Intent(this, EditPostActivity::class.java)
        editPostLauncher.launch(intent)
    }

    fun openEditDraftActivity() {
        val intent = Intent(this, EditDraftActivity::class.java)
        editPostLauncher.launch(intent)
    }



}