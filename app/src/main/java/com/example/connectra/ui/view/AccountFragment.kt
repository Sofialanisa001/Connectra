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

        val startTab = arguments?.getString("startTab")

        val bottomNav = view.findViewById<BottomNavigationView>(R.id.topNavigationMenu)
        val navHostFragment =
            childFragmentManager.findFragmentById(R.id.nav_perfil_host_fragment)
        val navController = navHostFragment?.findNavController()

        navController?.let {
            bottomNav.setupWithNavController(it)

            // Solo si recibimos startTab, navegamos al fragmento hijo correcto
            startTab?.let { tab ->
                val destinationId = when(tab) {
                    "myPost" -> R.id.myPostFragment
                    "favorites" -> R.id.favoritesFragment
                    "drafts" -> R.id.draftsFragment
                    else -> R.id.myPostFragment
                }
                it.navigate(destinationId)
            }
        }
    }

    override fun onResume() {
        super.onResume()

        val startTab = arguments?.getString("startTab") ?: return
        val navHostFragment =
            childFragmentManager.findFragmentById(R.id.nav_perfil_host_fragment)
        val navController = navHostFragment?.findNavController() ?: return

        val destinationId = when(startTab) {
            "myPost" -> R.id.myPostFragment
            "favorites" -> R.id.favoritesFragment
            "drafts" -> R.id.draftsFragment
            else -> R.id.myPostFragment
        }

        if (navController.currentDestination?.id != destinationId) {
            navController.navigate(destinationId)
        }

        // Si se indica gotoDrafts, navegar a draftsFragment después de myPostFragment
        val gotoDrafts = arguments?.getBoolean("gotoDrafts") ?: false
        if (gotoDrafts) {
            navController.navigate(R.id.draftsFragment)
            arguments?.remove("gotoDrafts")
        }

        // Limpiar startTab para no volver a navegar automáticamente
        arguments?.remove("startTab")
    }




}
