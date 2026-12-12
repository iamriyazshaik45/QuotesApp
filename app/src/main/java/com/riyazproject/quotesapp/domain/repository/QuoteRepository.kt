package com.riyazproject.quotesapp.domain.repository

import com.riyazproject.quotesapp.domain.model.Quote
import com.riyazproject.quotesapp.domain.model.QuotePage
import com.riyazproject.quotesapp.utils.Resource
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth contract managing remote API quotes and local Room persistence.
 */
interface QuoteRepository {

    suspend fun getRemoteQuotes(limit: Int, skip: Int): Resource<QuotePage>

    fun observeSavedQuotes(): Flow<List<Quote>>

    fun observeFavoriteQuotes(): Flow<List<Quote>>

    fun observeQuoteById(id: Int): Flow<Quote?>

    fun searchSavedQuotes(query: String): Flow<List<Quote>>

    suspend fun getSavedQuoteById(id: Int): Quote?

    suspend fun saveQuote(quote: Quote)

    suspend fun saveQuotes(quotes: List<Quote>)

    suspend fun updateQuote(quote: Quote)

    suspend fun deleteQuote(quote: Quote)

    suspend fun clearSavedQuotes()

    suspend fun deleteAllQuotes()

    suspend fun toggleFavorite(quote: Quote)
}
