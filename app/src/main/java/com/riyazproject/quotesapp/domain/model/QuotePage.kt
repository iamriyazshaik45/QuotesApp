package com.riyazproject.quotesapp.domain.model

/**
 * Domain model representing a paginated list of quotes from the remote API.
 */
data class QuotePage(
    val quotes: List<Quote>,
    val total: Int,
    val skip: Int,
    val limit: Int
) {
    val hasMore: Boolean
        get() = skip + quotes.size < total
}
