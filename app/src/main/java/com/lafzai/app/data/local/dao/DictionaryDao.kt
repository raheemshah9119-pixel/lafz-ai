package com.lafzai.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.lafzai.app.data.local.entity.FavouriteWordEntity
import com.lafzai.app.data.local.entity.SearchHistoryEntity
import com.lafzai.app.data.local.entity.WordWithSenses
import kotlinx.coroutines.flow.Flow

@Dao
interface DictionaryDao {
    @Transaction
    @Query("SELECT * FROM word_entries WHERE word_lowercase = :wordLower LIMIT 1")
    suspend fun findExact(wordLower: String): WordWithSenses?

    @Query("SELECT word FROM word_entries WHERE word_lowercase LIKE :prefix || '%' ORDER BY word_lowercase ASC LIMIT :limit")
    suspend fun suggestByPrefix(prefix: String, limit: Int): List<String>

    @Query("SELECT COUNT(*) FROM word_entries")
    suspend fun countWords(): Int

    @Transaction
    @Query("SELECT * FROM word_entries LIMIT 1 OFFSET :offset")
    suspend fun getWordAtOffset(offset: Int): WordWithSenses?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(entry: SearchHistoryEntity)

    @Query("SELECT word FROM search_history ORDER BY searched_at DESC LIMIT :limit")
    fun observeRecentSearches(limit: Int): Flow<List<String>>

    @Query("DELETE FROM search_history")
    suspend fun clearHistory()

    @Query("SELECT EXISTS(SELECT 1 FROM favourite_words WHERE word = :word)")
    suspend fun isFavourite(word: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavourite(entry: FavouriteWordEntity)

    @Query("DELETE FROM favourite_words WHERE word = :word")
    suspend fun removeFavourite(word: String)

    @Query("SELECT word FROM favourite_words ORDER BY added_at DESC")
    fun observeFavourites(): Flow<List<String>>
}
