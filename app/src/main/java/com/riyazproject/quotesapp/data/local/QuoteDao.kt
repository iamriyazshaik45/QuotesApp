package com.riyazproject.quotesapp.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: QuoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotes(quotes: List<QuoteEntity>)

    @Query("SELECT * FROM quotes WHERE isSaved = 1 ORDER BY id ASC")
    fun getAllSavedQuotes(): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes WHERE id = :id")
    fun getQuoteById(id: Int): Flow<QuoteEntity?>

    @Query("SELECT * FROM quotes WHERE id = :id")
    suspend fun getQuoteByIdOnce(id: Int): QuoteEntity?

    @Update
    suspend fun updateQuote(quote: QuoteEntity)

    @Delete
    suspend fun deleteQuote(quote: QuoteEntity)

    @Query("DELETE FROM quotes")
    suspend fun deleteAllQuotes()

    @Query("UPDATE quotes SET isSaved = 0 WHERE isSaved = 1")
    suspend fun markAllUnsaved()

    @Query("DELETE FROM quotes WHERE isSaved = 0 AND isFavorite = 0")
    suspend fun deleteOrphanedQuotes()

    @Transaction
    suspend fun clearSavedQuotes() {
        markAllUnsaved()
        deleteOrphanedQuotes()
    }

    @Query(
        "SELECT * FROM quotes " +
            "WHERE isSaved = 1 AND (quote LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%') " +
            "ORDER BY id ASC"
    )
    fun searchQuotes(query: String): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes WHERE isFavorite = 1 ORDER BY id ASC")
    fun getFavoriteQuotes(): Flow<List<QuoteEntity>>
}
