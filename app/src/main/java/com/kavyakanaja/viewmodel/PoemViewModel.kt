package com.kavyakanaja.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.kavyakanaja.data.repository.PoemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PoemViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PoemRepository(application)
    private val _uiState = MutableStateFlow(
        PoemUiState(
            poemOfTheDay = repository.poemOfTheDay(),
            allPoems = repository.poems,
            poems = repository.poems,
            poets = repository.poets,
            eras = repository.poems.map { it.era }.distinct().sorted(),
            genres = repository.poems.map { it.genre }.distinct().sorted()
        )
    )

    val uiState: StateFlow<PoemUiState> = _uiState.asStateFlow()

    fun updateQuery(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        refreshPoems()
    }

    fun updateEra(era: String?) {
        _uiState.value = _uiState.value.copy(selectedEra = era)
        refreshPoems()
    }

    fun updateGenre(genre: String?) {
        _uiState.value = _uiState.value.copy(selectedGenre = genre)
        refreshPoems()
    }

    fun selectPoem(id: String) {
        _uiState.value = _uiState.value.copy(selectedPoem = repository.poemById(id))
    }

    fun selectPoet(id: String) {
        _uiState.value = _uiState.value.copy(selectedPoet = repository.poetById(id))
    }

    private fun refreshPoems() {
        val state = _uiState.value
        _uiState.value = state.copy(
            poems = repository.searchPoems(
                query = state.query,
                era = state.selectedEra,
                genre = state.selectedGenre
            )
        )
    }
}
