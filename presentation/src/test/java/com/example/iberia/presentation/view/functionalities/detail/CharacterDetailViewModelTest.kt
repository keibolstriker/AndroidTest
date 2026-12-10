package com.example.iberia.presentation.view.functionalities.detail

import com.example.iberia.domain.model.CharacterDetailBusiness
import com.example.iberia.domain.model.CharacterDetailResult
import com.example.iberia.domain.model.SearchResult
import com.example.iberia.domain.repository.CharacterRepository
import com.example.iberia.domain.usecase.GetCharacterUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterDetailViewModelTest {
    @Test
    fun loadsDetailAndRetriesAfterError() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val character = CharacterDetailBusiness(2, "Morty Smith", "Alive", "Human", "Earth")
            val repository = FakeRepository(CharacterDetailResult.Success(character))
            val viewModel = CharacterDetailViewModel(GetCharacterUseCase(repository), dispatcher)

            viewModel.load(2)
            assertEquals(CharacterDetailUiState.Loading, viewModel.uiState.value)
            runCurrent()
            assertEquals(
                CharacterDetailUiState.Content(CharacterDetailViewEntity(2, "Morty Smith", "Alive", "Human", "Earth")),
                viewModel.uiState.value,
            )

            repository.response = CharacterDetailResult.NetworkError
            viewModel.load(2)
            runCurrent()
            assertEquals(CharacterDetailUiState.Error, viewModel.uiState.value)

            repository.response = CharacterDetailResult.Success(character)
            viewModel.retry()
            runCurrent()
            assertEquals(3, repository.calls)
            assertEquals(2, repository.lastId)
            assertEquals(
                CharacterDetailUiState.Content(CharacterDetailViewEntity(2, "Morty Smith", "Alive", "Human", "Earth")),
                viewModel.uiState.value,
            )
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class FakeRepository(var response: CharacterDetailResult) : CharacterRepository {
        var calls = 0
        var lastId: Int? = null

        override suspend fun searchCharacters(query: String): SearchResult = SearchResult.NetworkError

        override suspend fun getCharacter(id: Int): CharacterDetailResult {
            calls++
            lastId = id
            return response
        }
    }
}
