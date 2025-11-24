package com.example.connectra.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import com.example.connectra.ConnectraApplication
import com.example.connectra.R
import com.example.connectra.databinding.FragmentLoginBinding
import com.example.connectra.ui.main.MainActivity
import android.content.Context
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class LoginFragment : Fragment(R.layout.fragment_login) {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(
            (requireActivity().application as ConnectraApplication).userRepository,
            (requireActivity().application as ConnectraApplication).publicacionRepository
        )
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLoginBinding.bind(view)

        authViewModel.loginStatus.observe(viewLifecycleOwner) { result ->
            when (result) {
                is LoginResult.Success -> {
                    binding.loginButton.isEnabled = true
                    binding.generalErrorText.visibility = View.GONE

                    // Guardar el ID del usuario en SharedPreferences
                    val sharedPrefs = requireActivity().getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)
                    with(sharedPrefs.edit()) {
                        putInt("LOGGED_IN_USER_ID", result.usuario.id_usuario) // ID LOCAL EN ROOM
                        putInt("LOGGED_IN_USER_REMOTE_ID", result.usuario.id_remoto ?: -1) // ID SERVER
                        apply()
                    }

                    // Navega al MainActivity
                    lifecycleScope.launch {
                        try {
                            // Subir pendientes
                            (requireActivity().application as ConnectraApplication)
                                .publicacionRepository.syncPendientes()

                            // Descargar feed actualizado
                            (requireActivity().application as ConnectraApplication)
                                .publicacionRepository.syncFeedConServidor(result.usuario.id_usuario)

                        } catch (e: Exception) {
                            e.printStackTrace()
                        }

                        // Ahora sí navegar al MainActivity
                        val intent = Intent(requireActivity(), MainActivity::class.java)
                        startActivity(intent)
                        requireActivity().finish()
                    }

                }
                is LoginResult.Error -> {
                    binding.loginButton.isEnabled = true
                    binding.generalErrorText.text = result.message
                    binding.generalErrorText.visibility = View.VISIBLE
                }
                is LoginResult.Loading -> {
                    binding.loginButton.isEnabled = false
                    binding.generalErrorText.visibility = View.GONE
                }
            }
        }


        // Botón Registro
        binding.registerButton.setOnClickListener {
            it.findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        // Botón Iniciar Sesión
        binding.loginButton.setOnClickListener {
            handleLogin()
        }
    }

    // Funcion boton login
    private fun handleLogin() {
        clearErrors()

        val email = binding.emailInput.text.toString().trim()
        val pass = binding.passwordInput.text.toString()

        if (!validateInputs(email, pass)) {
            return
        }

        authViewModel.loginUser(email, pass)
    }

    // Validacion campos vacios
    private fun validateInputs(email: String, pass: String): Boolean {
        var isValid = true

        if (email.isEmpty()) {
            binding.emailLayout.error = "Ingresa tu correo"
            isValid = false
        }
        if (pass.isEmpty()) {
            binding.passwordLayout.error = "Ingresa tu contraseña"
            isValid = false
        }

        return isValid
    }

    // Limpia errores prrevios
    private fun clearErrors() {
        binding.emailLayout.error = null
        binding.passwordLayout.error = null
        binding.generalErrorText.visibility = View.GONE
    }

    // Limpia el binding
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}