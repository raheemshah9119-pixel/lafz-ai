package com.lafzai.app.data.repository

import com.lafzai.app.data.local.dao.DictionaryDao
import com.lafzai.app.data.local.entity.FavouriteWordEntity
import com.lafzai.app.data.local.entity.SearchHistoryEntity
import com.lafzai.app.data.local.entity.WordWithSenses
import com.lafzai.app.domain.model.ResultSource
import com.lafzai.app.domain.model.WordEntry
import com.lafzai.app.domain.model.WordSense
import com.lafzai.app.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class OfflineFirstDictionaryRepository(
    private val dao: DictionaryDao
) : DictionaryRepository {

    override suspend fun lookupWord(query: String): WordEntry? {
        val cleaned = query.trim().lowercase().replace(Regex("[^a-z-]"), "")
        if (cleaned.isEmpty()) return null

        val match = dao.findExact(cleaned) ?: return null
        dao.upsertHistory(
            SearchHistoryEntity(
                word = match.word.word,
                searchedAt = System.currentTimeMillis()
            )
        )
        val fav = dao.isFavourite(match.word.word)
        return match.toDomain(isFavourite = fav)
    }

    override suspend fun getSuggestions(prefix: String, limit: Int): List<String> {
        val cleaned = prefix.trim().lowercase()
        if (cleaned.isEmpty()) return emptyList()
        return dao.suggestByPrefix(cleaned, limit)
    }

    override suspend fun getWordOfTheDay(): WordEntry? {
        val total = dao.countWords()
        if (total <= 0) return null
        val dayIndex = (LocalDate.now().toEpochDay() % total).toInt()
        val match = dao.getWordAtOffset(dayIndex) ?: return null
        val fav = dao.isFavourite(match.word.word)
        return match.toDomain(isFavourite = fav)
    }

    override fun observeRecentSearches(limit: Int): Flow<List<String>> =
        dao.observeRecentSearches(limit)

    override fun observeFavourites(): Flow<List<String>> =
        dao.observeFavourites()

    override suspend fun toggleFavourite(word: String) {
        if (dao.isFavourite(word)) {
            dao.removeFavourite(word)
        } else {
            dao.addFavourite(FavouriteWordEntity(word = word, addedAt = System.currentTimeMillis()))
        }
    }

    override suspend fun clearHistory() {
        dao.clearHistory()
    }

    private fun WordWithSenses.toDomain(isFavourite: Boolean): WordEntry {
        return WordEntry(
            id = word.id,
            word = word.word,
            ipa = word.ipa,
            pronunciation = word.pronunciation,
            simpleUrdu = word.simpleUrdu,
            senses = senses.map {
                WordSense(
                    partOfSpeech = it.partOfSpeech,
                    urduMeaning = it.urduMeaning,
                    englishDefinition = it.englishDefinition,
                    exampleEnglish = it.exampleEnglish,
                    exampleUrdu = it.exampleUrdu
                )
            },
            synonyms = word.synonyms.split(",").map { it.trim() }.filter { it.isNotEmpty() },
            antonyms = word.antonyms.split(",").map { it.trim() }.filter { it.isNotEmpty() },
            sourceAttribution = word.sourceAttribution,
            resultSource = ResultSource.VERIFIED_OFFLINE,
            isFavourite = isFavourite
        )
    }
}
