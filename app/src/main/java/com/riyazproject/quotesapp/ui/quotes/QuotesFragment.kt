package com.riyazproject.quotesapp.ui.quotes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.riyazproject.quotesapp.R
import com.riyazproject.quotesapp.databinding.FragmentQuotesBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class QuotesFragment : Fragment() {

    private var _binding: FragmentQuotesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: QuoteViewModel by activityViewModels()

    private lateinit var quoteAdapter: QuoteAdapter
    private lateinit var footerAdapter: PaginationFooterAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeUiState()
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

        footerAdapter = PaginationFooterAdapter(
            onRetryClick = { viewModel.loadNextPage() }
        )

        val linearLayoutManager = LinearLayoutManager(requireContext())
        binding.rvQuotes.apply {
            layoutManager = linearLayoutManager
            adapter = ConcatAdapter(quoteAdapter, footerAdapter)
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val firstVisible = linearLayoutManager.findFirstVisibleItemPosition()
                    binding.fabScrollTop.visibility = if (firstVisible > 3) View.VISIBLE else View.GONE

                    if (dy <= 0) return

                    val totalItemCount = linearLayoutManager.itemCount
                    val lastVisible = linearLayoutManager.findLastVisibleItemPosition()
                    val isSearching = !binding.etSearchHome.text.isNullOrBlank()

                    if (!isSearching && totalItemCount > 0 && lastVisible >= totalItemCount - 4) {
                        viewModel.loadNextPage()
                    }
                }
            })
        }
    }

    private fun setupListeners() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshQuotes()
        }

        binding.btnRetry.setOnClickListener {
            viewModel.retry()
        }

        binding.fabScrollTop.setOnClickListener {
            binding.rvQuotes.smoothScrollToPosition(0)
        }

        binding.etSearchHome.doAfterTextChanged { text ->
            val query = text?.toString().orEmpty()
            if (viewModel.homeSearchQuery.value != query) {
                viewModel.updateHomeSearchQuery(query)
            }
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.homeUiState.collect { state ->
                    val currentText = binding.etSearchHome.text?.toString().orEmpty()
                    if (currentText != state.searchQuery) {
                        binding.etSearchHome.setText(state.searchQuery)
                        binding.etSearchHome.setSelection(state.searchQuery.length)
                    }

                    binding.swipeRefreshLayout.isRefreshing = state.isRefreshing

                    val displayedQuotes = state.filteredQuotes
                    quoteAdapter.submitList(displayedQuotes)

                    val showInitialLoading = state.isLoading && state.quotes.isEmpty()
                    val showError = state.errorMessage != null && state.quotes.isEmpty() && !state.isLoading
                    val showEmpty = !state.isLoading && state.errorMessage == null && displayedQuotes.isEmpty()

                    binding.progressInitial.visibility = if (showInitialLoading) View.VISIBLE else View.GONE
                    binding.layoutError.visibility = if (showError) View.VISIBLE else View.GONE
                    binding.tvErrorMessage.text = state.errorMessage ?: getString(R.string.error_generic)
                    binding.layoutEmpty.visibility = if (showEmpty) View.VISIBLE else View.GONE
                    binding.swipeRefreshLayout.visibility =
                        if (showInitialLoading || showError) View.GONE else View.VISIBLE

                    val footerState = when {
                        state.searchQuery.isNotBlank() -> PaginationFooterAdapter.FooterState.Hidden
                        state.isLoadingMore -> PaginationFooterAdapter.FooterState.Loading
                        state.paginationErrorMessage != null ->
                            PaginationFooterAdapter.FooterState.Error(state.paginationErrorMessage)
                        else -> PaginationFooterAdapter.FooterState.Hidden
                    }
                    footerAdapter.updateState(footerState)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
