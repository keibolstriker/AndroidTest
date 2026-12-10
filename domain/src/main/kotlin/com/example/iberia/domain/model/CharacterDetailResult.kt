package com.example.iberia.domain.model

sealed interface CharacterDetailResult {
    data class Success(val character: CharacterDetailBusiness) : CharacterDetailResult
    data object NetworkError : CharacterDetailResult
}
