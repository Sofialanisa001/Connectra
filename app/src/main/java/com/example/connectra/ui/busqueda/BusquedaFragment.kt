package com.example.connectra.ui.busqueda

import android.content.Context
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.connectra.ConnectraApplication
import com.example.connectra.R
import com.example.connectra.databinding.FragmentBusquedaBinding
import com.example.connectra.ui.common.PostAdapter
import com.example.connectra.ui.busqueda.BusquedaViewModel
import com.example.connectra.ui.busqueda.BusquedaViewModelFactory


class BusquedaFragment : Fragment(R.layout.fragment_busqueda) {

    private var _binding: FragmentBusquedaBinding? = null
    private val binding get() = _binding!!

    private val args: BusquedaFragmentArgs by navArgs()

    private lateinit var adapter: PostAdapter

    private val busquedaViewModel: BusquedaViewModel by viewModels {
        val application = requireActivity().application as ConnectraApplication

        val sharedPrefs = requireActivity().getSharedPreferences("ConnectraPrefs", Context.MODE_PRIVATE)
        val loggedInUserId = sharedPrefs.getInt("LOGGED_IN_USER_ID", -1)

        BusquedaViewModelFactory(
            application.publicacionRepository,
            application.votoRepository,
            application.favoritoRepository,
            application.comentarioRepository,
            loggedInUserId
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentBusquedaBinding.bind(view)

        setupRecyclerView()
        setupSearch()
        observeViewModel()

        val searchQuery = args.query
        binding.searchInput.setText(searchQuery)
        performSearch(searchQuery)
    }

    private fun setupRecyclerView() {
        adapter = PostAdapter(
            onPostClick = { pubConDetalles ->
                val action =
                    BusquedaFragmentDirections.actionBusquedaFragmentToDetallePostFragment(
                        pubConDetalles.publicacion.id_publicacion
                    )
                findNavController().navigate(action)
            },
            onLikeClick = { publicacionId ->
                busquedaViewModel.togglePostVoto(publicacionId, "LIKE")
            },
            onDislikeClick = { publicacionId ->
                busquedaViewModel.togglePostVoto(publicacionId, "DISLIKE")
            },
            onFavoriteClick = { publicacionId ->
                busquedaViewModel.togglePostFavorito(publicacionId)
            },
            onCommentClick = { publicacionId ->
            },
            onMenuOptionClick = null,
            showMenu = false,
            showFavorite = false,
            showInteractions = true
        )

        binding.postsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.postsRecyclerView.adapter = adapter
    }

    private fun observeViewModel() {
        busquedaViewModel.publicaciones.observe(viewLifecycleOwner) { resultados ->
            adapter.submitList(resultados)
        }

        busquedaViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingSpinner.visibility = if (isLoading) View.VISIBLE else View.GONE

            if (isLoading) {
                // Si está cargando
                binding.noResultsText.visibility = View.GONE
                binding.postsRecyclerView.visibility = View.GONE
            } else {
                // Si terminó de cargar
                val resultados = busquedaViewModel.publicaciones.value
                if (resultados.isNullOrEmpty()) {
                    // No hay resultados
                    binding.postsRecyclerView.visibility = View.GONE
                    binding.noResultsText.visibility = View.VISIBLE
                } else {
                    // Hay resultados
                    binding.noResultsText.visibility = View.GONE
                    binding.postsRecyclerView.visibility = View.VISIBLE
                }
            }
        }

        busquedaViewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun setupSearch() {
        binding.searchInput.setOnEditorActionListener { v: TextView, actionId: Int, event: KeyEvent? ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(v.text.toString())
                true
            } else {
                false
            }
        }
        binding.searchIcon.setOnClickListener {
            performSearch(binding.searchInput.text.toString())
        }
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
        busquedaViewModel.buscar(trimmedQuery)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}