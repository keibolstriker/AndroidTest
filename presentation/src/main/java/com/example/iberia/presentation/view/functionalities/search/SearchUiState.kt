package com.example.iberia.presentation.view.functionalities.search

sealed interface SearchUiState {
    data object Initial : SearchUiState
    data object Loading : SearchUiState
    data object Empty : SearchUiState
    data object Error : SearchUiState
    data class Results(val characters: List<CharacterViewEntity>) : SearchUiState
}
