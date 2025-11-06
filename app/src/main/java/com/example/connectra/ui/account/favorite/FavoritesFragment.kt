package com.example.connectra.ui.account.favorite

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.connectra.R
import com.example.connectra.databinding.FragmentFavoritesBinding
import com.example.connectra.ui.common.PostAdapter
import androidx.navigation.fragment.findNavController

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private var isFilterVisible = false


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFavoritesBinding.bind(view)

        binding.filterOptionsContainer.visibility = View.GONE
        binding.filterOverlay.visibility = View.GONE
        isFilterVisible = false

        setupRecyclerView()
        setupFilterToggle()
        setupSearchActions()
    }

    private fun setupRecyclerView() {
        val adapter = PostAdapter(
            onPostClick = { pubConDetalles ->
                val mainNavController = requireActivity()
                    .supportFragmentManager
                    .findFragmentById(R.id.nav_host_fragment)
                    ?.findNavController()

                // Pasa el ID real usando un Bundle
                val bundle = Bundle().apply {
                    putInt("publicacionId", pubConDetalles.publicacion.id_publicacion)
                }
                mainNavController?.navigate(R.id.detallePostFragment, bundle)
            },
            onLikeClick = {  },
            onDislikeClick = { },
            onFavoriteClick = {  },
            onCommentClick = { },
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

        binding.filterOverlay.setOnClickListener {
            hideFilter()
        }

        binding.applyFilterButton.setOnClickListener {
            openBusquedaFavoritos()
        }
    }

    private fun setupSearchActions() {
        binding.searchIcon.setOnClickListener {
            openBusquedaFavoritos()
        }

        binding.searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                openBusquedaFavoritos()
                true
            } else false
        }
    }

    private fun hideFilter() {
        isFilterVisible = false
        binding.filterOptionsContainer.visibility = View.GONE
        binding.filterOverlay.visibility = View.GONE
        binding.postsRecyclerView.isEnabled = true
    }

    private fun openBusquedaFavoritos() {
        val intent = Intent(requireContext(), BusquedaFavoritosActivity::class.java)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}