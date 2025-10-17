package com.example.connectra.ui.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.connectra.R
import com.google.android.material.bottomnavigation.BottomNavigationView

class AccountFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_account, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val bottomNav = view.findViewById<BottomNavigationView>(R.id.topNavigationMenu)
        val navHostFragment =
            childFragmentManager.findFragmentById(R.id.nav_perfil_host_fragment)
        val navController = navHostFragment?.findNavController()

        navController?.let {
            bottomNav.setupWithNavController(it)

            // Solo si recibimos startTab, seleccionamos la pestaña sin navegar
            arguments?.getString("startTab")?.let { tab ->
                val menuItemId = when(tab) {
                    "myPost" -> R.id.myPostFragment
                    "favorites" -> R.id.favoritesFragment
                    "drafts" -> R.id.draftsFragment
                    else -> R.id.myPostFragment
                }
                bottomNav.selectedItemId = menuItemId
            }
        }
    }


    override fun onResume() {
        super.onResume()
        // Limpiar startTab para no volver a seleccionar automáticamente
        arguments?.remove("startTab")
    }


}
