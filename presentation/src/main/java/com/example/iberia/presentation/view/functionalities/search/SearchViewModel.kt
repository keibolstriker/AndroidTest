package com.example.iberia.presentation.view.functionalities.search

import com.example.iberia.domain.model.SearchResult
import com.example.iberia.domain.usecase.SearchCharactersUseCase
import com.example.iberia.presentation.common.BaseViewModel
import com.example.iberia.presentation.common.SearchDispatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicLong

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchCharacters: SearchCharactersUseCase,
    @SearchDispatcher dispatcher: CoroutineDispatcher,
) : BaseViewModel(dispatcher) {
    private val mutableQuery = MutableStateFlow("")
    val query = mutableQuery.asStateFlow()

    private val mutableUiState = MutableStateFlow<SearchUiState>(SearchUiState.Initial)
    val uiState = mutableUiState.asStateFlow()

    private val requestVersion = AtomicLong()
    private var searchJob: Job? = null

    fun onQueryChanged(value: String) {
        searchJob?.cancel()
        val version = requestVersion.incrementAndGet()
        mutableQuery.value = value
        mutableUiState.value = SearchUiState.Initial
        if (value.isBlank()) return

        searchJob = launch {
            delay(DEBOUNCE_MILLIS)
            performSearch(value, version)
        }
    }

    fun retry() {
        val value = mutableQuery.value
        if (value.isBlank()) return
        searchJob?.cancel()
        val version = requestVersion.incrementAndGet()
        searchJob = launch { performSearch(value, version) }
    }

    private suspend fun performSearch(value: String, version: Long) {
        if (version != requestVersion.get()) return
        mutableUiState.value = SearchUiState.Loading
        searchCharacters(value).collect { result ->
            if (version != requestVersion.get()) return@collect
            mutableUiState.value = when (result) {
                is SearchResult.Success -> {
                    if (result.characters.isEmpty()) SearchUiState.Empty
                    else SearchUiState.Results(result.characters.map { it.toViewEntity() })
                }
                SearchResult.NetworkError -> SearchUiState.Error
            }
        }
    }

    private companion object {
        const val DEBOUNCE_MILLIS = 300L
    }
}
