package com.example.connectra.ui.account.profile

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.connectra.R
import android.content.Intent
import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.connectra.ConnectraApplication
import com.example.connectra.data.model.Usuario
import com.example.connectra.databinding.FragmentEditPerfilBinding
import com.example.connectra.ui.account.main_account.AccountViewModel
import com.example.connectra.ui.account.main_account.AccountViewModelFactory
import com.example.connectra.ui.account.main_account.UpdateResult
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import android.widget.ImageButton

class EditPerfilFragment : Fragment(R.layout.fragment_edit_perfil) {

    private var _binding: FragmentEditPerfilBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AccountViewModel by viewModels {
        AccountViewModelFactory(
            (activity?.application as ConnectraApplication).userRepository
        )
    }

    private var currentUserId: Int = -1
    private var currentUser: Usuario? = null // Para guardar los datos cargados
    private var hasSelectedNewImage = false

    // Para la galería ---
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            val resized = resizeBitmap(originalBitmap, 300)
            binding.accountImage.setImageBitmap(resized)

            hasSelectedNewImage = true // Marcamos que se selecciono una foto nueva
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentEditPerfilBinding.bind(view)

        // Obtiene el ID del usuario logueado
        val sharedPrefs = requireActivity().getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)
        currentUserId = sharedPrefs.getInt("LOGGED_IN_USER_ID", -1)
        if (currentUserId == -1) {
            // Si no hay ID
            finishActivity()
            return
        }

        viewModel.loadUserData(currentUserId)

        // Ver los datos del usuario para modificar el formulario
        viewModel.user.observe(viewLifecycleOwner) { usuario ->
            currentUser = usuario
            populateFields(usuario)
        }

        // Actualizar
        viewModel.updateStatus.observe(viewLifecycleOwner) { result ->
            binding.btnGuardarDatos.isEnabled = true // Re-habilita el botón

            when (result) {
                is UpdateResult.Success -> {
                    showSuccessDialog()
                }
                is UpdateResult.ErrorEmail -> {
                    binding.emailLayout.error = result.message
                    binding.scrollContainer.post { binding.scrollContainer.smoothScrollTo(0, binding.emailLayout.top) }
                }
                is UpdateResult.ErrorAlias -> {
                    binding.aliasLayout.error = result.message
                    binding.scrollContainer.post { binding.scrollContainer.smoothScrollTo(0, binding.aliasLayout.top) }
                }
                is UpdateResult.ErrorGeneral -> {
                    binding.generalErrorText.text = result.message
                    binding.generalErrorText.visibility = View.VISIBLE

                    binding.scrollContainer.post {
                        binding.scrollContainer.smoothScrollTo(0, binding.generalErrorText.top)
                    }
                }
            }
        }

        // Btn salir
        binding.btnRegresar.setOnClickListener {
            showSalirDialog()
        }

        // Btn guardar
        binding.btnGuardarDatos.setOnClickListener {
            showGuardarDialog()
        }

        // Btn cargar imagen
        binding.uploadPhotoButton.setOnClickListener {
            pickImage.launch("image/*")
        }
    }

    // Rellenar los campos
    private fun populateFields(usuario: Usuario) {
        // Cargar imagen
        loadAvatar(usuario.avatar)

        // Rellenar textos
        binding.nameInput.setText(usuario.nombre)
        binding.lastNameParentInput.setText(usuario.apellido_paterno)
        binding.lastNameMotherInput.setText(usuario.apellido_materno)
        binding.aliasInput.setText(usuario.alias)
        binding.phoneInput.setText(usuario.telefono)
        binding.addressInput.setText(usuario.direccion)
        binding.emailInput.setText(usuario.correo)

        // Se deja los campos de contraseña vacíos
    }

    // ByteArray a Bitmap
    private fun loadAvatar(avatarBytes: ByteArray) {
        val bitmap = BitmapFactory.decodeByteArray(avatarBytes, 0, avatarBytes.size)
        binding.accountImage.setImageBitmap(bitmap)
    }

    // guardar cambios
    private fun handleSave() {
        val currentUser = this.currentUser ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            clearErrors() // Limpia errores antiguos

            // Obtiene todos los datos del formulario
            val email = binding.emailInput.text.toString().trim()
            val pass = binding.passwordInput.text.toString()
            val confirmPass = binding.confirmPasswordInput.text.toString()
            val nombre = binding.nameInput.text.toString().trim()
            val apPaterno = binding.lastNameParentInput.text.toString().trim()
            val apMaterno = binding.lastNameMotherInput.text.toString().trim()
            val alias = binding.aliasInput.text.toString().trim()
            val telefono = binding.phoneInput.text.toString().trim().replace("+", "").ifEmpty { null }
            val direccion = binding.addressInput.text.toString().trim().ifEmpty { null }

            // Valida los datos
            val firstErrorView = getFirstErrorView(email, pass, confirmPass, nombre, apPaterno, apMaterno, alias, telefono, direccion)

            if (firstErrorView != null) {
                binding.scrollContainer.post {
                    binding.scrollContainer.smoothScrollTo(0, firstErrorView.top)
                }
                return@launch
            }

            binding.btnGuardarDatos.isEnabled = false

            // Obtener la imagen
            val avatar = withContext(Dispatchers.IO) {
                if (hasSelectedNewImage) {
                    getAvatarAsByteArray() // Convierte la nueva imagen
                } else {
                    currentUser.avatar // Mantiene la imagen antigua
                }
            }!!

            // Construir el objeto Usuario actualizado
            val updatedUser = currentUser.copy(
                correo = email,
                nombre = nombre,
                apellido_paterno = apPaterno,
                apellido_materno = apMaterno,
                alias = alias,
                telefono = telefono,
                direccion = direccion,
                avatar = avatar
                // La contraseña se maneja en el ViewModel/Repository
            )

            // Llamar al método de actualización en al ViewModel
            val newPassword = pass.ifEmpty { null }
            viewModel.updateUser(updatedUser, newPassword)
        }
    }

    // Validar campos
    private fun getFirstErrorView(
        email: String, pass: String, confirmPass: String, nombre: String,
        apPaterno: String, apMaterno: String, alias: String,
        telefono: String?, direccion: String?
    ): View? {
        val passwordRegex = Regex("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{10,}$")

        val phoneRegex = Regex("^[0-9]{10}$")

        val nameRegex = Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s]+$")

        var firstErrorView: View? = null


        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailLayout.error = "Ingrese un correo válido"
            if (firstErrorView == null) firstErrorView = binding.emailLayout
        }
        if (pass.isNotEmpty() || confirmPass.isNotEmpty()) {
            if (!passwordRegex.matches(pass)) {
                binding.passwordLayout.error = "10+ caracteres, 1 mayús., 1 minús., 1 núm."
                if (firstErrorView == null) firstErrorView = binding.passwordLayout
            }
            if (pass != confirmPass) {
                binding.confirmPasswordLayout.error = "Las contraseñas no coinciden"
                if (firstErrorView == null) firstErrorView = binding.confirmPasswordLayout
            }
        }
        if (nombre.isEmpty()) {
            binding.nameLayout.error = "Ingresa tu nombre"
            if (firstErrorView == null) firstErrorView = binding.nameLayout
        } else if (!nameRegex.matches(nombre)) {
            binding.nameLayout.error = "Solo se permiten letras"
            if (firstErrorView == null) firstErrorView = binding.nameLayout
        }
        if (apPaterno.isEmpty()) {
            binding.lastNameParentLayout.error = "Ingresa tu apellido paterno"
            if (firstErrorView == null) firstErrorView = binding.lastNameParentLayout
        } else if (!nameRegex.matches(apPaterno)) {
            binding.lastNameParentLayout.error = "Solo se permiten letras"
            if (firstErrorView == null) firstErrorView = binding.lastNameParentLayout
        }
        if (apMaterno.isEmpty()) {
            binding.lastNameMotherLayout.error = "Ingresa tu apellido materno"
            if (firstErrorView == null) firstErrorView = binding.lastNameMotherLayout
        } else if (!nameRegex.matches(apMaterno)) {
            binding.lastNameMotherLayout.error = "Solo se permiten letras"
            if (firstErrorView == null) firstErrorView = binding.lastNameMotherLayout
        }
        if (alias.isEmpty()) {
            binding.aliasLayout.error = "Ingresa un alias"
            if (firstErrorView == null) firstErrorView = binding.aliasLayout
        }
        if (telefono != null && !phoneRegex.matches(telefono)) {
            binding.phoneLayout.error = "Debe tener 10 dígitos (el + es opcional)"
            if (firstErrorView == null) firstErrorView = binding.phoneLayout
        }
        if (direccion != null && direccion.length < 5) {
            binding.addressLayout.error = "Debe tener al menos 5 caracteres"
            if (firstErrorView == null) firstErrorView = binding.addressLayout
        }

        return firstErrorView
    }

    // Limpia los errores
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
        binding.generalErrorText.visibility = View.GONE
    }

    // DIALOGOS
    private fun showSalirDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_salir_editar_perfil, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnCancelar = dialogView.findViewById<LinearLayout>(R.id.btnCancelar)
        val btnSalir = dialogView.findViewById<LinearLayout>(R.id.btnSalir)

        btnCancelar.setOnClickListener {
            dialog.dismiss()
        }

        btnSalir.setOnClickListener {
            dialog.dismiss()
            finishActivity()
        }

        dialog.show()
    }

    private fun showGuardarDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_guardar_editar_perfil, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnCancelar = dialogView.findViewById<LinearLayout>(R.id.btnCancelar)
        val btnGuardar = dialogView.findViewById<LinearLayout>(R.id.btnGuardar)

        btnCancelar.setOnClickListener {
            dialog.dismiss()
        }

        btnGuardar.setOnClickListener {
            dialog.dismiss()
            handleSave()
        }

        dialog.show()
    }

    // Mensaje de exito
    private fun showSuccessDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_update_exitoso, null)
        val closeButton = dialogView.findViewById<ImageButton>(R.id.close_button)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setCancelable(true) // Permite cerrar tocando fuera
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialog.setOnDismissListener {
            finishActivity()
        }

        // Boton 'X'
        closeButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    // Cambiar pantalla
    private fun finishActivity() {
        (requireActivity() as EditPerfilActivity).apply {
            val resultIntent = Intent()
            resultIntent.putExtra("startTab", "myPost")
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }

    // Funciones de Imagen
    private fun getAvatarAsByteArray(): ByteArray? {
        val drawable = binding.accountImage.drawable ?: return null
        val bitmap = (drawable as BitmapDrawable).bitmap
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}