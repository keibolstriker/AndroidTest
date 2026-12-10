package com.example.iberia.domain.model

sealed interface SearchResult {
    data class Success(val characters: List<CharacterBusiness>) : SearchResult
    data object NetworkError : SearchResult
}
