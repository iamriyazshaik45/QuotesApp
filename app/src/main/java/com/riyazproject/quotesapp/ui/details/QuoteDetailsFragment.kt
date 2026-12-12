package com.riyazproject.quotesapp.ui.details

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.riyazproject.quotesapp.R
import com.riyazproject.quotesapp.databinding.FragmentQuoteDetailsBinding
import com.riyazproject.quotesapp.domain.model.Quote
import com.riyazproject.quotesapp.ui.quotes.QuoteViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class QuoteDetailsFragment : Fragment() {

    private var _binding: FragmentQuoteDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: QuoteViewModel by activityViewModels()
    private var currentQuote: Quote? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuoteDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        observeSelectedQuote()
    }

    private fun setupListeners() {
        binding.btnDetailSave.setOnClickListener {
            currentQuote?.let { viewModel.toggleSaveQuote(it) }
        }

        binding.btnDetailFavorite.setOnClickListener {
            currentQuote?.let { viewModel.toggleFavorite(it) }
        }

        binding.fabShare.setOnClickListener {
            currentQuote?.let { shareQuote(it) }
        }
    }

    private fun observeSelectedQuote() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.selectedQuote.collect { quote ->
                    currentQuote = quote
                    if (quote != null) {
                        bindQuote(quote)
                    }
                }
            }
        }
    }

    private fun bindQuote(quote: Quote) {
        binding.tvDetailQuoteId.text = getString(R.string.quote_id_format, quote.id)
        binding.tvDetailQuote.text = quote.quote
        binding.tvDetailAuthor.text = getString(R.string.author_format, quote.author)

        if (quote.isSaved) {
            binding.chipSavedStatus.setText(R.string.status_saved_locally)
            binding.chipSavedStatus.setChipIconResource(R.drawable.ic_bookmark_filled)
            binding.btnDetailSave.setText(R.string.remove_saved)
            binding.btnDetailSave.setIconResource(R.drawable.ic_bookmark_filled)
        } else {
            binding.chipSavedStatus.setText(R.string.status_not_saved)
            binding.chipSavedStatus.setChipIconResource(R.drawable.ic_bookmark_outline)
            binding.btnDetailSave.setText(R.string.save_quote)
            binding.btnDetailSave.setIconResource(R.drawable.ic_bookmark_outline)
        }

        if (quote.isFavorite) {
            binding.chipFavoriteStatus.visibility = View.VISIBLE
            binding.chipFavoriteStatus.setText(R.string.status_favorite)
            binding.btnDetailFavorite.setText(R.string.remove_from_favorites)
            binding.btnDetailFavorite.setIconResource(R.drawable.ic_favorite_filled)
        } else {
            binding.chipFavoriteStatus.visibility = View.GONE
            binding.btnDetailFavorite.setText(R.string.add_to_favorites)
            binding.btnDetailFavorite.setIconResource(R.drawable.ic_favorite_outline)
        }
    }

    private fun shareQuote(quote: Quote) {
        val shareText = "\"${quote.quote}\" — ${quote.author}"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(sendIntent, getString(R.string.share_quote)))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
