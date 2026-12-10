package com.example.iberia.domain.usecase

import com.example.iberia.domain.model.CharacterDetailBusiness
import com.example.iberia.domain.model.CharacterDetailResult
import com.example.iberia.domain.model.SearchResult
import com.example.iberia.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetCharacterUseCaseTest {
    @Test
    fun returnsCharacterFromRepository() = runTest {
        val character = CharacterDetailBusiness(2, "Morty Smith", "Alive", "Human", "Earth")
        val repository = FakeRepository(CharacterDetailResult.Success(character))

        val result = GetCharacterUseCase(repository)(2).first()

        assertEquals(CharacterDetailResult.Success(character), result)
        assertEquals(2, repository.requestedId)
    }

    @Test
    fun returnsRepositoryError() = runTest {
        val result = GetCharacterUseCase(FakeRepository(CharacterDetailResult.NetworkError))(2).first()

        assertEquals(CharacterDetailResult.NetworkError, result)
    }

    private class FakeRepository(private val response: CharacterDetailResult) : CharacterRepository {
        var requestedId: Int? = null

        override suspend fun searchCharacters(query: String): SearchResult = SearchResult.NetworkError

        override suspend fun getCharacter(id: Int): CharacterDetailResult {
            requestedId = id
            return response
        }
    }
}
