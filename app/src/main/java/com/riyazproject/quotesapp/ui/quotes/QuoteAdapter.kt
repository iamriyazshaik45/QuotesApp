package com.riyazproject.quotesapp.ui.quotes

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.riyazproject.quotesapp.R
import com.riyazproject.quotesapp.databinding.ItemQuoteBinding
import com.riyazproject.quotesapp.domain.model.Quote
import com.google.android.material.color.MaterialColors

class QuoteAdapter(
    private val onQuoteClick: (Quote) -> Unit,
    private val onSaveClick: (Quote) -> Unit,
    private val onFavoriteClick: (Quote) -> Unit
) : ListAdapter<Quote, QuoteAdapter.QuoteViewHolder>(QuoteDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuoteViewHolder {
        val binding = ItemQuoteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return QuoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class QuoteViewHolder(
        private val binding: ItemQuoteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(quote: Quote) {
            val context = binding.root.context

            binding.tvQuoteId.text = context.getString(R.string.quote_id_format, quote.id)
            binding.tvQuoteText.text = quote.quote
            binding.tvAuthor.text = context.getString(R.string.author_format, quote.author)

            val defaultIconColor = MaterialColors.getColor(
                binding.root,
                com.google.android.material.R.attr.colorOnSurfaceVariant
            )

            if (quote.isSaved) {
                binding.btnSave.setIconResource(R.drawable.ic_bookmark_filled)
                binding.btnSave.iconTint = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.saved_active)
                )
            } else {
                binding.btnSave.setIconResource(R.drawable.ic_bookmark_outline)
                binding.btnSave.iconTint = ColorStateList.valueOf(defaultIconColor)
            }

            if (quote.isFavorite) {
                binding.btnFavorite.setIconResource(R.drawable.ic_favorite_filled)
                binding.btnFavorite.iconTint = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.favorite_active)
                )
            } else {
                binding.btnFavorite.setIconResource(R.drawable.ic_favorite_outline)
                binding.btnFavorite.iconTint = ColorStateList.valueOf(defaultIconColor)
            }

            binding.cardQuote.setOnClickListener { onQuoteClick(quote) }
            binding.btnSave.setOnClickListener { onSaveClick(quote) }
            binding.btnFavorite.setOnClickListener { onFavoriteClick(quote) }
        }
    }

    private object QuoteDiffCallback : DiffUtil.ItemCallback<Quote>() {
        override fun areItemsTheSame(oldItem: Quote, newItem: Quote): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Quote, newItem: Quote): Boolean {
            return oldItem == newItem
        }
    }
}
