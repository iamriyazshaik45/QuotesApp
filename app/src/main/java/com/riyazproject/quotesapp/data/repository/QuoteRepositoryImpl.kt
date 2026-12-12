package com.riyazproject.quotesapp.data.repository

import com.riyazproject.quotesapp.data.local.QuoteDao
import com.riyazproject.quotesapp.data.remote.QuoteApiService
import com.riyazproject.quotesapp.domain.model.Quote
import com.riyazproject.quotesapp.domain.model.QuotePage
import com.riyazproject.quotesapp.domain.repository.QuoteRepository
import com.riyazproject.quotesapp.utils.Resource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuoteRepositoryImpl @Inject constructor(
    private val apiService: QuoteApiService,
    private val quoteDao: QuoteDao
) : QuoteRepository {

    override suspend fun getRemoteQuotes(limit: Int, skip: Int): Resource<QuotePage> {
        return try {
            val response = apiService.getQuotes(limit = limit, skip = skip)
            Resource.Success(response.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Resource.Error(
                message = "Network error. Please check your internet connection.",
                throwable = e
            )
        } catch (e: HttpException) {
            Resource.Error(
                message = "Server error (${e.code()}): ${e.message()}",
                throwable = e
            )
        } catch (e: Exception) {
            Resource.Error(
                message = e.localizedMessage ?: "An unexpected error occurred.",
                throwable = e
            )
        }
    }

    override fun observeSavedQuotes(): Flow<List<Quote>> {
        return quoteDao.getAllSavedQuotes().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeFavoriteQuotes(): Flow<List<Quote>> {
        return quoteDao.getFavoriteQuotes().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeQuoteById(id: Int): Flow<Quote?> {
        return quoteDao.getQuoteById(id).map { entity ->
            entity?.toDomain()
        }
    }

    override fun searchSavedQuotes(query: String): Flow<List<Quote>> {
        return quoteDao.searchQuotes(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getSavedQuoteById(id: Int): Quote? {
        return quoteDao.getQuoteByIdOnce(id)?.toDomain()
    }

    override suspend fun saveQuote(quote: Quote) {
        val existing = quoteDao.getQuoteByIdOnce(quote.id)
        if (existing != null) {
            quoteDao.updateQuote(existing.copy(isSaved = true))
        } else {
            quoteDao.insertQuote(
                quote.copy(isSaved = true, isFavorite = quote.isFavorite).toEntity()
            )
        }
    }

    override suspend fun saveQuotes(quotes: List<Quote>) {
        quoteDao.insertQuotes(quotes.map { it.copy(isSaved = true).toEntity() })
    }

    override suspend fun updateQuote(quote: Quote) {
        quoteDao.updateQuote(quote.toEntity())
    }

    override suspend fun deleteQuote(quote: Quote) {
        val existing = quoteDao.getQuoteByIdOnce(quote.id)
        when {
            existing == null -> quoteDao.deleteQuote(quote.toEntity())
            existing.isFavorite -> quoteDao.updateQuote(existing.copy(isSaved = false))
            else -> quoteDao.deleteQuote(existing)
        }
    }

    override suspend fun clearSavedQuotes() {
        quoteDao.clearSavedQuotes()
    }

    override suspend fun deleteAllQuotes() {
        quoteDao.deleteAllQuotes()
    }

    override suspend fun toggleFavorite(quote: Quote) {
        val existing = quoteDao.getQuoteByIdOnce(quote.id)
        if (existing != null) {
            val nextFavorite = !existing.isFavorite
            if (!nextFavorite && !existing.isSaved) {
                quoteDao.deleteQuote(existing)
            } else {
                quoteDao.updateQuote(existing.copy(isFavorite = nextFavorite))
            }
        } else {
            quoteDao.insertQuote(
                quote.copy(isSaved = false, isFavorite = true).toEntity()
            )
        }
    }
}
