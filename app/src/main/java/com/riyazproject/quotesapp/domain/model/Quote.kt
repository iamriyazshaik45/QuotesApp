package com.riyazproject.quotesapp.domain.model

/**
 * Domain model representing a Quote across remote and local layers.
 */
data class Quote(
    val id: Int,
    val quote: String,
    val author: String,
    val isSaved: Boolean = false,
    val isFavorite: Boolean = false
)
