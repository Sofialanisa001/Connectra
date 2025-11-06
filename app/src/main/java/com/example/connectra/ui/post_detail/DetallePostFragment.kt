package com.example.connectra.ui.post_detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.connectra.ConnectraApplication
import com.example.connectra.R
import com.example.connectra.databinding.FragmentDetallePostBinding
import com.example.connectra.data.model.ComentarioConUsuario
import com.example.connectra.ui.common.ImagenAdapter

class DetallePostFragment : Fragment() {

    private var _binding: FragmentDetallePostBinding? = null
    private val binding get() = _binding!!

    // Obtiene el id de la publicacion
    private val args: DetallePostFragmentArgs by navArgs()

    private lateinit var adapter: ComentarioAdapter

    private val viewModel: DetallePostViewModel by viewModels {
        val application = requireActivity().application as ConnectraApplication

        val sharedPrefs = requireActivity().getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)
        val loggedInUserId = sharedPrefs.getInt("LOGGED_IN_USER_ID", -1)

        if (loggedInUserId == -1) {
            Toast.makeText(requireContext(), "No se pudo obtener el usuario logueado", Toast.LENGTH_SHORT).show()
        }

        DetallePostViewModelFactory(
            publicacionId = args.publicacionId,
            loggedInUserId = loggedInUserId, // Pasa el ID real
            application.userRepository,
            application.publicacionRepository,
            application.comentarioRepository,
            application.votoRepository,
            application.favoritoRepository
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetallePostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        binding.commentInputContainer.visibility = View.GONE
        binding.recyclerComentarios.visibility = View.GONE

        val colorGris = ContextCompat.getColor(requireContext(), R.color.gray)
        binding.commentButtonContainer.isActivated = false
        binding.iconoComentarios.setColorFilter(colorGris)
        binding.numeroComentarios.setTextColor(colorGris)
    }

    private fun setupRecyclerView() {
        adapter = ComentarioAdapter(
            mutableListOf(),
            onResponderClick = { comentarioPadre, textoRespuesta ->
                viewModel.agregarRespuesta(comentarioPadre, textoRespuesta)
            },
            onVerRespuestasClick = { comentarioPadre ->
                viewModel.cargarRespuestas(comentarioPadre)
            },
            onOcultarRespuestasClick = { comentarioPadre ->
                viewModel.ocultarRespuestas(comentarioPadre)
            },
            onLikeClick = { comentarioId ->
                viewModel.toggleComentarioVoto(comentarioId, "LIKE")
            },
            onDislikeClick = { comentarioId ->
                viewModel.toggleComentarioVoto(comentarioId, "DISLIKE")
            }
        )

        binding.recyclerComentarios.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerComentarios.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnRegresar.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.ComentarioPost.setOnEditorActionListener { v, actionId, event ->
            val texto = binding.ComentarioPost.text.toString().trim()
            if (texto.isNotEmpty()) {
                viewModel.agregarComentario(texto)
                binding.ComentarioPost.text.clear()
                true
            } else {
                false
            }
        }

        // Click para Votos y Favoritos
        binding.iconoLike.setOnClickListener {
            viewModel.toggleVoto("LIKE")
        }

        binding.iconoDislike.setOnClickListener {
            viewModel.toggleVoto("DISLIKE")
        }

        binding.iconoFavorito.setOnClickListener {
            viewModel.toggleFavorito()
        }

        // Click para Mostrar Comentarios
        binding.commentButtonContainer.setOnClickListener {
            // Revisa si los comentarios estan visibles o no
            val isVisible = binding.recyclerComentarios.visibility == View.VISIBLE

            val colorAzul = ContextCompat.getColor(requireContext(), R.color.primary)
            val colorGris = ContextCompat.getColor(requireContext(), R.color.gray)

            if (isVisible) {
                binding.commentInputContainer.visibility = View.GONE
                binding.recyclerComentarios.visibility = View.GONE

                binding.commentButtonContainer.isActivated = false
                binding.iconoComentarios.setColorFilter(colorGris)
                binding.numeroComentarios.setTextColor(colorGris)
            } else {
                binding.commentInputContainer.visibility = View.VISIBLE
                binding.recyclerComentarios.visibility = View.VISIBLE

                binding.commentButtonContainer.isActivated = true
                binding.iconoComentarios.setColorFilter(colorAzul)
                binding.numeroComentarios.setTextColor(colorAzul)
            }
        }

    }

