package com.riyazproject.quotesapp.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface QuoteApiService {

    @GET("quotes")
    suspend fun getQuotes(
        @Query("limit") limit: Int,
        @Query("skip") skip: Int
    ): QuoteResponse
}
