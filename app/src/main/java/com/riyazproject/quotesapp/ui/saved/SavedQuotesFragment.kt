package com.riyazproject.quotesapp.ui.saved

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
import androidx.recyclerview.widget.LinearLayoutManager
import com.riyazproject.quotesapp.R
import com.riyazproject.quotesapp.databinding.FragmentSavedQuotesBinding
import com.riyazproject.quotesapp.ui.quotes.QuoteAdapter
import com.riyazproject.quotesapp.ui.quotes.QuoteViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SavedQuotesFragment : Fragment() {

    private var _binding: FragmentSavedQuotesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: QuoteViewModel by activityViewModels()

    private lateinit var quoteAdapter: QuoteAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSavedQuotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeSavedQuotes()
    }

    private fun setupRecyclerView() {
        quoteAdapter = QuoteAdapter(
            onQuoteClick = { quote ->
                viewModel.selectQuote(quote)
                findNavController().navigate(R.id.action_global_quoteDetailsFragment)
            },
            onSaveClick = { quote ->
                viewModel.deleteSavedQuote(quote)
            },
            onFavoriteClick = { quote ->
                viewModel.toggleFavorite(quote)
            }
        )

        binding.rvSavedQuotes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = quoteAdapter
        }
    }

    private fun setupListeners() {
        binding.etSearchSaved.doAfterTextChanged { text ->
            val query = text?.toString().orEmpty()
            if (viewModel.savedSearchQuery.value != query) {
                viewModel.updateSavedSearchQuery(query)
            }
        }

        binding.btnClearAll.setOnClickListener {
            showClearAllConfirmation()
        }
    }

    private fun showClearAllConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.clear_all_dialog_title)
            .setMessage(R.string.clear_all_dialog_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.confirm_clear) { _, _ ->
                viewModel.deleteAllSavedQuotes()
            }
            .show()
    }

    private fun observeSavedQuotes() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.savedSearchQuery.collect { query ->
                        val currentText = binding.etSearchSaved.text?.toString().orEmpty()
                        if (currentText != query) {
                            binding.etSearchSaved.setText(query)
                            binding.etSearchSaved.setSelection(query.length)
                        }
                    }
                }

                launch {
                    viewModel.savedQuotes.collect { quotes ->
                        quoteAdapter.submitList(quotes)
                        val isEmpty = quotes.isEmpty()
                        val isSearching = viewModel.savedSearchQuery.value.isNotBlank()

                        binding.layoutSavedHeader.visibility = if (isEmpty) View.GONE else View.VISIBLE
                        binding.tvSavedCount.text = getString(R.string.saved_count_format, quotes.size)
                        binding.rvSavedQuotes.visibility = if (isEmpty) View.GONE else View.VISIBLE
                        binding.layoutEmptySaved.visibility = if (isEmpty) View.VISIBLE else View.GONE

                        if (isEmpty) {
                            binding.tvEmptySavedTitle.setText(
                                if (isSearching) R.string.empty_saved_search_title
                                else R.string.empty_saved_title
                            )
                            binding.tvEmptySavedSubtitle.setText(
                                if (isSearching) R.string.empty_saved_search_subtitle
                                else R.string.empty_saved_subtitle
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
