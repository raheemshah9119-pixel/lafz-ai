package com.lafzai.app.domain.model

enum class LanguageDirection(val label: String) {
    EN_TO_UR("English -> Urdu"),
    UR_TO_EN("Urdu -> English")
}

enum class ResultSource(val badgeText: String) {
    VERIFIED_OFFLINE("Verified Offline Dictionary"),
    AI_GENERATED("AI Explanation")
}

data class WordSense(
    val partOfSpeech: String,
    val urduMeaning: String,
    val englishDefinition: String,
    val exampleEnglish: String,
    val exampleUrdu: String
)

data class WordEntry(
    val id: Long,
    val word: String,
    val ipa: String,
    val pronunciation: String,
    val simpleUrdu: String,
    val senses: List<WordSense>,
    val synonyms: List<String>,
    val antonyms: List<String>,
    val sourceAttribution: String,
    val resultSource: ResultSource = ResultSource.VERIFIED_OFFLINE,
    val isFavourite: Boolean = false
)
