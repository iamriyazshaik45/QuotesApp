package com.riyazproject.quotesapp.data.repository

import com.riyazproject.quotesapp.data.local.QuoteEntity
import com.riyazproject.quotesapp.data.remote.QuoteDto
import com.riyazproject.quotesapp.data.remote.QuoteResponse
import com.riyazproject.quotesapp.domain.model.Quote
import com.riyazproject.quotesapp.domain.model.QuotePage

fun QuoteDto.toDomain(
    isSaved: Boolean = false,
    isFavorite: Boolean = false
): Quote = Quote(
    id = id,
    quote = quote,
    author = author,
    isSaved = isSaved,
    isFavorite = isFavorite
)

fun QuoteDto.toEntity(
    isSaved: Boolean = true,
    isFavorite: Boolean = false
): QuoteEntity = QuoteEntity(
    id = id,
    quote = quote,
    author = author,
    isSaved = isSaved,
    isFavorite = isFavorite
)

fun QuoteResponse.toDomain(): QuotePage = QuotePage(
    quotes = quotes.map { it.toDomain() },
    total = total,
    skip = skip,
    limit = limit
)

fun QuoteEntity.toDomain(): Quote = Quote(
    id = id,
    quote = quote,
    author = author,
    isSaved = isSaved,
    isFavorite = isFavorite
)

fun Quote.toEntity(): QuoteEntity = QuoteEntity(
    id = id,
    quote = quote,
    author = author,
    isSaved = isSaved,
    isFavorite = isFavorite
)
