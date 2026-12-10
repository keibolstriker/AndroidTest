package com.example.iberia.domain.repository

import com.example.iberia.domain.model.SearchResult

interface CharacterRepository {
    suspend fun searchCharacters(query: String): SearchResult
}
