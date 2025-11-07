package com.example.connectra.ui.account.edit_posts.edit_my_post

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.connectra.R
import com.example.connectra.ui.common.FotoPostAdapter
import android.content.Intent
import android.app.Activity
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.fragment.app.viewModels
import com.example.connectra.ConnectraApplication
import com.example.connectra.ui.common.FotoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.lifecycleScope
import com.example.connectra.databinding.FragmentEditPostBinding
import com.example.connectra.ui.account.edit_posts.EditPostViewModel
import com.example.connectra.ui.account.edit_posts.EditPostViewModelFactory
import com.example.connectra.ui.account.edit_posts.PostUpdateResult
import com.example.connectra.ui.account.main_account.AccountViewModel
import com.example.connectra.ui.account.main_account.AccountViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.io.IOException
import android.widget.TextView


class EditPostFragment : Fragment() {

    private var _binding: FragmentEditPostBinding? = null
    private val binding get() = _binding!!

    private lateinit var fotoAdapter: FotoPostAdapter
    private val listaFotos = mutableListOf<FotoItem>()
    private var publicacionId: Int = -1

    private var pendingNavigationState: String = "myPost"

    private val viewModel: EditPostViewModel by viewModels {
        val application = requireActivity().application as ConnectraApplication
        publicacionId = arguments?.getInt("publicacionId", -1) ?: -1
        EditPostViewModelFactory(
            application.publicacionRepository,
            publicacionId
        )
    }

    private val accountViewModel: AccountViewModel by viewModels {
        AccountViewModelFactory(
            (activity?.application as ConnectraApplication).userRepository
        )
    }

