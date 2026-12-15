package com.lafzai.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "word_entries",
    indices = [Index(value = ["word_lowercase"], unique = true)]
)
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    @ColumnInfo(name = "word_lowercase") val wordLowercase: String,
    val ipa: String,
    val pronunciation: String,
    @ColumnInfo(name = "simple_urdu") val simpleUrdu: String,
    val synonyms: String,
    val antonyms: String,
    @ColumnInfo(name = "source_attribution") val sourceAttribution: String
)

@Entity(
    tableName = "word_senses",
    foreignKeys = [
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["word_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["word_id"])]
)
data class WordSenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "word_id") val wordId: Long,
    @ColumnInfo(name = "part_of_speech") val partOfSpeech: String,
    @ColumnInfo(name = "urdu_meaning") val urduMeaning: String,
    @ColumnInfo(name = "english_definition") val englishDefinition: String,
    @ColumnInfo(name = "example_english") val exampleEnglish: String,
    @ColumnInfo(name = "example_urdu") val exampleUrdu: String
)

data class WordWithSenses(
    @Embedded val word: WordEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "word_id"
    )
    val senses: List<WordSenseEntity>
)

@Entity(
    tableName = "search_history",
    indices = [Index(value = ["word"], unique = true)]
)
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    @ColumnInfo(name = "searched_at") val searchedAt: Long
)

@Entity(
    tableName = "favourite_words",
    indices = [Index(value = ["word"], unique = true)]
)
data class FavouriteWordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    @ColumnInfo(name = "added_at") val addedAt: Long
)
