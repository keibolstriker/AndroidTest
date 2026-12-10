package com.example.iberia.domain.usecase

import com.example.iberia.domain.model.CharacterBusiness
import com.example.iberia.domain.model.CharacterDetailResult
import com.example.iberia.domain.model.SearchResult
import com.example.iberia.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchCharactersUseCaseTest {
    @Test
    fun trimsQueryAndReturnsCharacters() = runTest {
        val expected = CharacterBusiness(1, "Rick Sanchez", "Human")
        val repository = FakeRepository(SearchResult.Success(listOf(expected)))

        val result = SearchCharactersUseCase(repository)("  Rick  ").first()

        assertEquals(SearchResult.Success(listOf(expected)), result)
        assertEquals("Rick", repository.lastQuery)
    }

    @Test
    fun blankQueryDoesNotUseRepository() = runTest {
        val repository = FakeRepository(SearchResult.NetworkError)

        val result = SearchCharactersUseCase(repository)("   ").first()

        assertEquals(SearchResult.Success(emptyList()), result)
        assertEquals(null, repository.lastQuery)
    }

    @Test
    fun propagatesNetworkError() = runTest {
        val result = SearchCharactersUseCase(FakeRepository(SearchResult.NetworkError))("Rick").first()

        assertEquals(SearchResult.NetworkError, result)
    }

    private class FakeRepository(private val response: SearchResult) : CharacterRepository {
        var lastQuery: String? = null

        override suspend fun searchCharacters(query: String): SearchResult {
            lastQuery = query
            return response
        }

        override suspend fun getCharacter(id: Int): CharacterDetailResult = CharacterDetailResult.NetworkError
    }
}
