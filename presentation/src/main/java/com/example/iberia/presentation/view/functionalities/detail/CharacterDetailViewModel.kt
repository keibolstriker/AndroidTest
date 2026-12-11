package com.example.iberia.presentation.view.functionalities.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iberia.domain.model.CharacterDetailResult
import com.example.iberia.domain.usecase.GetCharacterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class CharacterDetailViewModel @Inject constructor(
    private val getCharacter: GetCharacterUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<CharacterDetailUiState>(CharacterDetailUiState.Initial)
    val uiState = _uiState.asStateFlow()
    private var currentId: Int? = null
    private var loadJob: Job? = null

    fun load(id: Int) {
        loadJob?.cancel()

        currentId = id

        loadJob = viewModelScope.launch {

            _uiState.value = CharacterDetailUiState.Loading

            getCharacter(id).collect { result ->

                _uiState.value = when (result) {
                    is CharacterDetailResult.Success -> CharacterDetailUiState.Content(result.character.toViewEntity())
                    is CharacterDetailResult.Failure -> CharacterDetailUiState.Error
                }
            }
        }
    }

    fun retry() {
        currentId?.let{
            load(it)
        }
    }
}
