package com.example.iberia.presentation.view.functionalities.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iberia.domain.model.SearchResult
import com.example.iberia.domain.usecase.SearchCharactersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchCharacters: SearchCharactersUseCase,
) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Initial)
    val uiState = _uiState.asStateFlow()

    private var requestVersion = 0L
    private var searchJob: Job? = null

    fun onQueryChanged(value: String) {
        searchJob?.cancel()

        val version = ++requestVersion

        _query.value = value

        _uiState.value = SearchUiState.Initial

        if (value.trim().length < MIN_QUERY_LENGTH) return

        searchJob = viewModelScope.launch {
            delay(SEARCH_CLICK_DELAY)
            performSearch(value, version)
        }
    }

    fun retry() {
        val value = _query.value
        if (value.trim().length < MIN_QUERY_LENGTH) return
        searchJob?.cancel()
        val version = ++requestVersion
        searchJob = viewModelScope.launch { performSearch(value, version) }
    }

    private suspend fun performSearch(value: String, version: Long) {
        if (version != requestVersion) return

        _uiState.value = SearchUiState.Loading

        searchCharacters(value).collect { result ->

            if (version != requestVersion) return@collect

            _uiState.value = when (result) {

                is SearchResult.Success -> {

                    if (result.characters.isEmpty()) {

                        SearchUiState.Empty
                    } else {
                        SearchUiState.Results(
                            characters = result.characters.map {
                                it.toViewEntity()
                            })
                    }
                }
                is SearchResult.Failure -> SearchUiState.Error
            }
        }
    }

    private companion object {
        const val SEARCH_CLICK_DELAY = 300L
        const val MIN_QUERY_LENGTH = 3
    }
}
