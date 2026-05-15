package com.kavyakanaja.viewmodel

import com.kavyakanaja.data.model.Poem
import com.kavyakanaja.data.model.Poet

data class PoemUiState(
    val poemOfTheDay: Poem? = null,
    val allPoems: List<Poem> = emptyList(),
    val poems: List<Poem> = emptyList(),
    val poets: List<Poet> = emptyList(),
    val selectedPoem: Poem? = null,
    val selectedPoet: Poet? = null,
    val query: String = "",
    val selectedEra: String? = null,
    val selectedGenre: String? = null,
    val eras: List<String> = emptyList(),
    val genres: List<String> = emptyList()
)
