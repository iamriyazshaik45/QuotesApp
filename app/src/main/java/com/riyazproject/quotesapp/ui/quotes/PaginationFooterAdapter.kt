package com.riyazproject.quotesapp.ui.quotes

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.riyazproject.quotesapp.databinding.ItemPaginationFooterBinding

class PaginationFooterAdapter(
    private val onRetryClick: () -> Unit
) : RecyclerView.Adapter<PaginationFooterAdapter.FooterViewHolder>() {

    sealed class FooterState {
        data object Hidden : FooterState()
        data object Loading : FooterState()
        data class Error(val message: String) : FooterState()
    }

    private var state: FooterState = FooterState.Hidden

    fun updateState(newState: FooterState) {
        if (state == newState) return
        val wasVisible = state !is FooterState.Hidden
        val isNowVisible = newState !is FooterState.Hidden
        state = newState
        when {
            !wasVisible && isNowVisible -> notifyItemInserted(0)
            wasVisible && !isNowVisible -> notifyItemRemoved(0)
            wasVisible && isNowVisible -> notifyItemChanged(0)
        }
    }

    override fun getItemCount(): Int = if (state is FooterState.Hidden) 0 else 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FooterViewHolder {
        val binding = ItemPaginationFooterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FooterViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FooterViewHolder, position: Int) {
        holder.bind(state)
    }

    inner class FooterViewHolder(
        private val binding: ItemPaginationFooterBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(footerState: FooterState) {
            when (footerState) {
                FooterState.Hidden -> Unit
                FooterState.Loading -> {
                    binding.progressPagination.visibility = View.VISIBLE
                    binding.tvPaginationError.visibility = View.GONE
                    binding.btnPaginationRetry.visibility = View.GONE
                }
                is FooterState.Error -> {
                    binding.progressPagination.visibility = View.GONE
                    binding.tvPaginationError.visibility = View.VISIBLE
                    binding.tvPaginationError.text = footerState.message
                    binding.btnPaginationRetry.visibility = View.VISIBLE
                    binding.btnPaginationRetry.setOnClickListener { onRetryClick() }
                }
            }
        }
    }
}
