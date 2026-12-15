package com.lafzai.app.domain.repository

import com.lafzai.app.domain.model.WordEntry
import kotlinx.coroutines.flow.Flow

interface DictionaryRepository {
    suspend fun lookupWord(query: String): WordEntry?
    suspend fun getSuggestions(prefix: String, limit: Int = 6): List<String>
    suspend fun getWordOfTheDay(): WordEntry?
    fun observeRecentSearches(limit: Int = 8): Flow<List<String>>
    fun observeFavourites(): Flow<List<String>>
    suspend fun toggleFavourite(word: String)
    suspend fun clearHistory()
}
