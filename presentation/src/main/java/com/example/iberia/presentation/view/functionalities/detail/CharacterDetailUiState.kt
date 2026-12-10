package com.example.iberia.presentation.view.functionalities.detail

sealed interface CharacterDetailUiState {
    data object Initial : CharacterDetailUiState
    data object Loading : CharacterDetailUiState
    data object Error : CharacterDetailUiState
    data class Content(val character: CharacterDetailViewEntity) : CharacterDetailUiState
}
