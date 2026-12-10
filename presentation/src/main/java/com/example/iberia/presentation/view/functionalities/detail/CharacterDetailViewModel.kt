package com.example.iberia.presentation.view.functionalities.detail

import com.example.iberia.domain.model.CharacterDetailResult
import com.example.iberia.domain.usecase.GetCharacterUseCase
import com.example.iberia.presentation.common.BaseViewModel
import com.example.iberia.presentation.common.SearchDispatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class CharacterDetailViewModel @Inject constructor(
    private val getCharacter: GetCharacterUseCase,
    @SearchDispatcher dispatcher: CoroutineDispatcher,
) : BaseViewModel(dispatcher) {
    private val mutableUiState = MutableStateFlow<CharacterDetailUiState>(CharacterDetailUiState.Initial)
    val uiState = mutableUiState.asStateFlow()
    private var currentId: Int? = null
    private var loadJob: Job? = null

    fun load(id: Int) {
        loadJob?.cancel()
        currentId = id
        mutableUiState.value = CharacterDetailUiState.Loading
        loadJob = launch {
            getCharacter(id).collect { result ->
                mutableUiState.value = when (result) {
                    is CharacterDetailResult.Success -> CharacterDetailUiState.Content(result.character.toViewEntity())
                    CharacterDetailResult.NetworkError -> CharacterDetailUiState.Error
                }
            }
        }
    }

    fun retry() {
        currentId?.let(::load)
    }
}
