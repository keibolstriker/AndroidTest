package com.example.iberia.domain.repository

import com.example.iberia.domain.model.SearchResult
import com.example.iberia.domain.model.CharacterDetailResult

interface CharacterRepository {
    suspend fun searchCharacters(query: String): SearchResult
    suspend fun getCharacter(id: Int): CharacterDetailResult
}
