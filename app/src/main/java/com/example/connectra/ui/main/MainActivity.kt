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
import android.content.Context
import android.graphics.Rect
import android.view.MotionEvent
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import kotlin.math.abs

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

    fun openEditPostActivity(intent: Intent) {
        editPostLauncher.launch(intent)
    }

    fun openEditDraftActivity(intent: Intent) {
        editPostLauncher.launch(intent)
    }

    private var startX: Float = 0f
    private var startY: Float = 0f
    private val CLICK_ACTION_THRESHOLD = 20

    override fun dispatchTouchEvent(event: MotionEvent?): Boolean {
        if (event != null) {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.x
                    startY = event.y
                }
                MotionEvent.ACTION_UP -> {
                    val endX = event.x
                    val endY = event.y

                    if (isAClick(startX, endX, startY, endY)) {
                        val v = currentFocus
                        if (v is EditText) {
                            val outRect = Rect()
                            v.getGlobalVisibleRect(outRect)
                            if (!outRect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                                v.clearFocus()
                                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                                imm.hideSoftInputFromWindow(v.windowToken, 0)
                            }
                        }
                    }
                }
            }
        }
        return super.dispatchTouchEvent(event)
    }

    private fun isAClick(startX: Float, endX: Float, startY: Float, endY: Float): Boolean {
        val deltaX = abs(startX - endX)
        val deltaY = abs(startY - endY)
        return deltaX < CLICK_ACTION_THRESHOLD && deltaY < CLICK_ACTION_THRESHOLD
    }


}