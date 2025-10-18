package com.example.connectra.ui.view

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.connectra.R
import com.example.connectra.databinding.FragmentFavoritesBinding
import com.example.connectra.ui.adapter.PostAdapter
import com.example.connectra.ui.model.Post
import androidx.navigation.fragment.findNavController

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private var isFilterVisible = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFavoritesBinding.bind(view)

        // Inicialmente ocultamos el filtro y overlay
        binding.filterOptionsContainer.visibility = View.GONE
        binding.filterOverlay.visibility = View.GONE
        isFilterVisible = false

        setupRecyclerView()
        setupFilterToggle()
        setupSearchActions()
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
            posts = samplePosts,
            onPostClick = { post ->
                // Navegar al detalle del post usando el NavController del host principal
                val mainNavController = requireActivity()
                    .supportFragmentManager
                    .findFragmentById(R.id.nav_host_fragment)
                    ?.findNavController()

                mainNavController?.navigate(R.id.detallePostFragment)
            },
            showMenu = false,
            showFavorite = true,
            showInteractions = true
        )

        binding.postsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.postsRecyclerView.adapter = adapter
    }

    private fun setupFilterToggle() {
        binding.filterIcon.setOnClickListener {
            isFilterVisible = !isFilterVisible
            binding.filterOptionsContainer.visibility = if (isFilterVisible) View.VISIBLE else View.GONE
            binding.filterOverlay.visibility = if (isFilterVisible) View.VISIBLE else View.GONE
            binding.postsRecyclerView.isEnabled = !isFilterVisible
        }

        // Cerrar filtro si se toca fuera
        binding.filterOverlay.setOnClickListener {
            hideFilter()
        }

        // Botón aplicar filtro
        binding.applyFilterButton.setOnClickListener {
            openBusquedaFavoritos()
        }
    }

    private fun setupSearchActions() {
        // Icono lupa
        binding.searchIcon.setOnClickListener {
            openBusquedaFavoritos()
        }

        // Tecla buscar del teclado
        binding.searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                openBusquedaFavoritos()
                true
            } else false
        }
    }

    private fun showFilter() {
        isFilterVisible = true
        binding.filterOptionsContainer.visibility = View.VISIBLE
        binding.filterOverlay.visibility = View.VISIBLE
    }

    private fun hideFilter() {
        isFilterVisible = false
        binding.filterOptionsContainer.visibility = View.GONE
        binding.filterOverlay.visibility = View.GONE
        binding.postsRecyclerView.isEnabled = true
    }

    private fun openBusquedaFavoritos() {
        val intent = android.content.Intent(requireContext(), BusquedaFavoritosActivity::class.java)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
