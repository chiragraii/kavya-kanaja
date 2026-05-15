package com.kavyakanaja.data.model

data class Poem(
    val id: String,
    val title: String,
    val poetId: String,
    val poetName: String,
    val era: String,
    val genre: String,
    val lines: List<String>,
    val summary: String,
    val audioAsset: String?,
    val meanings: List<WordMeaning>
)

data class WordMeaning(
    val word: String,
    val kannada: String,
    val english: String
)