    private var cameraImageUri: Uri? = null

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val granted = permissions.entries.all { it.value }
            if (!granted) {
                Toast.makeText(requireContext(), "Se necesitan permisos de cámara y galería", Toast.LENGTH_SHORT).show()
            }
        }

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { addImageToList(it) }
        }

    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
            if (success) {
                cameraImageUri?.let { addImageToList(it) }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentEditPostBinding.inflate(inflater, container, false)
        val view = binding.root

        fotoAdapter = FotoPostAdapter(listaFotos) { position ->
            listaFotos.removeAt(position)
            fotoAdapter.notifyItemRemoved(position)
            fotoAdapter.notifyItemRangeChanged(position, listaFotos.size)
        }

        binding.recyclerFotos.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerFotos.adapter = fotoAdapter

        observeViewModel()
        observeAccountViewModel()

        val sharedPrefs = requireActivity().getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)
        val currentUserId = sharedPrefs.getInt("LOGGED_IN_USER_ID", -1)

        if (currentUserId != -1) {
            accountViewModel.loadUserData(currentUserId)
        } else {
            Toast.makeText(requireContext(), "Error: Usuario no identificado", Toast.LENGTH_SHORT).show()
        }

        // Lógica de navegación
        binding.btnRegresar.setOnClickListener { mostrarDialogSalir() }
        binding.btnPublicar.setOnClickListener { mostrarDialogPublicar() }

        // Listeners para cámara/galería
        solicitarPermisos() // Pedir permisos al iniciar

        binding.btnCamara.setOnClickListener {
            if (checkPermission(Manifest.permission.CAMERA)) {
                lanzarCamara()
            } else {
                requestPermissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
            }
        }

        binding.btnGaleria.setOnClickListener {
            val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_IMAGES
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
            if (checkPermission(permission)) {
                pickImageLauncher.launch("image/*")
            } else {
                requestPermissionLauncher.launch(arrayOf(permission))
            }
        }

        return view
    }

    private fun observeViewModel() {
        viewModel.publicacion.observe(viewLifecycleOwner) { pubConDetalles ->
            if (pubConDetalles == null) {
                if (publicacionId != -1) {
                    Toast.makeText(requireContext(), "Error al cargar la publicación", Toast.LENGTH_SHORT).show()
                }
                return@observe
            }
            binding.inputTitulo.setText(pubConDetalles.publicacion.titulo)
            binding.inputDescripcion.setText(pubConDetalles.publicacion.descripcion)

            viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                val fotosConvertidas = pubConDetalles.imagenes
                    .filter { it.estado == "ACTIVO" }
                    .map { imagen ->
                        val bitmap = BitmapFactory.decodeByteArray(imagen.imagen, 0, imagen.imagen.size)

                        FotoItem(
                            id_imagen = imagen.id_imagen,
                            bitmap = bitmap,
                            descripcion = imagen.descripcion,
                            fecha_creacion = imagen.fecha_creacion
                        )
                    }

                withContext(Dispatchers.Main) {
                    listaFotos.clear()
                    listaFotos.addAll(fotosConvertidas)
                    fotoAdapter.notifyDataSetChanged()
                }
            }

        }

        viewModel.updateStatus.observe(viewLifecycleOwner) { result ->
            when (result) {
                is PostUpdateResult.Success -> {
                    navegarSegunEstado(pendingNavigationState)
                }
                is PostUpdateResult.Error -> {
                    Toast.makeText(requireContext(), "Error: ${result.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun observeAccountViewModel() {
        accountViewModel.user.observe(viewLifecycleOwner) { usuario ->
            if (usuario != null) {
                binding.Usuario.text = usuario.alias
                val bitmap = BitmapFactory.decodeByteArray(usuario.avatar, 0, usuario.avatar.size)
                binding.FotoUsuario.setImageBitmap(bitmap)
            }
        }
    }

    private fun guardarPost(estado: String) {
        val titulo = binding.inputTitulo.text.toString().trim()
        val descripcion = binding.inputDescripcion.text.toString().trim().ifEmpty { null }

        if (titulo.isEmpty()) {
            binding.textErrorTitulo.visibility = View.VISIBLE
            binding.textErrorTitulo.text = "El título no puede estar vacío"
            return
        } else {
            binding.textErrorTitulo.visibility = View.GONE
        }

        pendingNavigationState = estado

        viewModel.actualizarPublicacion(
            titulo = titulo,
            descripcion = descripcion,
            estado = estado,
            listaFotoItems = listaFotos
        )
    }

    private fun mostrarDialogSalir() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_salir_create_post, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnGuardar = dialogView.findViewById<View>(R.id.btnGuardarBorrador)
        btnGuardar.visibility = View.GONE

        val tvDescripcion = dialogView.findViewById<TextView>(R.id.Descripcion)
        tvDescripcion.text = "¿Deseas descartar los cambios o seguir editando?"

        val btnDescartar = dialogView.findViewById<View>(R.id.btnDescartar)
        val tvDescartar = dialogView.findViewById<TextView>(R.id.textoDescartar)
        tvDescartar.text = "Descartar cambios"

        val btnContinuar = dialogView.findViewById<View>(R.id.btnContinuarEditando)

        btnGuardar.setOnClickListener {
            dialog.dismiss()
            guardarPost("BORRADOR")
        }
        btnDescartar.setOnClickListener {
            dialog.dismiss()
            navegarSegunEstado("myPost")
        }
        btnContinuar.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun mostrarDialogPublicar() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_publicar_create_post, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnGuardar = dialogView.findViewById<View>(R.id.btnGuardarBorrador)
        btnGuardar.visibility = View.GONE

        val btnEditar = dialogView.findViewById<View>(R.id.btnEditar)

        val btnPublicar = dialogView.findViewById<View>(R.id.btnPublicar)
        val tvPublicar = dialogView.findViewById<TextView>(R.id.textoPublicar)
        tvPublicar.text = "Guardar cambios"

        btnGuardar.setOnClickListener {
            dialog.dismiss()
            guardarPost("BORRADOR")
        }
        btnEditar.setOnClickListener { dialog.dismiss() }
        btnPublicar.setOnClickListener {
            dialog.dismiss()
            guardarPost("PUBLICADO")
        }
        dialog.show()
    }

    private fun navegarSegunEstado(estado: String) {
        val activity = requireActivity() as? EditPostActivity ?: return

        when (estado) {
            "BORRADOR" -> {
                val resultIntent = Intent()
                resultIntent.putExtra("startTab", "drafts")
                activity.setResult(Activity.RESULT_OK, resultIntent)
                activity.finish()
            }
            "PUBLICADO" -> {
                val resultIntent = Intent()
                resultIntent.putExtra("startTab", "myPost")
                activity.setResult(Activity.RESULT_OK, resultIntent)
                activity.finish()
            }
            "myPost" -> {
                val resultIntent = Intent()
                resultIntent.putExtra("startTab", "myPost")
                activity.setResult(Activity.RESULT_OK, resultIntent)
                activity.finish()
            }
        }
    }

    private fun solicitarPermisos() {
        val permissionsToRequest = mutableListOf<String>()

        // Permiso de Cámara
        if (!checkPermission(Manifest.permission.CAMERA)) {
            permissionsToRequest.add(Manifest.permission.CAMERA)
        }

        // Permiso de Galería
        val galleryPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (!checkPermission(galleryPermission)) {
            permissionsToRequest.add(galleryPermission)
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }

    private fun checkPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun lanzarCamara() {
        val photoFile = createTemporalFile()
        cameraImageUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            photoFile
        )
        // Lanza la cámara
        takePictureLauncher.launch(cameraImageUri)
    }

    private fun createTemporalFile(): File {
        val storageDir: File? = requireContext().cacheDir
        return File.createTempFile("JPEG_${System.currentTimeMillis()}_", ".jpg", storageDir)
    }

    private fun addImageToList(uri: Uri) {
        try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            // Redimensiona el bitmap para no ocupar tanta memoria
            val rotatedBitmap = fixImageRotation(uri, originalBitmap)
            val resized = resizeBitmap(rotatedBitmap, 600) // Redimensiona a 600px max

            listaFotos.add(FotoItem(bitmap = resized))
            fotoAdapter.notifyItemInserted(listaFotos.size - 1)

        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Error al cargar la imagen", Toast.LENGTH_SHORT).show()
        }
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

    private fun fixImageRotation(uri: Uri, bitmap: Bitmap): Bitmap {
        val inputStream = requireContext().contentResolver.openInputStream(uri) ?: return bitmap
        val exif = ExifInterface(inputStream)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_UNDEFINED
        )
        inputStream.close()

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        }

        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}