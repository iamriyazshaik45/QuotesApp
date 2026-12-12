package com.riyazproject.quotesapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey
    val id: Int,
    val quote: String,
    val author: String,
    val isSaved: Boolean = true,
    val isFavorite: Boolean = false
)