    private fun observeViewModel() {
        viewModel.publicacion.observe(viewLifecycleOwner) { pub ->
            if (pub == null) return@observe

            binding.Usuario.text = pub.usuario.alias
            binding.Titulo.text = pub.publicacion.titulo

            // Logica descripcion publicacion
            if (pub.publicacion.descripcion.isNullOrBlank()) {
                binding.DescripcionPost.visibility = View.GONE
            } else {
                binding.DescripcionPost.visibility = View.VISIBLE
                binding.DescripcionPost.text = pub.publicacion.descripcion
            }

            // Formatea la fecha y hora por separado
            try {
                val partes = pub.publicacion.fecha_creacion.split(" ")
                binding.Fecha.text = partes[0]
            } catch (e: Exception) {}

            Glide.with(this).load(pub.usuario.avatar).circleCrop().into(binding.FotoUsuario)

            // Lógica del carrusel con descripción dinámica
            if (pub.imagenes.isNotEmpty()) {
                binding.viewPagerDetalle.visibility = View.VISIBLE
                val imagenAdapter = ImagenAdapter(pub.imagenes)
                binding.viewPagerDetalle.adapter = imagenAdapter

                fun actualizarDescripcionImagen(position: Int) {
                    val descripcion = pub.imagenes.getOrNull(position)?.descripcion
                    if (descripcion.isNullOrBlank()) {
                        binding.DescripcionFoto.visibility = View.GONE
                    } else {
                        binding.DescripcionFoto.visibility = View.VISIBLE
                        binding.DescripcionFoto.text = descripcion
                    }
                }

                actualizarDescripcionImagen(0)

                if (pub.imagenes.size > 1) {
                    binding.tvImageCounterDetalle.visibility = View.VISIBLE
                    binding.tvImageCounterDetalle.text = "1 / ${pub.imagenes.size}"

                    binding.viewPagerDetalle.registerOnPageChangeCallback(object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
                        override fun onPageSelected(position: Int) {
                            super.onPageSelected(position)
                            binding.tvImageCounterDetalle.text = "${position + 1} / ${pub.imagenes.size}"
                            actualizarDescripcionImagen(position)
                        }
                    })
                } else {
                    binding.tvImageCounterDetalle.visibility = View.GONE
                }

            } else {
                binding.viewPagerDetalle.visibility = View.GONE
                binding.tvImageCounterDetalle.visibility = View.GONE
                binding.DescripcionFoto.visibility = View.GONE
            }
        }

        viewModel.comentarios.observe(viewLifecycleOwner) { comentarios ->
            adapter.submitList(comentarios)
        }

        viewModel.likeCount.observe(viewLifecycleOwner) { count ->
            binding.numeroLike.text = count.toString()
        }
        viewModel.dislikeCount.observe(viewLifecycleOwner) { count ->
            binding.numeroDislike.text = count.toString()
        }

        viewModel.totalComentarioCount.observe(viewLifecycleOwner) { count ->
            binding.numeroComentarios.text = count.toString()
        }

        viewModel.votoUsuario.observe(viewLifecycleOwner) { voto ->
            val colorAzul = ContextCompat.getColor(requireContext(), R.color.primary)
            val colorGris = ContextCompat.getColor(requireContext(), R.color.gray)

            when {
                // LIKE ACTIVO
                voto?.tipo == "LIKE" && voto.estado == "ACTIVO" -> {
                    // Like (Activo)
                    binding.iconoLike.setColorFilter(colorAzul)
                    binding.numeroLike.setTextColor(colorAzul)
                    binding.likeContainer.isActivated = true

                    // Dislike (Inactivo)
                    binding.iconoDislike.setColorFilter(colorGris)
                    binding.numeroDislike.setTextColor(colorGris)
                    binding.dislikeContainer.isActivated = false
                }

                // DISLIKE ACTIVO
                voto?.tipo == "DISLIKE" && voto.estado == "ACTIVO" -> {
                    // Like (Inactivo)
                    binding.iconoLike.setColorFilter(colorGris)
                    binding.numeroLike.setTextColor(colorGris)
                    binding.likeContainer.isActivated = false

                    // Dislike (Activo)
                    binding.iconoDislike.setColorFilter(colorAzul)
                    binding.numeroDislike.setTextColor(colorAzul)
                    binding.dislikeContainer.isActivated = true
                }

                // INACTIVO
                else -> {
                    // Like (Inactivo)
                    binding.iconoLike.setColorFilter(colorGris)
                    binding.numeroLike.setTextColor(colorGris)
                    binding.likeContainer.isActivated = false

                    // Dislike (Inactivo)
                    binding.iconoDislike.setColorFilter(colorGris)
                    binding.numeroDislike.setTextColor(colorGris)
                    binding.dislikeContainer.isActivated = false
                }
            }
        }

        viewModel.isFavorito.observe(viewLifecycleOwner) { isFavorito ->
            val colorAzul = ContextCompat.getColor(requireContext(), R.color.primary)
            val colorGris = ContextCompat.getColor(requireContext(), R.color.gray)

            if (isFavorito) {
                binding.iconoFavorito.setColorFilter(colorAzul)
            } else {
                binding.iconoFavorito.setColorFilter(colorGris)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}