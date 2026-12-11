package com.example.iberia.domain.usecase

import com.example.iberia.domain.model.CharacterDetailResult
import com.example.iberia.domain.model.SearchResult
import com.example.iberia.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchCharactersUseCaseTest {
    @Test
    fun blankQueryDoesNotUseRepository() = runTest {
        val repository = FakeRepository(SearchResult.Failure("offline"))

        val result = SearchCharactersUseCase(repository)("   ").first()

        assertEquals(SearchResult.Success(emptyList()), result)
        assertEquals(null, repository.lastQuery)
    }

    @Test
    fun shorterThanThreeTrimmedCharactersDoesNotUseRepository() = runTest {
        val repository = FakeRepository(SearchResult.Failure("offline"))

        val result = SearchCharactersUseCase(repository)("  Ri  ").first()

        assertEquals(SearchResult.Success(emptyList()), result)
        assertEquals(null, repository.lastQuery)
    }

    private class FakeRepository(private val response: SearchResult) : CharacterRepository {
        var lastQuery: String? = null

        override suspend fun searchCharacters(query: String): SearchResult {
            lastQuery = query
            return response
        }

        override suspend fun getCharacter(id: Int): CharacterDetailResult = CharacterDetailResult.Failure("offline")
    }
}
