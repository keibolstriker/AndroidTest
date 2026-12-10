package com.example.iberia.presentation.view.functionalities.search

import com.example.iberia.domain.model.CharacterBusiness
import com.example.iberia.domain.model.CharacterDetailResult
import com.example.iberia.domain.model.SearchResult
import com.example.iberia.domain.repository.CharacterRepository
import com.example.iberia.domain.usecase.SearchCharactersUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    @Test
    fun cancelsPreviousSearchAndShowsOnlyLatestResults() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repository = FakeRepository()
            val viewModel = SearchViewModel(SearchCharactersUseCase(repository), dispatcher)

            viewModel.onQueryChanged("Rick")
            advanceTimeBy(300)
            runCurrent()
            assertEquals(SearchUiState.Loading, viewModel.uiState.value)

            viewModel.onQueryChanged("Morty")
            runCurrent()
            assertTrue(repository.cancelledQueries.contains("Rick"))
            advanceTimeBy(300)
            runCurrent()

            assertEquals(
                SearchUiState.Results(listOf(CharacterViewEntity(2, "Morty", "Human"))),
                viewModel.uiState.value,
            )
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun blankQueryClearsResultsWithoutSearching() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repository = FakeRepository()
            val viewModel = SearchViewModel(SearchCharactersUseCase(repository), dispatcher)

            viewModel.onQueryChanged("  ")
            advanceTimeBy(500)
            runCurrent()

            assertEquals(SearchUiState.Initial, viewModel.uiState.value)
            assertEquals(emptyList<String>(), repository.queries)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class FakeRepository : CharacterRepository {
        val queries = mutableListOf<String>()
        val cancelledQueries = mutableListOf<String>()

        override suspend fun searchCharacters(query: String): SearchResult {
            queries += query
            if (query == "Rick") {
                try {
                    delay(1_000)
                } catch (error: CancellationException) {
                    cancelledQueries += query
                    throw error
                }
            }
            return SearchResult.Success(listOf(CharacterBusiness(2, query, "Human")))
        }

        override suspend fun getCharacter(id: Int): CharacterDetailResult = CharacterDetailResult.NetworkError
    }
}
