package com.riyazproject.quotesapp.data.remote

import com.google.gson.annotations.SerializedName

data class QuoteDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("quote")
    val quote: String,
    @SerializedName("author")
    val author: String
)
