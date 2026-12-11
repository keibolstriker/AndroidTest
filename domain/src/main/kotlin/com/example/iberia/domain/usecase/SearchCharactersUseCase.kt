package com.example.iberia.domain.usecase

import com.example.iberia.domain.model.SearchResult
import com.example.iberia.domain.repository.CharacterRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SearchCharactersUseCase @Inject constructor(
    private val repository: CharacterRepository,
) : UseCaseFlow<String, SearchResult>() {
    override fun run(params: String): Flow<SearchResult> = flow {

        val query = params.trim()

        emit(if (query.length < MIN_QUERY_LENGTH) SearchResult.Success(emptyList()) else repository.searchCharacters(query))
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 3
    }
}
