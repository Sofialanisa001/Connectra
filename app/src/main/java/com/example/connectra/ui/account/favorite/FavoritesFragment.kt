package com.example.connectra.ui.account.favorite

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.connectra.ConnectraApplication
import com.example.connectra.R
import com.example.connectra.databinding.FragmentFavoritesBinding
import com.example.connectra.ui.common.PostAdapter
import androidx.navigation.fragment.findNavController
import com.example.connectra.ui.account.busqueda_fav.BusquedaFavoritosActivity

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private var isFilterVisible = false

    private lateinit var postAdapter: PostAdapter

    private val favoritesViewModel: FavoritesViewModel by viewModels {
        val application = requireActivity().application as ConnectraApplication

        val sharedPrefs = requireActivity().getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)
        val loggedInUserId = sharedPrefs.getInt("LOGGED_IN_USER_ID", -1)

        FavoritesViewModelFactory(
            application.publicacionRepository,
            application.votoRepository,
            application.favoritoRepository,
            application.comentarioRepository,
            application.userRepository,
            loggedInUserId
        )
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFavoritesBinding.bind(view)

        binding.filterOptionsContainer.visibility = View.GONE
        binding.filterOverlay.visibility = View.GONE
        isFilterVisible = false

        binding.searchInput.setText("")
        binding.filterUserInput.setText("")
        binding.filterUserInput.visibility = View.GONE

        setupRecyclerView()
        setupFilterToggle()
        setupSearchActions()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()

        if (_binding != null) {
            binding.searchInput.setText("")
            binding.filterUserInput.setText("")
            binding.filterUserInput.visibility = View.GONE

            binding.filterByDate.isChecked = true
            binding.orderDesc.isChecked = true
        }

        favoritesViewModel.refrescarPublicaciones()
    }

    private fun observeViewModel() {
        favoritesViewModel.publicaciones.observe(viewLifecycleOwner) { favoritas ->
            postAdapter.submitList(favoritas)
        }

        favoritesViewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            }
        }

        favoritesViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingSpinner.visibility = if (isLoading) View.VISIBLE else View.GONE

            if (isLoading) {
                binding.postsRecyclerView.visibility = View.GONE
                binding.noResultsText.visibility = View.GONE
            } else {
                val favoritos = favoritesViewModel.publicaciones.value
                if (favoritos.isNullOrEmpty()) {
                    binding.postsRecyclerView.visibility = View.GONE
                    binding.noResultsText.visibility = View.VISIBLE
                } else {
                    binding.postsRecyclerView.visibility = View.VISIBLE
                    binding.noResultsText.visibility = View.GONE
                }
            }
        }
    }

    private fun setupRecyclerView() {
        postAdapter = PostAdapter(
            onPostClick = { pubConDetalles ->
                val mainNavController = requireActivity()
                    .supportFragmentManager
                    .findFragmentById(R.id.nav_host_fragment)
                    ?.findNavController()

                val bundle = Bundle().apply {
                    putInt("publicacionId", pubConDetalles.publicacion.id_publicacion)
                }
                mainNavController?.navigate(R.id.detallePostFragment, bundle)
            },
            onLikeClick = { publicacionId ->
                favoritesViewModel.togglePostVoto(publicacionId, "LIKE")
            },
            onDislikeClick = { publicacionId ->
                favoritesViewModel.togglePostVoto(publicacionId, "DISLIKE")
            },
            onFavoriteClick = { publicacionId ->
                favoritesViewModel.togglePostFavorito(publicacionId)
            },
            onCommentClick = { publicacionId ->
            },
            showMenu = false,
            showFavorite = true,
            showInteractions = true
        )

        binding.postsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.postsRecyclerView.adapter = postAdapter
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
            openBusquedaFavoritos(useFilters = true)
        }

        binding.filterTypeGroup.setOnCheckedChangeListener { group, checkedId ->
            if (checkedId == R.id.filter_by_user) {
                binding.filterUserInput.visibility = View.VISIBLE
            } else {
                binding.filterUserInput.visibility = View.GONE
                binding.filterUserInput.setText("")
            }
        }

    }

    private fun setupSearchActions() {
        binding.searchIcon.setOnClickListener {
            openBusquedaFavoritos(useFilters = false)
        }

        binding.searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                openBusquedaFavoritos(useFilters = false)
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

    private fun openBusquedaFavoritos(useFilters: Boolean) {
        val intent = Intent(requireContext(), BusquedaFavoritosActivity::class.java)

        val query = binding.searchInput.text.toString().trim()
        var aliasQuery = ""
        var orderBy = "fecha"
        var sortOrder = "DESC"

        if (useFilters) {
            aliasQuery = binding.filterUserInput.text.toString().trim()

            orderBy = when (binding.filterTypeGroup.checkedRadioButtonId) {
                R.id.filter_by_title -> "titulo"
                R.id.filter_by_user -> "usuario"
                else -> "fecha"
            }

            sortOrder = when (binding.sortOrderGroup.checkedRadioButtonId) {
                R.id.order_asc -> "ASC"
                else -> "DESC"
            }
        } else {
            orderBy = "fecha"
            sortOrder = "DESC"
            aliasQuery = ""
        }

        if (orderBy == "titulo" && query.isEmpty()) {
            Toast.makeText(requireContext(), "Debes escribir un título para buscar", Toast.LENGTH_SHORT).show()
            return
        }

        if (orderBy == "usuario" && aliasQuery.isEmpty()) {
            Toast.makeText(requireContext(), "Debes escribir un usuario para buscar", Toast.LENGTH_SHORT).show()
            return
        }

        intent.putExtra("QUERY", query)
        intent.putExtra("ALIAS_QUERY", aliasQuery)
        intent.putExtra("ORDER_BY", orderBy)
        intent.putExtra("SORT_ORDER", sortOrder)

        startActivity(intent)
        hideFilter()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}