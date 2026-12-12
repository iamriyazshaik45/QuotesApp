package com.riyazproject.quotesapp.ui.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.riyazproject.quotesapp.R
import com.riyazproject.quotesapp.databinding.FragmentFavoriteQuotesBinding
import com.riyazproject.quotesapp.ui.quotes.QuoteAdapter
import com.riyazproject.quotesapp.ui.quotes.QuoteViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FavoriteQuotesFragment : Fragment() {

    private var _binding: FragmentFavoriteQuotesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: QuoteViewModel by activityViewModels()

    private lateinit var quoteAdapter: QuoteAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoriteQuotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeFavoriteQuotes()
    }

    private fun setupRecyclerView() {
        quoteAdapter = QuoteAdapter(
            onQuoteClick = { quote ->
                viewModel.selectQuote(quote)
                findNavController().navigate(R.id.action_global_quoteDetailsFragment)
            },
            onSaveClick = { quote ->
                viewModel.toggleSaveQuote(quote)
            },
            onFavoriteClick = { quote ->
                viewModel.toggleFavorite(quote)
            }
        )

        binding.rvFavoriteQuotes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = quoteAdapter
        }
    }

    private fun observeFavoriteQuotes() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.favoriteQuotes.collect { favorites ->
                    quoteAdapter.submitList(favorites)
                    val isEmpty = favorites.isEmpty()

                    binding.tvFavoritesCount.visibility = if (isEmpty) View.GONE else View.VISIBLE
                    binding.tvFavoritesCount.text = getString(
                        R.string.favorites_count_format,
                        favorites.size
                    )
                    binding.rvFavoriteQuotes.visibility = if (isEmpty) View.GONE else View.VISIBLE
                    binding.layoutEmptyFavorites.visibility = if (isEmpty) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
