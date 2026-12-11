package com.example.iberia.domain.usecase

import com.example.iberia.domain.model.CharacterDetailResult
import com.example.iberia.domain.repository.CharacterRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetCharacterUseCase @Inject constructor(
    private val repository: CharacterRepository,
) : UseCaseFlow<Int, CharacterDetailResult>() {

    override fun run(params: Int): Flow<CharacterDetailResult> =
        flow {
            emit(repository.getCharacter(params))
    }
}
