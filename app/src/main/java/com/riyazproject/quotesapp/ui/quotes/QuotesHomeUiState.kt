package com.riyazproject.quotesapp.ui.quotes

import com.riyazproject.quotesapp.domain.model.Quote

data class QuotesHomeUiState(
    val quotes: List<Quote> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val paginationErrorMessage: String? = null,
    val searchQuery: String = "",
    val hasMore: Boolean = true
) {
    val filteredQuotes: List<Quote>
        get() = if (searchQuery.isBlank()) {
            quotes
        } else {
            quotes.filter {
                it.quote.contains(searchQuery, ignoreCase = true) ||
                    it.author.contains(searchQuery, ignoreCase = true)
            }
        }
}
