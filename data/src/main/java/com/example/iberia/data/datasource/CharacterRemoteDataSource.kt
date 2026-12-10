package com.example.iberia.data.datasource

import com.example.iberia.data.model.CharacterPageResponse
import com.example.iberia.data.network.CharacterService
import javax.inject.Inject

class CharacterRemoteDataSource @Inject constructor(private val service: CharacterService) {
    suspend fun searchCharacters(query: String): CharacterPageResponse = service.searchCharacters(query)
}
