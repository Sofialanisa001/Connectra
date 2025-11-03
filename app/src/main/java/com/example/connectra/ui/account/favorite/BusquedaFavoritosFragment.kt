package com.example.connectra.ui.account.favorite

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.connectra.R
import com.example.connectra.databinding.FragmentBusquedaFavoritosBinding
import com.example.connectra.ui.common.PostAdapter
import com.example.connectra.data.model.Post
import com.example.connectra.ui.post_detail.DetallePostActivity

class BusquedaFavoritosFragment : Fragment(R.layout.fragment_busqueda_favoritos) {

    private var _binding: FragmentBusquedaFavoritosBinding? = null
    private val binding get() = _binding!!

    private var isFilterVisible = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentBusquedaFavoritosBinding.bind(view)

        binding.filterOptionsContainer.visibility = View.GONE
        binding.filterOverlay.visibility = View.GONE

        setupBackButton()
        setupFilterToggle()
        setupSearchActions()
        setupRecyclerView()
    }

    private fun setupBackButton() {
        binding.btnBack.setOnClickListener {
            requireActivity().finish()
        }
    }

    private fun setupFilterToggle() {
        binding.filterIcon.setOnClickListener {
            isFilterVisible = !isFilterVisible
            binding.filterOptionsContainer.visibility = if (isFilterVisible) View.VISIBLE else View.GONE
            binding.filterOverlay.visibility = if (isFilterVisible) View.VISIBLE else View.GONE
        }

        binding.filterOverlay.setOnClickListener {
            hideFilter()
        }
    }

    private fun hideFilter() {
        isFilterVisible = false
        binding.filterOptionsContainer.visibility = View.GONE
        binding.filterOverlay.visibility = View.GONE
    }

    private fun setupSearchActions() {
        val searchAction = View.OnClickListener {
            performSearch()
        }

        binding.searchIcon.setOnClickListener(searchAction)
        binding.applyFilterButton.setOnClickListener(searchAction)
        binding.searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else false
        }
    }

    private fun performSearch() {
        hideFilter()
        binding.loadingSpinner.visibility = View.VISIBLE
        binding.postsRecyclerView.visibility = View.GONE

        Handler(Looper.getMainLooper()).postDelayed({
            binding.loadingSpinner.visibility = View.GONE
            binding.postsRecyclerView.visibility = View.VISIBLE
            setupRecyclerView()
        }, 1500)
    }

    private fun setupRecyclerView() {
        val samplePosts = listOf(
            Post(R.mipmap.img_account_placeholder_round, "Sofiaaa001", "09/19/25", "Figma la mejor herramienta para prototipos", R.mipmap.image_post_1_foreground, "20", "2", "3"),
            Post(R.mipmap.image_avatar_1_round, "Juanito17", "09/18/25", "Texto prueba 1", 0, "15", "1", "10"),
            Post(R.mipmap.img_account_placeholder_round, "Emma18", "09/17/25", "Texto prueba 2", R.mipmap.image_post_1_foreground, "12", "5", "25")
        )

        val adapter = PostAdapter(
            posts = samplePosts,
            onPostClick = { post ->
                val intent = Intent(requireContext(), DetallePostActivity::class.java)
                requireContext().startActivity(intent)
            },
            showMenu = false,
            showFavorite = true,
            showInteractions = true
        )

        binding.postsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.postsRecyclerView.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
