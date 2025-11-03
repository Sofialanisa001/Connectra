package com.example.connectra.ui.feed

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.connectra.R
import com.example.connectra.data.model.Post
import com.example.connectra.databinding.FragmentBusquedaBinding
import com.example.connectra.ui.common.PostAdapter

class BusquedaFragment : Fragment(R.layout.fragment_busqueda) {

    private var _binding: FragmentBusquedaBinding? = null
    private val binding get() = _binding!!

    private val args: BusquedaFragmentArgs by navArgs()

    private val samplePosts = listOf(
        Post(
            imagenPerfil = R.mipmap.img_account_placeholder_round,
            usuario = "Sofiaaa001",
            fecha = "09/19/25",
            titulo = "Figma la mejor herramienta para prototipos",
            imagenPost = R.mipmap.image_post_1_foreground,
            likes = "20",
            dislikes = "2",
            comentarios = "3"
        ),
        Post(
            imagenPerfil = R.mipmap.image_avatar_1_round,
            usuario = "Juanito17",
            fecha = "09/18/25",
            titulo = "Texto prueba 1",
            imagenPost = 0,
            likes = "15",
            dislikes = "1",
            comentarios = "10"
        ),
        Post(
            imagenPerfil = R.mipmap.img_account_placeholder_round,
            usuario = "Emma18",
            fecha = "09/17/25",
            titulo = "Texto prueba 2",
            imagenPost = R.mipmap.image_post_1_foreground,
            likes = "12",
            dislikes = "5",
            comentarios = "25"
        )
    )

    private lateinit var adapter: PostAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentBusquedaBinding.bind(view)

        setupRecyclerView()
        setupSearch()

        val searchQuery = args.query
        binding.searchInput.setText(searchQuery)
        performSearch(searchQuery)
    }

    private fun setupRecyclerView() {
        adapter = PostAdapter(
            posts = samplePosts,
            onPostClick = { post ->
                val action =
                    BusquedaFragmentDirections.actionBusquedaFragmentToDetallePostFragment()
                findNavController().navigate(action)
            },
            onMenuOptionClick = null,
            showMenu = false,
            showFavorite = false,
            showInteractions = true
        )

        binding.postsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.postsRecyclerView.adapter = adapter
    }



    private fun setupSearch() {
        // Botón de búsqueda del teclado
        binding.searchInput.setOnEditorActionListener { v: TextView, actionId: Int, event: KeyEvent? ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(v.text.toString())
                true
            } else {
                false
            }
        }

        // Botón de búsqueda
        binding.searchIcon.setOnClickListener {
            performSearch(binding.searchInput.text.toString())
        }

        // Botón de regreso
        binding.btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun performSearch(query: String) {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isEmpty()) {
            Toast.makeText(requireContext(), "Ingresa un texto para buscar", Toast.LENGTH_SHORT).show()
            return
        }

        // Muestra el circulo de carga y oculta los posts
        binding.loadingSpinner.visibility = View.VISIBLE
        binding.postsRecyclerView.visibility = View.INVISIBLE

        // Simular carga de resultados
        binding.root.postDelayed({
            val filtered = samplePosts.filter {
                it.usuario.contains(trimmedQuery, ignoreCase = true) ||
                        it.titulo.contains(trimmedQuery, ignoreCase = true)
            }

            adapter = PostAdapter(
                posts = filtered,
                onPostClick = { post ->
                    val action =
                        BusquedaFragmentDirections.actionBusquedaFragmentToDetallePostFragment()
                    findNavController().navigate(action)
                },
                onMenuOptionClick = null,
                showMenu = false,
                showFavorite = false
            )

            binding.postsRecyclerView.adapter = adapter


            // Ocultar spinner y mostrar resultados
            binding.loadingSpinner.visibility = View.GONE
            binding.postsRecyclerView.visibility = View.VISIBLE

            if (filtered.isEmpty()) {
                Toast.makeText(requireContext(), "Sin resultados para \"$trimmedQuery\"", Toast.LENGTH_SHORT).show()
            }
        }, 1000) // 1 segundo de “carga” simulada
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}