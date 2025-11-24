package com.example.connectra.ui.account.busqueda_fav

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
import com.example.connectra.databinding.FragmentBusquedaFavoritosBinding
import com.example.connectra.ui.common.PostAdapter
import com.example.connectra.ui.post_detail.DetallePostActivity

class BusquedaFavoritosFragment : Fragment(R.layout.fragment_busqueda_favoritos) {

    private var _binding: FragmentBusquedaFavoritosBinding? = null
    private val binding get() = _binding!!

    private var isFilterVisible = false

    private lateinit var postAdapter: PostAdapter
    private var query: String = ""
    private var aliasQuery: String = ""
    private var orderBy: String = "fecha"
    private var sortOrder: String = "DESC"

    private val viewModel: BusquedaFavoritosViewModel by viewModels {
        val application = requireActivity().application as ConnectraApplication
        val sharedPrefs = requireActivity().getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)
        val loggedInUserId = sharedPrefs.getInt("LOGGED_IN_USER_ID", -1)

        BusquedaFavoritosViewModelFactory(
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
        _binding = FragmentBusquedaFavoritosBinding.bind(view)

        binding.filterOptionsContainer.visibility = View.GONE
        binding.filterOverlay.visibility = View.GONE

        readFiltersFromIntent()
        setupBackButton()
        setupFilterToggle()
        setupSearchActions()
        setupRecyclerView()
        observeViewModel()

        viewModel.buscarPublicacionesFavoritas(query, aliasQuery, orderBy, sortOrder)
    }

    private fun readFiltersFromIntent() {
        val intent = requireActivity().intent
        query = intent.getStringExtra("QUERY") ?: ""
        aliasQuery = intent.getStringExtra("ALIAS_QUERY") ?: ""
        orderBy = intent.getStringExtra("ORDER_BY") ?: "fecha"
        sortOrder = intent.getStringExtra("SORT_ORDER") ?: "DESC"

        binding.searchInput.setText(query)
        binding.filterUserInput.setText(aliasQuery)

        when (orderBy) {
            "titulo" -> binding.filterByTitle.isChecked = true
            "usuario" -> binding.filterByUser.isChecked = true
            else -> binding.filterByDate.isChecked = true
        }
        if (sortOrder == "ASC") {
            binding.orderAsc.isChecked = true
        } else {
            binding.orderDesc.isChecked = true
        }

        if (orderBy == "usuario") {
            binding.filterUserInput.visibility = View.VISIBLE
        } else {
            binding.filterUserInput.visibility = View.GONE
        }
    }

    private fun observeViewModel() {
        viewModel.publicaciones.observe(viewLifecycleOwner) { publicaciones ->
            postAdapter.submitList(publicaciones)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingSpinner.visibility = if (isLoading) View.VISIBLE else View.GONE

            if (isLoading) {
                binding.postsRecyclerView.visibility = View.GONE
                binding.noResultsText.visibility = View.GONE
            } else {
                val publicaciones = viewModel.publicaciones.value
                if (publicaciones.isNullOrEmpty()) {
                    binding.postsRecyclerView.visibility = View.GONE
                    binding.noResultsText.visibility = View.VISIBLE
                } else {
                    binding.postsRecyclerView.visibility = View.VISIBLE
                    binding.noResultsText.visibility = View.GONE
                }
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        }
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

        binding.filterTypeGroup.setOnCheckedChangeListener { group, checkedId ->
            if (checkedId == R.id.filter_by_user) {
                binding.filterUserInput.visibility = View.VISIBLE
            } else {
                binding.filterUserInput.visibility = View.GONE
                binding.filterUserInput.setText("")
            }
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

        query = binding.searchInput.text.toString().trim()
        orderBy = when (binding.filterTypeGroup.checkedRadioButtonId) {
            R.id.filter_by_title -> "titulo"
            R.id.filter_by_user -> "usuario"
            else -> "fecha"
        }
        sortOrder = when (binding.sortOrderGroup.checkedRadioButtonId) {
            R.id.order_asc -> "ASC"
            else -> "DESC"
        }

        aliasQuery = binding.filterUserInput.text.toString().trim()

        if (orderBy == "titulo" && query.isEmpty()) {
            Toast.makeText(requireContext(), "Debes escribir un título para buscar", Toast.LENGTH_SHORT).show()
            return
        }

        if (orderBy == "usuario" && aliasQuery.isEmpty()) {
            Toast.makeText(requireContext(), "Debes escribir un usuario para buscar", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.buscarPublicacionesFavoritas(query, aliasQuery, orderBy, sortOrder)
    }

    private fun setupRecyclerView() {
        postAdapter = PostAdapter(
            onPostClick = { pubConDetalles ->
                val intent = Intent(requireContext(), DetallePostActivity::class.java)
                intent.putExtra("publicacionId", pubConDetalles.publicacion.id_publicacion)
                requireContext().startActivity(intent)
            },
            onLikeClick = { publicacionId ->
                viewModel.togglePostVoto(publicacionId, "LIKE")
            },
            onDislikeClick = { publicacionId ->
                viewModel.togglePostVoto(publicacionId, "DISLIKE")
            },
            onFavoriteClick = { publicacionId ->
                viewModel.togglePostFavorito(publicacionId)
            },
            onCommentClick = {
            },
            showMenu = false,
            showFavorite = true,
            showInteractions = true
        )

        binding.postsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.postsRecyclerView.adapter = postAdapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}