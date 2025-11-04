package com.example.connectra.ui.account

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.connectra.ConnectraApplication
import com.example.connectra.R
import com.example.connectra.databinding.FragmentAccountBinding
import com.example.connectra.ui.account.profile.EditPerfilActivity
import com.example.connectra.ui.auth.AuthActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import android.widget.LinearLayout

class AccountFragment : Fragment(R.layout.fragment_account) {

    private var _binding: FragmentAccountBinding? = null
    private val binding get() = _binding!!

    private val accountViewModel: AccountViewModel by viewModels {
        AccountViewModelFactory(
            (activity?.application as ConnectraApplication).userRepository
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAccountBinding.bind(view)

        // Obtiene el ID del usuario logueado desde SharedPreferences
        val sharedPrefs = requireActivity().getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)
        val loggedInUserId = sharedPrefs.getInt("LOGGED_IN_USER_ID", -1)

        // Pide al ViewModel que cargue los datos
        if (loggedInUserId != -1) {
            accountViewModel.loadUserData(loggedInUserId)
        } else {
            // Si no hay ID, cierra sesion y vuelve al Login
            logout()
            return
        }

        accountViewModel.user.observe(viewLifecycleOwner) { usuario ->
            // Cuando los datos lleguen, actualiza la UI
            binding.textUsuario.text = usuario.alias
            loadAvatar(usuario.avatar)
        }

        val bottomNav = binding.topNavigationMenu
        val navHostFragment = childFragmentManager.findFragmentById(R.id.nav_perfil_host_fragment)
        val navController = navHostFragment?.findNavController()

        navController?.let {
            bottomNav.setupWithNavController(it)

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

        binding.btnEditar.setOnClickListener {
            val intent = Intent(requireContext(), EditPerfilActivity::class.java)
            startActivity(intent)
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }


    private fun loadAvatar(avatarBytes: ByteArray) {
        // Convierte el ByteArray de vuelta a un Bitmap
        val bitmap = BitmapFactory.decodeByteArray(avatarBytes, 0, avatarBytes.size)
        binding.FotoUsuario.setImageBitmap(bitmap)
    }

    // Cierra sesión y vuelve al Login
    private fun logout() {
        val sharedPrefs = requireActivity().getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)
        with(sharedPrefs.edit()) {
            remove("LOGGED_IN_USER_ID")
            apply()
        }

        val intent = Intent(requireActivity(), AuthActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)

        requireActivity().finish()
    }

    // Muestra el dialogo para el logout
    private fun showLogoutDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_logout, null)
        val btnCancelar = dialogView.findViewById<LinearLayout>(R.id.btnCancelar)
        val btnSalir = dialogView.findViewById<LinearLayout>(R.id.btnSalir)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setCancelable(true) // Permite cerrar tocando fuera
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnCancelar.setOnClickListener {
            dialog.dismiss()
        }

        btnSalir.setOnClickListener {
            dialog.dismiss()
            logout()
        }

        dialog.show()
    }

    override fun onResume() {
        super.onResume()
        arguments?.remove("startTab")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // Limpia el binding
    }
}