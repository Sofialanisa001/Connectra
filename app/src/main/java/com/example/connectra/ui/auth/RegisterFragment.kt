package com.example.connectra.ui.auth

import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import com.example.connectra.ConnectraApplication
import com.example.connectra.R
import com.example.connectra.databinding.FragmentRegisterBinding
import java.io.ByteArrayOutputStream
import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.net.Uri
import android.graphics.BitmapFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import android.widget.ImageButton

class RegisterFragment : Fragment(R.layout.fragment_register) {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private var hasSelectedImage = false

    // Se crea AuthViewModel
    private val authViewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(
            (activity?.application as ConnectraApplication).userRepository,
            (requireActivity().application as ConnectraApplication).publicacionRepository

        )
    }

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        // Si se selecciono una imagen
        if (uri != null) {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            // Redimensiona
            val resized = resizeBitmap(originalBitmap, 300)
            binding.accountImage.setImageBitmap(resized)

            // Oculta el error
            hasSelectedImage = true
            binding.photoErrorText.visibility = View.GONE
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentRegisterBinding.bind(view)

        authViewModel.registrationStatus.observe(viewLifecycleOwner) { result ->
            when (result) {
                // Registro exitoso
                is RegistrationResult.Success -> {
                    binding.registerButton.isEnabled = true // Reactivar botón
                    binding.generalErrorText.visibility = View.GONE
                    showSuccessDialog()
                }
                // Error de Email
                is RegistrationResult.ErrorEmail -> {
                    binding.registerButton.isEnabled = true // Reactivar botón
                    binding.emailLayout.error = result.message
                    binding.scrollView.post { binding.scrollView.smoothScrollTo(0, binding.emailLayout.top) }
                }
                // Error de Alias
                is RegistrationResult.ErrorAlias -> {
                    binding.registerButton.isEnabled = true // Reactivar botón
                    binding.aliasLayout.error = result.message
                    binding.scrollView.post { binding.scrollView.smoothScrollTo(0, binding.aliasLayout.top) }
                }
                // Error general
                is RegistrationResult.ErrorGeneral -> {
                    binding.registerButton.isEnabled = true // Reactivar botón
                    binding.generalErrorText.text = result.message
                    binding.generalErrorText.visibility = View.VISIBLE
                }
                is RegistrationResult.Loading -> {
                    // Ocultamos errores previos
                    binding.generalErrorText.visibility = View.GONE
                    // Desactivamos el botón para que no le den click 2 veces
                    binding.registerButton.isEnabled = false
                }
            }
        }

        // Boton Login
        binding.loginButton.setOnClickListener {
            it.findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
        }

        // Cargar foto
        binding.uploadPhotoButton.setOnClickListener {
            pickImage.launch("image/*")
        }

        // Boton Regitrarse
        binding.registerButton.setOnClickListener {
            handleRegistration()
        }
    }

    private fun handleRegistration() {
        viewLifecycleOwner.lifecycleScope.launch {
            clearErrors() // Limpia errores antiguos

            val email = binding.emailInput.text.toString().trim()
            val pass = binding.passwordInput.text.toString()
            val confirmPass = binding.confirmPasswordInput.text.toString()
            val nombre = binding.nameInput.text.toString().trim()
            val apPaterno = binding.lastNameParentInput.text.toString().trim()
            val apMaterno = binding.lastNameMotherInput.text.toString().trim()
            val alias = binding.aliasInput.text.toString().trim()

            val telefonoRaw = binding.phoneInput.text.toString().trim()
            val telefonoLimpio = telefonoRaw.replace("+", "").ifEmpty { null }

            val direccion = binding.addressInput.text.toString().trim().ifEmpty { null }

            val firstErrorView = getFirstErrorView(
                email, pass, confirmPass, nombre,
                apPaterno, apMaterno, alias, telefonoLimpio, direccion, hasSelectedImage
            )

            if (firstErrorView != null) {
                binding.scrollView.post {
                    binding.scrollView.smoothScrollTo(0, firstErrorView.top)
                }
                return@launch // Detiene la función aquí
            }

            val avatar = withContext(Dispatchers.IO) { getAvatarAsByteArray() }!!

            authViewModel.registerUser(
                email, pass, nombre, apPaterno, apMaterno, alias, telefonoLimpio, direccion, avatar
            )
        }
    }

    // Validar campos
    private fun getFirstErrorView(
        email: String,
        pass: String,
        confirmPass: String,
        nombre: String,
        apPaterno: String,
        apMaterno: String,
        alias: String,
        telefono: String?,
        direccion: String?,
        hasImage: Boolean
    ): View? {
        val passwordRegex = Regex("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{10,}$")

        val phoneRegex = Regex("^[0-9]{10}$") // Exactamente 10 dígitos numéricos

        val nameRegex = Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s]+$")

        var firstErrorView: View? = null

        // Imagen
        if (!hasImage) {
            binding.photoErrorText.visibility = View.VISIBLE
            if (firstErrorView == null) firstErrorView = binding.accountImage
        }

        // Correo
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailLayout.error = "Ingrese un correo válido"
            if (firstErrorView == null) firstErrorView = binding.emailLayout
        }

        // Contraseña
        if (pass.isEmpty()) {
            binding.passwordLayout.error = "La contraseña es obligatoria"
            if (firstErrorView == null) firstErrorView = binding.passwordLayout
        } else if (!passwordRegex.matches(pass)) {
            binding.passwordLayout.error = "10+ caracteres, 1 mayúscula, 1 minúscula, 1 número"
            if (firstErrorView == null) firstErrorView = binding.passwordLayout
        }

        // Confirmar contraseña
        if (confirmPass.isEmpty()) {
            binding.confirmPasswordLayout.error = "Confirma tu contraseña"
            if (firstErrorView == null) firstErrorView = binding.confirmPasswordLayout
        } else if (pass != confirmPass) {
            binding.confirmPasswordLayout.error = "Las contraseñas no coinciden"
            if (firstErrorView == null) firstErrorView = binding.confirmPasswordLayout
        }

        // Nombre
        if (nombre.isEmpty()) {
            binding.nameLayout.error = "Ingresa tu nombre"
            if (firstErrorView == null) firstErrorView = binding.nameLayout
        } else if (!nameRegex.matches(nombre)) {
            binding.nameLayout.error = "Solo se permiten letras y espacios"
            if (firstErrorView == null) firstErrorView = binding.nameLayout
        }

        // Apellido paterno
        if (apPaterno.isEmpty()) {
            binding.lastNameParentLayout.error = "Ingresa tu apellido paterno"
            if (firstErrorView == null) firstErrorView = binding.lastNameParentLayout
        } else if (!nameRegex.matches(apPaterno)) {
            binding.lastNameParentLayout.error = "Solo se permiten letras y espacios"
            if (firstErrorView == null) firstErrorView = binding.lastNameParentLayout
        }

        // Apellido materno
        if (apMaterno.isEmpty()) {
            binding.lastNameMotherLayout.error = "Ingresa tu apellido materno"
            if (firstErrorView == null) firstErrorView = binding.lastNameMotherLayout
        } else if (!nameRegex.matches(apMaterno)) {
            binding.lastNameMotherLayout.error = "Solo se permiten letras y espacios"
            if (firstErrorView == null) firstErrorView = binding.lastNameMotherLayout
        }

        // Alias
        if (alias.isEmpty()) {
            binding.aliasLayout.error = "Ingresa un alias"
            if (firstErrorView == null) firstErrorView = binding.aliasLayout
        }

        // Telefono
        if (telefono != null && !phoneRegex.matches(telefono)) {
            binding.phoneLayout.error = "Debe tener 10 dígitos (el + es opcional)"
            if (firstErrorView == null) firstErrorView = binding.phoneLayout
        }

        // Dirección
        if (direccion != null && direccion.length < 5) {
            binding.addressLayout.error = "Debe tener al menos 5 caracteres"
            if (firstErrorView == null) firstErrorView = binding.addressLayout
        }

        return firstErrorView
    }


    private fun clearErrors() {
        binding.emailLayout.error = null
        binding.passwordLayout.error = null
        binding.confirmPasswordLayout.error = null
        binding.nameLayout.error = null
        binding.lastNameParentLayout.error = null
        binding.lastNameMotherLayout.error = null
        binding.aliasLayout.error = null
        binding.phoneLayout.error = null
        binding.addressLayout.error = null
        binding.photoErrorText.visibility = View.GONE
        binding.generalErrorText.visibility = View.GONE
    }

    // Convierte la imagen en un ByteArray
    private fun getAvatarAsByteArray(): ByteArray? {
        val drawable = binding.accountImage.drawable ?: return null
        val defaultDrawable = ResourcesCompat.getDrawable(resources, R.drawable.ic_account, null)
        if (drawable.constantState == defaultDrawable?.constantState) return null

        val bitmap = if (drawable is BitmapDrawable) drawable.bitmap else {
            val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: 100
            val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: 100
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bmp)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bmp
        }

        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        return outputStream.toByteArray()
    }

    private fun resizeBitmap(bitmap: Bitmap, maxSize: Int): Bitmap {
        val ratio = bitmap.width.toFloat() / bitmap.height.toFloat()
        val (newWidth, newHeight) = if (ratio > 1) {
            maxSize to (maxSize / ratio).toInt()
        } else {
            (maxSize * ratio).toInt() to maxSize
        }
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    // Muestra el dialogo del exito de registro
    private fun showSuccessDialog() {
        // Crea el dialogo
        val dialogView = layoutInflater.inflate(R.layout.dialog_registro_exitoso, null)
        val closeButton = dialogView.findViewById<ImageButton>(R.id.close_button)

        // Crea el AlertDialog usando la vista
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setCancelable(true) // Permite cerrar tocando fuera del dialogo
            .create()

        // Respeta el background
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Navegacion
        dialog.setOnDismissListener {
            view?.findNavController()?.navigate(R.id.action_registerFragment_to_loginFragment)
        }

        // Boton X
        closeButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}