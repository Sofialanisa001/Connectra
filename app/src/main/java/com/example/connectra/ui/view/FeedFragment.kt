package com.example.connectra.ui.view

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.connectra.R
import com.example.connectra.databinding.FragmentFeedBinding
import com.example.connectra.ui.adapter.PostAdapter
import com.example.connectra.ui.model.Post

class FeedFragment : Fragment(R.layout.fragment_feed) {

    private var _binding: FragmentFeedBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFeedBinding.bind(view)

        setupRecyclerView()
        setupSearchNavigation()
    }

    private fun setupRecyclerView() {
        val samplePosts = listOf(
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

        val adapter = PostAdapter(
            samplePosts,
            onPostClick = { post ->
                findNavController().navigate(R.id.action_feedFragment_to_detallePostFragment)
            },
            showMenu = false,
            showFavorite = false,
            showInteractions = true
        )


        binding.postsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.postsRecyclerView.adapter = adapter

    }

    private fun setupSearchNavigation() {
        // Función para navegar a BusquedaFragment
        fun performSearch(query: String) {
            val trimmedQuery = query.trim()
            if (trimmedQuery.isNotEmpty()) {
                val action = FeedFragmentDirections.actionFeedFragmentToBusquedaFragment(trimmedQuery)
                findNavController().navigate(action)
                binding.searchInput.text.clear()
            }
        }

        // Escucha el botón de búsqueda del teclado
        binding.searchInput.setOnEditorActionListener { v: TextView, actionId: Int, event: KeyEvent? ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(v.text.toString())
                true
            } else {
                false
            }
        }

        // Escucha click en el icono de búsqueda
        binding.searchIcon.setOnClickListener {
            performSearch(binding.searchInput.text.toString())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
