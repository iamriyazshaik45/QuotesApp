package com.riyazproject.quotesapp.data.remote

import com.google.gson.annotations.SerializedName

data class QuoteResponse(
    @SerializedName("quotes")
    val quotes: List<QuoteDto>,
    @SerializedName("total")
    val total: Int,
    @SerializedName("skip")
    val skip: Int,
    @SerializedName("limit")
    val limit: Int
)
